package com.upc.acosta.app.service;

import com.upc.acosta.app.dto.NotificacionDTOResponse;
import com.upc.acosta.app.dto.NotificacionOperacionEvent;
import com.upc.acosta.app.entity.Conductor;
import com.upc.acosta.app.entity.Notificacion;
import com.upc.acosta.app.entity.Operacion;
import com.upc.acosta.app.entity.Usuario;
import com.upc.acosta.app.entity.tipos.TipoNotificacion;
import com.upc.acosta.app.error.NotFoundException;
import com.upc.acosta.app.repository.*;
import com.upc.acosta.app.service.interfaces.INotificacionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class NotificacionService implements INotificacionService {

    private final IOperacionRepository operacionRepository;
    private final IConductorRepository conductorRepository;
    private final IUsuarioRepository usuarioRepository;
    private final INotificacionRepository notificacionRepository;

    public NotificacionService(IOperacionRepository operacionRepository, IConductorRepository conductorRepository, IUsuarioRepository usuarioRepository, INotificacionRepository notificacionRepository){
        this.operacionRepository = operacionRepository;
        this.conductorRepository = conductorRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacionRepository = notificacionRepository;
    }


    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<Long> crearNotificaciones(NotificacionOperacionEvent event) {
        Operacion op = operacionRepository.findById(event.idOperacion()).orElseThrow(()-> new NotFoundException("Operacion no encontrada"));

        List<Long> idsCreados = new ArrayList<>();

        for (Conductor c : conductorRepository.findAllById(event.idsConductores())) {
            Optional<Usuario> usuario = usuarioRepository.findUsuarioActivoByIdConductor(c.getId());

            if (usuario.isPresent()) {
                Notificacion n = new Notificacion();
                n.setUsuario(usuario.get());
                n.setOperacion(op);
                n.setTipo(event.tipo());
                n.setTitulo(titulo(event.tipo()));
                n.setMensaje(mensaje(event.tipo(), op));
                notificacionRepository.save(n);
                idsCreados.add(n.getId());   // el id ya está asignado tras el save
            }else {
                log.warn("Conductor {} sin usuario activo: no se genera notificación de la operación {}",
                        c.getId(), op.getId());
            }
        }
        return idsCreados;

    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDTOResponse> listar(Long idUsuario, boolean soloNoLeidas) {
        List<Notificacion> lista = soloNoLeidas
                ? notificacionRepository.findByUsuarioIdAndLeidaFalseOrderByCreatedAtDesc(idUsuario)
                : notificacionRepository.findByUsuarioIdOrderByCreatedAtDesc(idUsuario);
        return lista.stream().map(NotificacionDTOResponse::de).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long contarNoLeidas(Long idUsuario) {
        return notificacionRepository.countByUsuarioIdAndLeidaFalse(idUsuario);
    }

    @Override
    @Transactional
    public void marcarComoLeida(Long idNotificacion, Long idUsuario) {
        Notificacion n = notificacionRepository.findByIdAndUsuarioId(idNotificacion, idUsuario)
                .orElseThrow(() -> new EntityNotFoundException("Notificación no encontrada"));

        if (!n.isLeida()) {            // idempotente: marcar dos veces no cambia nada
            n.setLeida(true);
            n.setFechaHoraLectura(LocalDateTime.now());
            notificacionRepository.save(n);
        }
    }

    // HELPERS DE CONSULTA

    private String titulo(TipoNotificacion tipo) {
        return switch (tipo) {
            case SERVICIO_PROGRAMADO -> "Nuevo servicio programado";
            case SERVICIO_MODIFICADO -> "Servicio modificado";
            case SERVICIO_CANCELADO  -> "Servicio cancelado";
            case SERVICIO_RETIRADO   -> "Ya no estás asignado";
        };
    }

    private String mensaje(TipoNotificacion tipo, Operacion op) {
        String ref = op.getCodigoOperacion().getCodigo(); // usa el campo que identifique la operación
        return switch (tipo) {
            case SERVICIO_PROGRAMADO -> "Se te asignó la operación " + ref;
            case SERVICIO_MODIFICADO -> "Hubo cambios en la operación " + ref;
            case SERVICIO_CANCELADO  -> "Se canceló la operación " + ref;
            case SERVICIO_RETIRADO   -> "Ya no estás asignado a la operación " + ref;
        };
    }


}
