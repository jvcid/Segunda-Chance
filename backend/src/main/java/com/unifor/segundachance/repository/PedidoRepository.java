
package com.unifor.segundachance.repository;

import com.unifor.segundachance.entity.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.unifor.segundachance.entity.enums.PedidoStatus;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // Lista as compras de um usuário.
    List<Pedido> findByCompradorIdOrderByCreatedAtDesc(
            Integer compradorId
    );

    // Lista as vendas de um usuário.
    List<Pedido> findByVendedorIdOrderByCreatedAtDesc(
            Integer vendedorId
    );

    Optional<Pedido> findFirstByAnuncio_IdAndComprador_IdAndStatusAndReservaExpiraEmAfterOrderByCreatedAtDesc(
            Integer anuncioId,
            Integer compradorId,
            PedidoStatus status,
            LocalDateTime agora
    );

    // Busca um pedido com bloqueio pessimista.
    // Mantido para compatibilidade com os testes existentes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pedido p WHERE p.id = :id")
    Optional<Pedido> findWithLockById(
            @Param("id") Integer id
    );

    // Busca um pedido com bloqueio pessimista.
    // Utilizado pela conciliação de pagamentos.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pedido p WHERE p.id = :id")
    Optional<Pedido> findByIdForUpdate(
            @Param("id") Integer id
    );

    // Verifica se um pagamento do Mercado Pago
    // já foi associado a outro pedido.
    boolean existsByMercadoPagoPagamentoIdAndIdNot(
            Long pagamentoId,
            Integer pedidoId
    );
}
