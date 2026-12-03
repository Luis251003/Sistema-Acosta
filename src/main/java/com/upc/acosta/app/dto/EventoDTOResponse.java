package com.upc.acosta.app.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventoDTOResponse(
    Long id,
    String nombre,
    LocalDateTime fecha_hora_registro,
    BigDecimal latitud,
    BigDecimal longitud,
    Integer fotos
) {
}
