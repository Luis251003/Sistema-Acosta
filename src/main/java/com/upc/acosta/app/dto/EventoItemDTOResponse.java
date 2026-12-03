package com.upc.acosta.app.dto;

import java.time.LocalDateTime;

public record EventoItemDTOResponse (
        String nombre,
        String estado,
        LocalDateTime fechaHoraEvento
){
}
