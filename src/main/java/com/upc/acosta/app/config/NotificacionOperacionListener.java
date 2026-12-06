package com.upc.acosta.app.config;

import com.upc.acosta.app.dto.NotificacionOperacionEvent;
import com.upc.acosta.app.service.NotificacionService;
import com.upc.acosta.app.service.PushService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class NotificacionOperacionListener {

    private final NotificacionService notificacionService;
    private final PushService pushService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alProgramarOperacion(NotificacionOperacionEvent event){
        notificacionService.crearNotificaciones(event).forEach(pushService::enviar);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alOcurrirEvento(NotificacionOperacionEvent e) {
        notificacionService.crearNotificaciones(e).forEach(pushService::enviar);
    }

}
