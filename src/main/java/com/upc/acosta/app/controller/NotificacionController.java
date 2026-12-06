package com.upc.acosta.app.controller;

import com.upc.acosta.app.dto.NotificacionDTOResponse;
import com.upc.acosta.app.security.UsuarioPrincipal;
import com.upc.acosta.app.service.interfaces.INotificacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final INotificacionService notificacionService;

    public NotificacionController(INotificacionService notificacionService){
        this.notificacionService = notificacionService;
    }

    @GetMapping
    public List<NotificacionDTOResponse> listar(
            @RequestParam(defaultValue = "false") boolean soloNoLeidas,
            @AuthenticationPrincipal UsuarioPrincipal user) {
        return notificacionService.listar(user.getId(), soloNoLeidas);
    }

    @GetMapping("/no-leidas/cantidad")
    public Map<String, Long> cantidadNoLeidas(@AuthenticationPrincipal UsuarioPrincipal user) {
        return Map.of("cantidad", notificacionService.contarNoLeidas(user.getId()));
    }

    @PatchMapping("/{id}/leida")
    public ResponseEntity<Void> marcarComoLeida(@PathVariable Long id, @AuthenticationPrincipal UsuarioPrincipal user) {
        notificacionService.marcarComoLeida(id, user.getId());
        return ResponseEntity.noContent().build();
    }

}
