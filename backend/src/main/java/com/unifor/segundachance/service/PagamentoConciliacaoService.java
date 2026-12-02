package com.unifor.segundachance.service;

import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.unifor.segundachance.dto.response.PagamentoConsultadoDTO;
import com.unifor.segundachance.exception.BusinessException;
import org.springframework.stereotype.Service;

@Service
public class PagamentoConciliacaoService {

    private final PagamentoConsultaService consultaService;
    private final PagamentoConfirmacaoService confirmacaoService;

    public PagamentoConciliacaoService(
            PagamentoConsultaService consultaService,
            PagamentoConfirmacaoService confirmacaoService
    ) {
        this.consultaService = consultaService;
        this.confirmacaoService = confirmacaoService;
    }

    public void conciliar(Long pagamentoId) throws MPException, MPApiException {
        if (pagamentoId == null || pagamentoId <= 0) {
            throw new IllegalArgumentException("ID de pagamento inválido");
        }

        // A notificação não prova pagamento. Consultamos o recurso real no MP.
        PagamentoConsultadoDTO pagamento = consultaService.consultar(pagamentoId);

        // Estados pendente, recusado etc. não finalizam o anúncio.
        if (!"approved".equals(pagamento.status())) {
            return;
        }

        String referencia = pagamento.pedidoReferencia();
        if (referencia == null || !referencia.matches("[1-9][0-9]*")) {
            throw new BusinessException("Referência do pedido inválida");
        }

        final int pedidoId;
        try {
            pedidoId = Integer.parseInt(referencia);
        } catch (NumberFormatException e) {
            throw new BusinessException("ID de pedido fora do intervalo permitido");
        }

        confirmacaoService.confirmar(pedidoId, pagamento);
    }
}
