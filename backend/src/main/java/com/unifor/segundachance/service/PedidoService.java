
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final AnuncioRepository anuncioRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            AnuncioRepository anuncioRepository,
            AuthenticatedUserService authenticatedUserService
    ) {
        this.pedidoRepository = pedidoRepository;
        this.anuncioRepository = anuncioRepository;
        this.authenticatedUserService = authenticatedUserService;
    }


    @Transactional
    public PedidoResponseDTO criarPedido(Integer anuncioId) {

        User comprador =
                authenticatedUserService.getAuthenticatedUser();

        if (comprador.isBanned()) {
            throw new BusinessException(
                    "Usuário bloqueado não pode realizar compras"
            );
        }

        Anuncio anuncio = anuncioRepository
                .findWithLockById(anuncioId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Anúncio não encontrado"
                        )
                );

        if (anuncio.getTipo() != TipoAnuncio.VENDA) {
            throw new BusinessException(
                    "O anúncio não está disponível para compra"
            );
        }

        if (anuncio.getStatus() != StatusAnuncio.DISPONIVEL) {
            throw new BusinessException(
                    "O produto não está disponível"
            );
        }

        User vendedor = anuncio.getUser();

        if (vendedor.getId().equals(comprador.getId())) {
            throw new BusinessException(
                    "Você não pode comprar seu próprio produto"
            );
        }

        if (vendedor.isBanned()) {
            throw new BusinessException(
                    "O vendedor está indisponível"
            );
        }

        BigDecimal preco = anuncio.getPreco();

        if (preco == null
                || preco.signum() <= 0
                || preco.scale() > 2
                || preco.precision() - preco.scale() > 8) {
            throw new BusinessException(
                    "O produto possui um preço inválido"
            );
        }

        Pedido pedido = new Pedido();

        pedido.setAnuncio(anuncio);
        pedido.setComprador(comprador);
        pedido.setVendedor(vendedor);
        pedido.setValorTotal(preco);
        pedido.setStatus(PedidoStatus.PENDENTE_PAGAMENTO);

        pedido.setReservaExpiraEm(
                LocalDateTime.now().plusMinutes(15)
        );

        anuncio.setStatus(StatusAnuncio.RESERVADO);

        anuncioRepository.save(anuncio);

        Pedido salvo = pedidoRepository.save(pedido);

        return toResponseDTO(salvo);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarMinhasCompras() {

        User comprador =
                authenticatedUserService.getAuthenticatedUser();

        return pedidoRepository
                .findByCompradorIdOrderByCreatedAtDesc(
                        comprador.getId()
                )
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarMinhasVendas() {

        User vendedor =
                authenticatedUserService.getAuthenticatedUser();

        return pedidoRepository
                .findByVendedorIdOrderByCreatedAtDesc(
                        vendedor.getId()
                )
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarMinhaCompra(Integer id) {

        User comprador =
                authenticatedUserService.getAuthenticatedUser();

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pedido não encontrado"
                        )
                );

        if (!pedido.getComprador().getId()
                .equals(comprador.getId())) {
            throw new ResourceNotFoundException(
                    "Pedido não encontrado"
            );
        }

        return toResponseDTO(pedido);
    }

    private PedidoResponseDTO toResponseDTO(Pedido pedido) {

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getAnuncio().getId(),
                pedido.getAnuncio().getTitulo(),
                pedido.getComprador().getId(),
                pedido.getVendedor().getId(),
                pedido.getValorTotal(),
                pedido.getStatus(),
                pedido.getCreatedAt(),
                pedido.getUpdatedAt()
        );
    }


    @Transactional(readOnly = true)
    public Pedido buscarPedidoParaCheckout(Integer pedidoId) {

        User comprador =
                authenticatedUserService.getAuthenticatedUser();

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pedido não encontrado"
                        )
                );

        if (!pedido.getComprador().getId()
                .equals(comprador.getId())) {
            throw new ResourceNotFoundException(
                    "Pedido não encontrado"
            );
        }

        if (pedido.getStatus() != PedidoStatus.PENDENTE_PAGAMENTO) {
            throw new BusinessException(
                    "O pedido não está pendente de pagamento"
            );
        }

        // Inicializa os dados necessários dentro da transação.
        pedido.getAnuncio().getTitulo();

        return pedido;
    }

    @Transactional
    public void associarPreferencia(
            Integer pedidoId,
            String preferenceId
    ) {
        User comprador =
                authenticatedUserService.getAuthenticatedUser();

        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pedido não encontrado"
                        )
                );

        if (!pedido.getComprador().getId()
                .equals(comprador.getId())) {
            throw new ResourceNotFoundException(
                    "Pedido não encontrado"
            );
        }

        if (pedido.getStatus() != PedidoStatus.PENDENTE_PAGAMENTO) {
            throw new BusinessException(
                    "O pedido não está pendente de pagamento"
            );
        }

        if (preferenceId == null || preferenceId.isBlank()) {
            throw new BusinessException(
                    "Identificador de preferência inválido"
            );
        }

        if (pedido.getMercadoPagoPreferenceId() != null) {
            throw new BusinessException(
                    "O pedido já possui uma preferência"
            );
        }

        pedido.setMercadoPagoPreferenceId(preferenceId);

        pedidoRepository.save(pedido);
    }

}
