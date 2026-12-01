package com.upc.acosta.app.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ViajeDTOResponse(
        String codigoServicio,
        String estado,
        String nombreCliente,
        LocalDate fechaViaje,
        LocalTime horaRecojo,
        String distritoPartida,
        String distritoDestino
) {
}
