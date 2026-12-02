package com.unifor.segundachance.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoRequestDTO(
        @NotNull
        @Positive
        Integer anuncioId
) {
}
