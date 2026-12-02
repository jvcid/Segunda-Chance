
package com.unifor.segundachance.service;

import com.unifor.segundachance.dto.response.PagamentoConsultadoDTO;
import com.unifor.segundachance.entity.Anuncio;
import com.unifor.segundachance.entity.Pedido;
import com.unifor.segundachance.entity.enums.PedidoStatus;
import com.unifor.segundachance.entity.enums.StatusAnuncio;
import com.unifor.segundachance.exception.BusinessException;
import com.unifor.segundachance.repository.AnuncioRepository;
import com.unifor.segundachance.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoConfirmacaoService {

    private final PedidoRepository pedidoRepository;
    private final AnuncioRepository anuncioRepository;

    public PagamentoConfirmacaoService(
            PedidoRepository pedidoRepository,
            AnuncioRepository anuncioRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.anuncioRepository = anuncioRepository;
    }

    @Transactional
    public void confirmar(Integer pedidoId, PagamentoConsultadoDTO pagamento) {

        Pedido referencia = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new BusinessException("Pedido não encontrado"));

        Anuncio anuncio = anuncioRepository
                .findWithLockById(referencia.getAnuncio().getId())
                .orElseThrow(() -> new BusinessException("Anúncio não encontrado"));

        Pedido pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() -> new BusinessException("Pedido não encontrado"));

        if (!pedido.getAnuncio().getId().equals(anuncio.getId())) {
            throw new BusinessException("Inconsistência entre pedido e anúncio");
        }

        if (pagamento == null || pagamento.pagamentoId() == null
                || pagamento.pagamentoId() <= 0) {
            throw new BusinessException("Identificador de pagamento inválido");
        }

        if (!pedido.getId().toString().equals(pagamento.pedidoReferencia())) {
            throw new BusinessException("Referência externa divergente");
        }

        if (!"approved".equals(pagamento.status())) {
            throw new BusinessException("Pagamento não aprovado");
        }

        if (!"BRL".equals(pagamento.moeda())) {
            throw new BusinessException("Moeda inválida");
        }

        if (pagamento.valor() == null
                || pedido.getValorTotal().compareTo(pagamento.valor()) != 0) {
            throw new BusinessException("Valor do pagamento divergente");
        }

        if (pedidoRepository.existsByMercadoPagoPagamentoIdAndIdNot(
                pagamento.pagamentoId(), pedidoId)) {
            throw new BusinessException("Pagamento já associado a outro pedido");
        }

        // Idempotência: não processar novamente um pagamento confirmado.
        if (pedido.getStatus() == PedidoStatus.PAGO) {
            if (pagamento.pagamentoId().equals(pedido.getMercadoPagoPagamentoId())
                    && anuncio.getStatus() == StatusAnuncio.FINALIZADO) {
                return;
            }

            throw new BusinessException("Pedido já pago com informações divergentes");
        }

        if (pedido.getStatus() != PedidoStatus.PENDENTE_PAGAMENTO) {
            throw new BusinessException("Pedido não está pendente");
        }

        if (anuncio.getStatus() != StatusAnuncio.RESERVADO) {
            throw new BusinessException("Anúncio não está reservado");
        }

        // Permite conciliar uma confirmação tardia enquanto
        // a reserva ainda pertence ao pedido e não foi liberada.
        if (pedido.getReservaExpiraEm() == null) {
            throw new BusinessException("Pedido sem prazo de reserva");
        }

        pedido.setMercadoPagoPagamentoId(pagamento.pagamentoId());
        pedido.setStatus(PedidoStatus.PAGO);
        anuncio.setStatus(StatusAnuncio.FINALIZADO);

        pedidoRepository.save(pedido);
        anuncioRepository.save(anuncio);
    }
}
