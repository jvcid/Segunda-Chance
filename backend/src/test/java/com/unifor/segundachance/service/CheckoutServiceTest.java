
package com.unifor.segundachance.service;

import com.mercadopago.resources.preference.Preference;
import com.unifor.segundachance.dto.response.CheckoutResponseDTO;
import com.unifor.segundachance.dto.response.PedidoResponseDTO;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.entity.enums.PedidoStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private PedidoService pedidoService;

    @Mock
    private MercadoPagoService mercadoPagoService;

    @InjectMocks
    private CheckoutService checkoutService;

    @Test
    void deveCriarCheckoutEAssociarPreferencia() throws Exception {

        PedidoResponseDTO pedidoCriado =
                new PedidoResponseDTO(
                        50,
                        10,
                        "Livro de Algoritmos",
                        1,
                        2,
                        new BigDecimal("75.00"),
                        PedidoStatus.PENDENTE_PAGAMENTO,
                        null,
                        null
                );

        Pedido pedido = new Pedido();
        pedido.setId(50);

        Preference preference = mock(Preference.class);

        when(pedidoService.criarPedido(10))
                .thenReturn(pedidoCriado);

        when(pedidoService.buscarPedidoParaCheckout(50))
                .thenReturn(pedido);

        when(mercadoPagoService.criarPreferencia(pedido))
                .thenReturn(preference);

        when(preference.getId())
                .thenReturn("PREF-TESTE-123");

        when(preference.getInitPoint())
                .thenReturn("https://www.mercadopago.com.br/checkout/teste");

        CheckoutResponseDTO resultado =
                checkoutService.iniciarCheckout(10);

        assertEquals(50, resultado.pedidoId());

        assertEquals(
                "https://www.mercadopago.com.br/checkout/teste",
                resultado.checkoutUrl()
        );

        verify(pedidoService).associarPreferencia(
                50,
                "PREF-TESTE-123"
        );
    }
}
