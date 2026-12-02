
package com.unifor.segundachance.service;

import com.unifor.segundachance.entity.Anuncio;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.entity.enums.PedidoStatus;
import com.unifor.segundachance.entity.enums.StatusAnuncio;
import com.unifor.segundachance.exception.BusinessException;
import com.unifor.segundachance.exception.ResourceNotFoundException;
import com.unifor.segundachance.repository.AnuncioRepository;
import com.unifor.segundachance.repository.PedidoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReservaService {

    private final PedidoRepository pedidoRepository;
    private final AnuncioRepository anuncioRepository;

    public ReservaService(
            PedidoRepository pedidoRepository,
            AnuncioRepository anuncioRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.anuncioRepository = anuncioRepository;
    }

    @Transactional
    public boolean cancelarReservaExpirada(Integer pedidoId) {

        Pedido referencia = pedidoRepository.findById(pedidoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pedido não encontrado"
                        )
                );

        Integer anuncioId = referencia.getAnuncio().getId();

        Anuncio anuncio = anuncioRepository
                .findWithLockById(anuncioId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Anúncio não encontrado"
                        )
                );

        Pedido pedido = pedidoRepository
                .findWithLockById(pedidoId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Pedido não encontrado"
                        )
                );

        if (!pedido.getAnuncio().getId().equals(anuncio.getId())) {
            throw new BusinessException(
                    "Inconsistência entre pedido e anúncio"
            );
        }

        if (pedido.getStatus() != PedidoStatus.PENDENTE_PAGAMENTO) {
            return false;
        }

        LocalDateTime expiracao = pedido.getReservaExpiraEm();

        if (expiracao == null
                || expiracao.isAfter(LocalDateTime.now())) {
            return false;
        }

        if (anuncio.getStatus() != StatusAnuncio.RESERVADO) {
            throw new BusinessException(
                    "O anúncio não está reservado"
            );
        }

        pedido.setStatus(PedidoStatus.CANCELADO);
        anuncio.setStatus(StatusAnuncio.DISPONIVEL);

        pedidoRepository.save(pedido);
        anuncioRepository.save(anuncio);

        return true;
    }
}
