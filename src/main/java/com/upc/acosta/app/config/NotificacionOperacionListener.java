package com.upc.acosta.app.config;

import com.upc.acosta.app.dto.NotificacionOperacionEvent;
import com.upc.acosta.app.service.NotificacionService;
import com.upc.acosta.app.service.PushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionOperacionListener {

    private final NotificacionService notificacionService;
    private final PushService pushService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alNotificarOperacion(NotificacionOperacionEvent event){
        List<Long> ids;
        try {
            ids = notificacionService.crearNotificaciones(event);
        } catch (Exception ex) {
            log.error("No se pudieron crear las notificaciones de la operación {}", event.idOperacion(), ex);
            return;
        }

        for (Long id : ids) {
            try {
                pushService.enviar(id);
            } catch (Exception ex) {
                log.error("Error al enviar el push de la notificación {}", id, ex);
            }
        }
    }

}
