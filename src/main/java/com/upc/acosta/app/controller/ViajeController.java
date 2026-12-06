package com.upc.acosta.app.controller;

import com.upc.acosta.app.dto.EventoDTORequest;
import com.upc.acosta.app.dto.EventoDTOResponse;
import com.upc.acosta.app.dto.EventoIncidenciaDTORequest;
import com.upc.acosta.app.dto.EventoParadaDTORequest;
import com.upc.acosta.app.dto.EventoTraficoDTORequest;
import com.upc.acosta.app.security.UsuarioPrincipal;
import com.upc.acosta.app.service.EventoService;
import com.upc.acosta.app.service.ViajeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/viaje")
public class ViajeController {

    private final ViajeService viajeService;
    private final EventoService eventoService;

    public ViajeController(ViajeService viajeService, EventoService eventoService){
        this.viajeService = viajeService;
        this.eventoService = eventoService;
    }

    @GetMapping("/conductor/{id}")
    public ResponseEntity<?> listarXConductor(@AuthenticationPrincipal UsuarioPrincipal user, @PathVariable Long id){
        return ResponseEntity.ok(viajeService.listarViajesXConductor(user,id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarXId(@PathVariable Long id){
        return ResponseEntity.ok((viajeService.buscarXIdViaje(id)));
    }

    @GetMapping("/{id}/lineaTiempo")
    public ResponseEntity<?> listarEventosXViaje(@PathVariable Long id){
        return ResponseEntity.ok(eventoService.listarEventosXViaje(id));
    }

    // REGISTRAR EVENTOS DEL VIAJE

    @PostMapping("/{idViaje}/iniciarViaje")
    public ResponseEntity<?> iniciarViaje(
            @PathVariable Long idViaje,
            @RequestBody @Valid EventoDTORequest datos
    ){
        EventoDTOResponse resultado = eventoService.iniciarViaje(idViaje,datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    @PostMapping(value = "/{idViaje}/evento",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registrarEvento(
            @PathVariable Long idViaje,
            @RequestPart("datos") @Valid EventoDTORequest datos,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos) {

        EventoDTOResponse resultado = eventoService.registrarEvento(idViaje,datos,fotos);

        // 201 si se creó, 200 si el uuidRegistro ya existía (reintento de la app)
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    @PostMapping(value = "/{idViaje}/evento/parada", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registrarEventoParada(
            @PathVariable Long idViaje,
            @RequestPart("datos") @Valid EventoParadaDTORequest datos,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos) {

        EventoDTOResponse resultado = eventoService.registrarEventoParada(idViaje, datos, fotos);
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    @PostMapping(value = "/{idViaje}/evento/trafico", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registrarEventoTrafico(
            @PathVariable Long idViaje,
            @RequestPart("datos") @Valid EventoTraficoDTORequest datos,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos) {

        EventoDTOResponse resultado = eventoService.registrarEventoTrafico(idViaje, datos, fotos);
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

    @PostMapping(value = "/{idViaje}/evento/incidencia", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registrarEventoIncidencia(
            @PathVariable Long idViaje,
            @RequestPart("datos") @Valid EventoIncidenciaDTORequest datos,
            @RequestPart(value = "fotos", required = false) List<MultipartFile> fotos) {

        EventoDTOResponse resultado = eventoService.registrarEventoIncidencia(idViaje, datos, fotos);
        return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
    }

}
