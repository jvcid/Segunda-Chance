
package com.unifor.segundachance.service;

import com.unifor.segundachance.dto.response.PedidoResponseDTO;
import com.unifor.segundachance.entity.Anuncio;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.entity.User;
import com.unifor.segundachance.entity.enums.PedidoStatus;
import com.unifor.segundachance.entity.enums.StatusAnuncio;
import com.unifor.segundachance.entity.enums.TipoAnuncio;
import com.unifor.segundachance.exception.BusinessException;
import com.unifor.segundachance.exception.ResourceNotFoundException;
import com.unifor.segundachance.repository.AnuncioRepository;
import com.unifor.segundachance.repository.PedidoRepository;
import com.unifor.segundachance.security.AuthenticatedUserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private AnuncioRepository anuncioRepository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @InjectMocks
    private PedidoService pedidoService;

    private User comprador;
    private User vendedor;
    private Anuncio anuncio;

    @BeforeEach
    void prepararDados() {
        comprador = new User();
        comprador.setId(1);

        vendedor = new User();
        vendedor.setId(2);

        anuncio = new Anuncio();
        anuncio.setId(10);
        anuncio.setTitulo("Livro de Algoritmos");
        anuncio.setTipo(TipoAnuncio.VENDA);
        anuncio.setStatus(StatusAnuncio.DISPONIVEL);
        anuncio.setPreco(new BigDecimal("75.00"));
        anuncio.setUser(vendedor);
    }

    @Test
    void deveCriarPedidoValido() {
        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDateTime antes = LocalDateTime.now();

        PedidoResponseDTO resultado =
                pedidoService.criarPedido(10);

        LocalDateTime depois = LocalDateTime.now();

        assertNotNull(resultado);

        assertEquals(
                new BigDecimal("75.00"),
                resultado.total()
        );

        assertEquals(
                PedidoStatus.PENDENTE_PAGAMENTO,
                resultado.status()
        );

        assertEquals(10, resultado.anuncioId());
        assertEquals(1, resultado.compradorId());
        assertEquals(2, resultado.vendedorId());

        assertEquals(
                StatusAnuncio.RESERVADO,
                anuncio.getStatus()
        );

        verify(anuncioRepository)
                .findWithLockById(10);

        verify(anuncioRepository)
                .save(anuncio);

        ArgumentCaptor<Pedido> pedidoCaptor =
                ArgumentCaptor.forClass(Pedido.class);

        verify(pedidoRepository)
                .save(pedidoCaptor.capture());

        Pedido pedidoSalvo = pedidoCaptor.getValue();

        assertEquals(
                PedidoStatus.PENDENTE_PAGAMENTO,
                pedidoSalvo.getStatus()
        );

        assertEquals(
                new BigDecimal("75.00"),
                pedidoSalvo.getValorTotal()
        );

        assertSame(comprador, pedidoSalvo.getComprador());
        assertSame(vendedor, pedidoSalvo.getVendedor());
        assertSame(anuncio, pedidoSalvo.getAnuncio());

        assertNotNull(pedidoSalvo.getReservaExpiraEm());

        assertFalse(
                pedidoSalvo.getReservaExpiraEm()
                        .isBefore(antes.plusMinutes(15))
        );

        assertFalse(
                pedidoSalvo.getReservaExpiraEm()
                        .isAfter(depois.plusMinutes(15))
        );
    }

    @Test
    void naoDevePermitirCompraDoProprioAnuncio() {
        anuncio.setUser(comprador);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        assertThrows(
                BusinessException.class,
                () -> pedidoService.criarPedido(10)
        );

        verify(anuncioRepository, never())
                .save(any(Anuncio.class));

        verify(pedidoRepository, never())
                .save(any(Pedido.class));
    }

    @Test
    void naoDevePermitirCompraDeProdutoIndisponivel() {
        anuncio.setStatus(StatusAnuncio.RESERVADO);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        assertThrows(
                BusinessException.class,
                () -> pedidoService.criarPedido(10)
        );

        verify(anuncioRepository, never())
                .save(any(Anuncio.class));

        verify(pedidoRepository, never())
                .save(any(Pedido.class));
    }

    @Test
    void naoDevePermitirCompraPorUsuarioBloqueado() {
        comprador.setBanned(true);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        assertThrows(
                BusinessException.class,
                () -> pedidoService.criarPedido(10)
        );

        verifyNoInteractions(anuncioRepository);

        verify(pedidoRepository, never())
                .save(any(Pedido.class));
    }

    @Test
    void naoDevePermitirConsultarPedidoDeOutroComprador() {
        Pedido pedido = new Pedido();
        pedido.setId(50);
        pedido.setComprador(vendedor);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(pedidoRepository.findById(50))
                .thenReturn(Optional.of(pedido));

        assertThrows(
                ResourceNotFoundException.class,
                () -> pedidoService.buscarMinhaCompra(50)
        );
    }

    @Test
    void deveReutilizarReservaValidaDoMesmoComprador() {

        anuncio.setStatus(StatusAnuncio.RESERVADO);

        Pedido pedidoExistente = new Pedido();
        pedidoExistente.setId(50);
        pedidoExistente.setAnuncio(anuncio);
        pedidoExistente.setComprador(comprador);
        pedidoExistente.setVendedor(vendedor);
        pedidoExistente.setValorTotal(
                new BigDecimal("75.00")
        );
        pedidoExistente.setStatus(
                PedidoStatus.PENDENTE_PAGAMENTO
        );
        pedidoExistente.setReservaExpiraEm(
                LocalDateTime.now().plusMinutes(10)
        );

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        when(pedidoRepository
                .findFirstByAnuncio_IdAndComprador_IdAndStatusAndReservaExpiraEmAfterOrderByCreatedAtDesc(
                        eq(10),
                        eq(1),
                        eq(PedidoStatus.PENDENTE_PAGAMENTO),
                        any(LocalDateTime.class)
                ))
                .thenReturn(Optional.of(pedidoExistente));

        PedidoResponseDTO resultado =
                pedidoService.criarPedido(10);

        assertEquals(50, resultado.id());

        assertEquals(
                PedidoStatus.PENDENTE_PAGAMENTO,
                resultado.status()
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
    void naoDeveReutilizarReservaDeOutroComprador() {

        anuncio.setStatus(StatusAnuncio.RESERVADO);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        when(pedidoRepository
                .findFirstByAnuncio_IdAndComprador_IdAndStatusAndReservaExpiraEmAfterOrderByCreatedAtDesc(
                        eq(10),
                        eq(1),
                        eq(PedidoStatus.PENDENTE_PAGAMENTO),
                        any(LocalDateTime.class)
                ))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> pedidoService.criarPedido(10)
        );

        verify(pedidoRepository, never())
                .save(any(Pedido.class));

        verify(anuncioRepository, never())
                .save(any(Anuncio.class));
    }

    @Test
    void naoDeveReutilizarReservaExpirada() {

        anuncio.setStatus(StatusAnuncio.RESERVADO);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findWithLockById(10))
                .thenReturn(Optional.of(anuncio));

        when(pedidoRepository
                .findFirstByAnuncio_IdAndComprador_IdAndStatusAndReservaExpiraEmAfterOrderByCreatedAtDesc(
                        eq(10),
                        eq(1),
                        eq(PedidoStatus.PENDENTE_PAGAMENTO),
                        any(LocalDateTime.class)
                ))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> pedidoService.criarPedido(10)
        );

        verify(pedidoRepository, never())
                .save(any(Pedido.class));
    }

}
