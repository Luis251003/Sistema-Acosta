package com.upc.acosta.app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ViajeDetalleDTOResponse (
        String codigo,
        String estado,
        String rol,
        UbicacionDTOResponse partida,
        UbicacionDTOResponse destino,
        LocalDate fechaViaje,
        LocalTime recojoProgramado,
        String nivelRetraso,
        Integer tiempoViaje,
        LocalTime llegadaEstimada,
        String razonSocial,
        String placaCamion,
        ContenedorDTOResponse contenedor
){
}
