
package com.unifor.segundachance.service;

import com.unifor.segundachance.dto.response.PagamentoConsultadoDTO;
import com.unifor.segundachance.entity.Anuncio;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.entity.enums.PedidoStatus;
import com.unifor.segundachance.entity.enums.StatusAnuncio;
import com.unifor.segundachance.exception.BusinessException;
import com.unifor.segundachance.repository.AnuncioRepository;
import com.unifor.segundachance.repository.PedidoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagamentoConfirmacaoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private AnuncioRepository anuncioRepository;

    @InjectMocks
    private PagamentoConfirmacaoService confirmacaoService;

    private Pedido pedido;
    private Anuncio anuncio;
    private PagamentoConsultadoDTO pagamento;

    @BeforeEach
    void prepararDados() {
        anuncio = new Anuncio();
        anuncio.setId(10);
        anuncio.setStatus(StatusAnuncio.RESERVADO);

        pedido = new Pedido();
        pedido.setId(50);
        pedido.setAnuncio(anuncio);
        pedido.setStatus(PedidoStatus.PENDENTE_PAGAMENTO);
        pedido.setValorTotal(new BigDecimal("75.00"));
        pedido.setReservaExpiraEm(
                LocalDateTime.now().plusMinutes(15)
        );

        pagamento = new PagamentoConsultadoDTO(
                123456L,
                "50",
                "approved",
                new BigDecimal("75.00"),
                "BRL"
        );
    }

    private void prepararRepositorios() {
        when(pedidoRepository.findById(50))
                .thenReturn(Optional.of(pedido));

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        when(pedidoRepository.findByIdForUpdate(50))
                .thenReturn(Optional.of(pedido));
    }

    @Test
    void deveConfirmarPagamentoAprovado() {
        prepararRepositorios();

        confirmacaoService.confirmar(50, pagamento);

        assertEquals(PedidoStatus.PAGO, pedido.getStatus());
        assertEquals(
                StatusAnuncio.FINALIZADO,
                anuncio.getStatus()
        );
        assertEquals(
                123456L,
                pedido.getMercadoPagoPagamentoId()
        );

        verify(pedidoRepository).save(pedido);
        verify(anuncioRepository).save(anuncio);
    }

    @Test
    void naoDeveProcessarPagamentoDuplicado() {
        prepararRepositorios();

        pedido.setStatus(PedidoStatus.PAGO);
        pedido.setMercadoPagoPagamentoId(123456L);
        anuncio.setStatus(StatusAnuncio.FINALIZADO);

        confirmacaoService.confirmar(50, pagamento);

        assertEquals(PedidoStatus.PAGO, pedido.getStatus());
        assertEquals(
                123456L,
                pedido.getMercadoPagoPagamentoId()
        );

        verify(pedidoRepository, never()).save(any());
        verify(anuncioRepository, never()).save(any());
    }

    @Test
    void naoDeveConfirmarValorDivergente() {
        prepararRepositorios();

        PagamentoConsultadoDTO pagamentoInvalido =
                new PagamentoConsultadoDTO(
                        123456L,
                        "50",
                        "approved",
                        new BigDecimal("50.00"),
                        "BRL"
                );

        assertThrows(
                BusinessException.class,
                () -> confirmacaoService.confirmar(
                        50,
                        pagamentoInvalido
                )
        );

        assertEquals(
                PedidoStatus.PENDENTE_PAGAMENTO,
                pedido.getStatus()
        );
        assertEquals(
                StatusAnuncio.RESERVADO,
                anuncio.getStatus()
        );

        verify(pedidoRepository, never()).save(any());
        verify(anuncioRepository, never()).save(any());
    }

    @Test
    void naoDeveConfirmarReservaExpirada() {
        prepararRepositorios();

        pedido.setReservaExpiraEm(
                LocalDateTime.now().minusMinutes(1)
        );

        assertThrows(
                BusinessException.class,
                () -> confirmacaoService.confirmar(
                        50,
                        pagamento
                )
        );

        assertEquals(
                PedidoStatus.PENDENTE_PAGAMENTO,
                pedido.getStatus()
        );
        assertEquals(
                StatusAnuncio.RESERVADO,
                anuncio.getStatus()
        );

        verify(pedidoRepository, never()).save(any());
        verify(anuncioRepository, never()).save(any());
    }

    @Test
    void naoDeveConfirmarPedidoCancelado() {
        prepararRepositorios();

        pedido.setStatus(PedidoStatus.CANCELADO);

        assertThrows(
                BusinessException.class,
                () -> confirmacaoService.confirmar(
                        50,
                        pagamento
                )
        );

        assertEquals(
                PedidoStatus.CANCELADO,
                pedido.getStatus()
        );

        verify(pedidoRepository, never()).save(any());
        verify(anuncioRepository, never()).save(any());
    }
}
