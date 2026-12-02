
package com.unifor.segundachance.entity;

import com.unifor.segundachance.entity.enums.PedidoStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pedido_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "anuncio_id", nullable = false)
    private Anuncio anuncio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comprador_id", nullable = false)
    private User comprador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendedor_id", nullable = false)
    private User vendedor;

    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(name = "reserva_expira_em")
    private LocalDateTime reservaExpiraEm;

    @Column(name = "mercadopago_preference_id", length = 255)
    private String mercadoPagoPreferenceId;

    @Column(name = "mercadopago_pagamento_id", unique = true)
    private Long mercadoPagoPagamentoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 24)
    private PedidoStatus status = PedidoStatus.PENDENTE_PAGAMENTO;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Pedido() {
    }

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (status == null) {
            status = PedidoStatus.PENDENTE_PAGAMENTO;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Anuncio getAnuncio() {
        return anuncio;
    }

    public LocalDateTime getReservaExpiraEm() {
        return reservaExpiraEm;
    }

    public Long getMercadoPagoPagamentoId() {
        return mercadoPagoPagamentoId;
    }

    public void setAnuncio(Anuncio anuncio) {
        this.anuncio = anuncio;
    }

    public String getMercadoPagoPreferenceId() {
        return mercadoPagoPreferenceId;
    }

    public User getComprador() {
        return comprador;
    }

    public void setComprador(User comprador) {
        this.comprador = comprador;
    }

    public User getVendedor() {
        return vendedor;
    }

    public void setVendedor(User vendedor) {
        this.vendedor = vendedor;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public void setReservaExpiraEm(LocalDateTime reservaExpiraEm) {
        this.reservaExpiraEm = reservaExpiraEm;
    }

    public PedidoStatus getStatus() {
        return status;
    }

    public void setMercadoPagoPreferenceId(String mercadoPagoPreferenceId) {
        this.mercadoPagoPreferenceId = mercadoPagoPreferenceId;
    }

    public void setStatus(PedidoStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setMercadoPagoPagamentoId(Long mercadoPagoPagamentoId) {
        this.mercadoPagoPagamentoId = mercadoPagoPagamentoId;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
