
package com.unifor.segundachance.service;

import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.preference.Preference;

import com.unifor.segundachance.dto.response.CheckoutResponseDTO;
import com.unifor.segundachance.dto.response.PedidoResponseDTO;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.exception.BusinessException;

import org.springframework.stereotype.Service;

@Service
public class CheckoutService {

    private final PedidoService pedidoService;
    private final MercadoPagoService mercadoPagoService;

    public CheckoutService(
            PedidoService pedidoService,
            MercadoPagoService mercadoPagoService
    ) {
        this.pedidoService = pedidoService;
        this.mercadoPagoService = mercadoPagoService;
    }

    public CheckoutResponseDTO iniciarCheckout(Integer anuncioId) {

        PedidoResponseDTO pedidoCriado =
                pedidoService.criarPedido(anuncioId);

        Pedido pedido =
                pedidoService.buscarPedidoParaCheckout(
                        pedidoCriado.id()
                );

        try {
            Preference preference =
                    mercadoPagoService.criarPreferencia(pedido);

            if (preference.getId() == null
                    || preference.getId().isBlank()
                    || preference.getInitPoint() == null
                    || preference.getInitPoint().isBlank()) {

                throw new BusinessException(
                        "O Mercado Pago retornou uma preferência inválida"
                );
            }

            pedidoService.associarPreferencia(
                    pedidoCriado.id(),
                    preference.getId()
            );

            return new CheckoutResponseDTO(
                    pedidoCriado.id(),
                    preference.getInitPoint()
            );

        } catch (MPException | MPApiException exception) {
            throw new IllegalStateException(
                    "Não foi possível iniciar o pagamento no Mercado Pago",
                    exception
            );
        }
    }
}
