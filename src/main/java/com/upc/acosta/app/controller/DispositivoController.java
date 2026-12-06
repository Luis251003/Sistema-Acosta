package com.upc.acosta.app.controller;

import com.upc.acosta.app.dto.RegistrarDispositivoRequest;
import com.upc.acosta.app.repository.IUsuarioRepository;
import com.upc.acosta.app.security.UsuarioPrincipal;
import com.upc.acosta.app.service.interfaces.IDispositivoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dispositivos")
public class DispositivoController {

    private final IDispositivoService dispositivoService;

    public DispositivoController(IDispositivoService dispositivoService){
        this.dispositivoService = dispositivoService;
    }

    @PostMapping
    public ResponseEntity<Void> registrar(@Valid @RequestBody RegistrarDispositivoRequest req,
                                          @AuthenticationPrincipal UsuarioPrincipal user) {
        dispositivoService.registrar(user.getId(), req.tokenFcm());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/desactivar")
    public ResponseEntity<Void> desactivar(@Valid @RequestBody RegistrarDispositivoRequest req,
                                           @AuthenticationPrincipal UsuarioPrincipal user) {
        dispositivoService.desactivar(user.getId(), req.tokenFcm());
        return ResponseEntity.noContent().build();
    }

}
