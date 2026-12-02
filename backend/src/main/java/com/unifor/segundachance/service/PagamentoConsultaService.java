package com.unifor.segundachance.service;

import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;

import com.unifor.segundachance.dto.response.PagamentoConsultadoDTO;

import org.springframework.stereotype.Service;

@Service
public class PagamentoConsultaService {

    private final PaymentClient paymentClient;

    public PagamentoConsultaService() {
        this.paymentClient = new PaymentClient();
    }

    public PagamentoConsultadoDTO consultar(Long pagamentoId)
            throws MPException, MPApiException {

        if (pagamentoId == null || pagamentoId <= 0) {
            throw new IllegalArgumentException(
                    "Identificador de pagamento inválido"
            );
        }

        Payment payment = paymentClient.get(pagamentoId);

        return new PagamentoConsultadoDTO(
                payment.getId(),
                payment.getExternalReference(),
                payment.getStatus(),
                payment.getTransactionAmount(),
                payment.getCurrencyId()
        );
    }
}
