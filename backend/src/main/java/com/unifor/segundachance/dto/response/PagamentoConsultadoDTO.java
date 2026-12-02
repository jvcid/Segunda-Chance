package com.unifor.segundachance.dto.response;

import java.math.BigDecimal;

public record PagamentoConsultadoDTO(
        Long pagamentoId,
        String pedidoReferencia,
        String status,
        BigDecimal valor,
        String moeda
) {
}
