package com.upc.acosta.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DispositivoDTORequest(
        @NotBlank @Size(max = 512) String token
) {
}
