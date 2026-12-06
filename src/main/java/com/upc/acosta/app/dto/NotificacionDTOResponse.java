package com.upc.acosta.app.dto;

import com.upc.acosta.app.entity.Notificacion;
import com.upc.acosta.app.entity.tipos.TipoNotificacion;

import java.time.LocalDateTime;

public record NotificacionDTOResponse(
        Long id,
        TipoNotificacion tipo,
        String titulo,
        String mensaje,
        Boolean leida,
        LocalDateTime fecha,
        Long idOperacion,
        Boolean abreDetalle
) {
    public static NotificacionDTOResponse de(Notificacion n){
        return new NotificacionDTOResponse(
                n.getId(),
                n.getTipo(),
                n.getTitulo(),
                n.getMensaje(),
                n.isLeida(),
                n.getCreatedAt(),
                n.getOperacion() != null ? n.getOperacion().getId() : null,
                n.getTipo() != TipoNotificacion.SERVICIO_RETIRADO
        );
    }
}
