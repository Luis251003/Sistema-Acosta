package com.upc.acosta.app.service;

import com.google.firebase.messaging.*;
import com.upc.acosta.app.entity.DispositivoUsuario;
import com.upc.acosta.app.entity.Notificacion;
import com.upc.acosta.app.entity.tipos.EstadoPush;
import com.upc.acosta.app.entity.tipos.TipoNotificacion;
import com.upc.acosta.app.repository.IDispositivoUsuarioRepository;
import com.upc.acosta.app.repository.INotificacionRepository;
import com.upc.acosta.app.service.interfaces.IPushService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PushService implements IPushService {

    static final int MAX_INTENTOS = 3;

    private final FirebaseMessaging firebaseMessaging;
    private final IDispositivoUsuarioRepository dispositivoRepository;
    private final INotificacionRepository notificacionRepository;

    public PushService(FirebaseMessaging firebaseMessaging, IDispositivoUsuarioRepository dispositivoRepository, INotificacionRepository notificacionRepository){
        this.firebaseMessaging = firebaseMessaging;
        this.dispositivoRepository = dispositivoRepository;
        this.notificacionRepository = notificacionRepository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enviar(Long idNotificacion) {
        Notificacion n = notificacionRepository.findById(idNotificacion).orElse(null);
        if (n == null || n.getEstadoPush() != EstadoPush.PENDIENTE) return;

        boolean llego = false;
        for (DispositivoUsuario d :
                dispositivoRepository.findByUsuarioIdAndActivoTrue(n.getUsuario().getId())) {
            try {
                firebaseMessaging.send(construir(n, d.getTokenFcm()));
                llego = true;
            } catch (FirebaseMessagingException ex) {
                if (ex.getMessagingErrorCode() == MessagingErrorCode.UNREGISTERED) {
                    d.setActivo(false);   // token inválido: no tiene sentido reintentar
                }
            }
        }

        n.setIntentosPush(n.getIntentosPush() + 1);
        if (llego) {
            n.setEstadoPush(EstadoPush.ENVIADO);
            n.setCreatedAt(LocalDateTime.now());
        } else if (n.getIntentosPush() >= MAX_INTENTOS) {
            n.setEstadoPush(EstadoPush.FALLIDO);
        }
    }

    private Message construir(Notificacion n, String token) {
        return Message.builder()
                .setFid(token)
                .setNotification(com.google.firebase.messaging.Notification.builder()
                        .setTitle(n.getTitulo())
                        .setBody(n.getMensaje())
                        .build())
                .putData("idNotificacion", String.valueOf(n.getId()))
                .putData("tipo", n.getTipo().name())
                .putData("idOperacion", String.valueOf(n.getOperacion().getId()))
                .putData("abreDetalle", String.valueOf(n.getTipo() != TipoNotificacion.SERVICIO_RETIRADO))
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build())
                .build();
    }

}
