package com.upc.acosta.app.dto;

import com.upc.acosta.app.entity.tipos.CausaTrafico;
import com.upc.acosta.app.entity.tipos.CodigoEvento;
import com.upc.acosta.app.entity.tipos.NivelCongestion;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventoTraficoDTORequest(

        @NotNull(message = "El tipo de evento es obligatorio")
        CodigoEvento codigoEvento,

        @NotNull(message = "La fecha y hora del evento son obligatorios")
        LocalDateTime fechaHoraEvento,

        @NotNull(message = "La latitud es obligatoria") @DecimalMin("-90")  @DecimalMax("90")
        BigDecimal latitud,

        @NotNull(message = "La longitud es obligatoria") @DecimalMin("-180") @DecimalMax("180")
        BigDecimal longitud,

        @NotBlank(message = "El codigo de registro es obligatorio")
        @Size(max = 36, message = "El codigo de registro no puede tener más de 36 caracteres")
        String uuidRegistro,

        @Size(max = 1000, message = "La observación no puede tener más de 1000 caracteres")
        String observacion,

        @NotNull(message = "El nivel de congestión es obligatorio")
        NivelCongestion nivelCongestion,

        @NotNull(message = "La causa del tráfico es obligatoria")
        CausaTrafico causaTrafico

) {
}
