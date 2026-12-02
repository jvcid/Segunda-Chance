
package com.unifor.segundachance.service;

import com.unifor.segundachance.entity.Anuncio;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.entity.enums.PedidoStatus;
import com.unifor.segundachance.entity.enums.StatusAnuncio;
import com.unifor.segundachance.repository.AnuncioRepository;
import com.unifor.segundachance.repository.PedidoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private AnuncioRepository anuncioRepository;

    @InjectMocks
    private ReservaService reservaService;

    private Pedido pedido;
    private Anuncio anuncio;

    @BeforeEach
    void prepararDados() {
        anuncio = new Anuncio();
        anuncio.setId(10);
        anuncio.setStatus(StatusAnuncio.RESERVADO);

        pedido = new Pedido();
        pedido.setId(50);
        pedido.setAnuncio(anuncio);
        pedido.setStatus(PedidoStatus.PENDENTE_PAGAMENTO);
        pedido.setReservaExpiraEm(
                LocalDateTime.now().minusMinutes(1)
        );
    }

    private void prepararRepositorios() {
        when(pedidoRepository.findById(50))
                .thenReturn(Optional.of(pedido));

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        when(pedidoRepository.findWithLockById(50))
                .thenReturn(Optional.of(pedido));
    }

    @Test
    void deveCancelarReservaExpirada() {
        prepararRepositorios();

        boolean cancelado =
                reservaService.cancelarReservaExpirada(50);

        assertTrue(cancelado);

        assertEquals(
                PedidoStatus.CANCELADO,
                pedido.getStatus()
        );

        assertEquals(
                StatusAnuncio.DISPONIVEL,
                anuncio.getStatus()
        );

        verify(pedidoRepository).save(pedido);
        verify(anuncioRepository).save(anuncio);
    }

    @Test
    void naoDeveCancelarReservaAindaValida() {
        pedido.setReservaExpiraEm(
                LocalDateTime.now().plusMinutes(10)
        );

        prepararRepositorios();

        boolean cancelado =
                reservaService.cancelarReservaExpirada(50);

        assertFalse(cancelado);

        assertEquals(
                PedidoStatus.PENDENTE_PAGAMENTO,
                pedido.getStatus()
        );

        assertEquals(
                StatusAnuncio.RESERVADO,
                anuncio.getStatus()
        );

        verify(pedidoRepository, never())
                .save(any(Pedido.class));

        verify(anuncioRepository, never())
                .save(any(Anuncio.class));
    }

    @Test
    void naoDeveCancelarPedidoPago() {
        pedido.setStatus(PedidoStatus.PAGO);

        prepararRepositorios();

        boolean cancelado =
                reservaService.cancelarReservaExpirada(50);

        assertFalse(cancelado);

        assertEquals(
                PedidoStatus.PAGO,
                pedido.getStatus()
        );

        verify(pedidoRepository, never())
                .save(any(Pedido.class));

        verify(anuncioRepository, never())
                .save(any(Anuncio.class));
    }
}
