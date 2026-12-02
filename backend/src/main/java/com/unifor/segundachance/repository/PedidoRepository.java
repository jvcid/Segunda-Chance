package com.unifor.segundachance.repository;

import com.unifor.segundachance.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository
        extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByCompradorIdOrderByCreatedAtDesc(Integer id);

    List<Pedido> findByVendedorIdOrderByCreatedAtDesc(Integer id);
}
