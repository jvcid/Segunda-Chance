package com.unifor.segundachance.dto.response;

import com.unifor.segundachance.entity.enums.PedidoStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResponseDTO(
        Integer id,
        Integer anuncioId,
        String anuncioTitulo,
        Integer compradorId,
        Integer vendedorId,
        BigDecimal total,
        PedidoStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
