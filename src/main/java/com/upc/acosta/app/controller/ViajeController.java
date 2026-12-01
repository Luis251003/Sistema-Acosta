package com.upc.acosta.app.controller;

import com.upc.acosta.app.service.ViajeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/viaje")
public class ViajeController {

    private final ViajeService viajeService;

    public ViajeController(ViajeService viajeService){
        this.viajeService = viajeService;
    }

    @GetMapping("/conductor/{id}")
    public ResponseEntity<?> listarXConductor(@PathVariable Long id){
        return ResponseEntity.ok(viajeService.listarViajesXConductor(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarXId(@PathVariable Long id){
        return ResponseEntity.ok((viajeService.buscarXIdViaje(id)));
    }

}
