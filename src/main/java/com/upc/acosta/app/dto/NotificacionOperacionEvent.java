package com.upc.acosta.app.dto;

import com.upc.acosta.app.entity.tipos.TipoNotificacion;

import java.util.Set;

public record NotificacionOperacionEvent(
        Long idOperacion,
        TipoNotificacion tipo,
        Set<Long> idsConductores
) {
}
