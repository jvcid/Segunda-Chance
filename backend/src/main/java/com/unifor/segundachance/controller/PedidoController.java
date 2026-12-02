
package com.unifor.segundachance.controller;

import com.unifor.segundachance.dto.request.PedidoRequestDTO;
import com.unifor.segundachance.dto.response.PedidoResponseDTO;
import com.unifor.segundachance.service.PedidoService;
import com.unifor.segundachance.dto.response.CheckoutResponseDTO;
import com.unifor.segundachance.service.CheckoutService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {


    private final PedidoService pedidoService;
    private final CheckoutService checkoutService;

    public PedidoController(
            PedidoService pedidoService,
            CheckoutService checkoutService
    ) {
        this.pedidoService = pedidoService;
        this.checkoutService = checkoutService;
    }

    @GetMapping("/vendas")
    public List<PedidoResponseDTO> minhasVendas() {
        return pedidoService.listarMinhasVendas();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponseDTO criarPedido(
            @Valid @RequestBody PedidoRequestDTO request
    ) {
        return pedidoService.criarPedido(request.anuncioId());
    }


    @PostMapping("/checkout")
    public CheckoutResponseDTO iniciarCheckout(
            @Valid @RequestBody PedidoRequestDTO request
    ) {
        return checkoutService.iniciarCheckout(
                request.anuncioId()
        );
    }


    @GetMapping("/me")
    public List<PedidoResponseDTO> minhasCompras() {
        return pedidoService.listarMinhasCompras();
    }

    @GetMapping("/{id}")
    public PedidoResponseDTO buscarPedido(
            @PathVariable Integer id
    ) {
        return pedidoService.buscarMinhaCompra(id);
    }
}
