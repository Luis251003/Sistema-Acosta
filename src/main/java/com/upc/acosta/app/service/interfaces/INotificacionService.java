package com.upc.acosta.app.service.interfaces;

import com.upc.acosta.app.dto.NotificacionDTOResponse;
import com.upc.acosta.app.dto.NotificacionOperacionEvent;

import java.util.List;

public interface INotificacionService {
    List<Long> crearNotificaciones(NotificacionOperacionEvent event);
    List<NotificacionDTOResponse> listar(Long idUsuario, boolean soloNoLeidas);
    long contarNoLeidas(Long idUsuario);
    void marcarComoLeida(Long idNotificacion, Long idUsuario);
}
