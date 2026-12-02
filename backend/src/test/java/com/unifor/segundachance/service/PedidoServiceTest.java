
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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

        when(anuncioRepository.findById(10))
                .thenReturn(Optional.of(anuncio));

        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PedidoResponseDTO resultado =
                pedidoService.criarPedido(10);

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

        verify(pedidoRepository).save(any(Pedido.class));
    }

    @Test
    void naoDevePermitirCompraDoProprioAnuncio() {
        anuncio.setUser(comprador);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findById(10))
                .thenReturn(Optional.of(anuncio));

        assertThrows(
                BusinessException.class,
                () -> pedidoService.criarPedido(10)
        );

        verify(pedidoRepository, never())
                .save(any(Pedido.class));
    }

    @Test
    void naoDevePermitirCompraDeProdutoIndisponivel() {
        anuncio.setStatus(StatusAnuncio.RESERVADO);

        when(authenticatedUserService.getAuthenticatedUser())
                .thenReturn(comprador);

        when(anuncioRepository.findById(10))
                .thenReturn(Optional.of(anuncio));

        assertThrows(
                BusinessException.class,
                () -> pedidoService.criarPedido(10)
        );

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
}
