
package com.unifor.segundachance.service;

import com.mercadopago.resources.preference.Preference;
import com.unifor.segundachance.dto.response.CheckoutResponseDTO;
import com.unifor.segundachance.dto.response.PedidoResponseDTO;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.entity.enums.PedidoStatus;
import com.unifor.segundachance.exception.BusinessException;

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

    private static final Integer ANUNCIO_ID = 10;
    private static final Integer PEDIDO_ID = 50;

    private static final String CHECKOUT_URL =
            "https://www.mercadopago.com.br/checkout/teste";

    private static final String PREFERENCE_ID =
            "PREF-TESTE-123";

    @Mock
    private PedidoService pedidoService;

    @Mock
    private MercadoPagoService mercadoPagoService;

    @InjectMocks
    private CheckoutService checkoutService;

    private PedidoResponseDTO criarRespostaPedido() {
        return new PedidoResponseDTO(
                PEDIDO_ID,
                ANUNCIO_ID,
                "Livro de Algoritmos",
                1,
                2,
                new BigDecimal("75.00"),
                PedidoStatus.PENDENTE_PAGAMENTO,
                null,
                null
        );
    }

    private Pedido criarPedido() {
        Pedido pedido = new Pedido();
        pedido.setId(PEDIDO_ID);
        pedido.setStatus(PedidoStatus.PENDENTE_PAGAMENTO);
        return pedido;
    }

    private void configurarPedido(Pedido pedido) {
        when(pedidoService.criarPedido(ANUNCIO_ID))
                .thenReturn(criarRespostaPedido());

        when(pedidoService.buscarPedidoParaCheckout(PEDIDO_ID))
                .thenReturn(pedido);
    }

    private Preference criarPreferenciaValida() {
        Preference preference = mock(Preference.class);

        when(preference.getId())
                .thenReturn(PREFERENCE_ID);

        when(preference.getInitPoint())
                .thenReturn(CHECKOUT_URL);

        when(preference.getExternalReference())
                .thenReturn(PEDIDO_ID.toString());

        return preference;
    }

    @Test
    void deveCriarCheckoutEAssociarPreferencia()
            throws Exception {

        Pedido pedido = criarPedido();
        configurarPedido(pedido);

        Preference preference = criarPreferenciaValida();

        when(mercadoPagoService.criarPreferencia(pedido))
                .thenReturn(preference);

        CheckoutResponseDTO resultado =
                checkoutService.iniciarCheckout(ANUNCIO_ID);

        assertEquals(PEDIDO_ID, resultado.pedidoId());
        assertEquals(CHECKOUT_URL, resultado.checkoutUrl());

        verify(mercadoPagoService, times(1))
                .criarPreferencia(pedido);

        verify(mercadoPagoService, never())
                .consultarPreferencia(anyString());

        verify(pedidoService, times(1))
                .associarPreferencia(
                        PEDIDO_ID,
                        PREFERENCE_ID
                );
    }

    @Test
    void deveReutilizarPreferenciaExistente()
            throws Exception {

        Pedido pedido = criarPedido();
        pedido.setMercadoPagoPreferenceId(PREFERENCE_ID);

        configurarPedido(pedido);

        Preference preference = criarPreferenciaValida();

        when(mercadoPagoService.consultarPreferencia(PREFERENCE_ID))
                .thenReturn(preference);

        CheckoutResponseDTO resultado =
                checkoutService.iniciarCheckout(ANUNCIO_ID);

        assertEquals(PEDIDO_ID, resultado.pedidoId());
        assertEquals(CHECKOUT_URL, resultado.checkoutUrl());

        verify(mercadoPagoService, never())
                .criarPreferencia(any(Pedido.class));

        verify(mercadoPagoService, times(1))
                .consultarPreferencia(PREFERENCE_ID);

        verify(pedidoService, never())
                .associarPreferencia(anyInt(), anyString());
    }

    @Test
    void devePermitirNovaTentativaAposPreferenciaInvalida()
            throws Exception {

        Pedido pedido = criarPedido();
        configurarPedido(pedido);

        Preference preferenciaInvalida =
                mock(Preference.class);

        Preference preferenciaValida =
                criarPreferenciaValida();

        when(mercadoPagoService.criarPreferencia(pedido))
                .thenReturn(
                        preferenciaInvalida,
                        preferenciaValida
                );

        assertThrows(
                BusinessException.class,
                () -> checkoutService.iniciarCheckout(ANUNCIO_ID)
        );

        CheckoutResponseDTO resultado =
                checkoutService.iniciarCheckout(ANUNCIO_ID);

        assertEquals(PEDIDO_ID, resultado.pedidoId());
        assertEquals(CHECKOUT_URL, resultado.checkoutUrl());

        verify(pedidoService, times(2))
                .criarPedido(ANUNCIO_ID);

        verify(mercadoPagoService, times(2))
                .criarPreferencia(pedido);

        verify(pedidoService, times(1))
                .associarPreferencia(
                        PEDIDO_ID,
                        PREFERENCE_ID
                );
    }

    @Test
    void deveRecusarPreferenciaDeOutroPedido()
            throws Exception {

        Pedido pedido = criarPedido();
        pedido.setMercadoPagoPreferenceId(PREFERENCE_ID);

        configurarPedido(pedido);

        Preference preference = mock(Preference.class);

        when(preference.getId())
                .thenReturn(PREFERENCE_ID);

        when(preference.getInitPoint())
                .thenReturn(CHECKOUT_URL);

        when(preference.getExternalReference())
                .thenReturn("999");

        when(mercadoPagoService.consultarPreferencia(PREFERENCE_ID))
                .thenReturn(preference);

        assertThrows(
                BusinessException.class,
                () -> checkoutService.iniciarCheckout(ANUNCIO_ID)
        );

        verify(mercadoPagoService, never())
                .criarPreferencia(any(Pedido.class));

        verify(pedidoService, never())
                .associarPreferencia(anyInt(), anyString());
    }
}
