
package com.unifor.segundachance.controller;

import com.unifor.segundachance.dto.request.PedidoRequestDTO;
import com.unifor.segundachance.dto.response.PedidoResponseDTO;
import com.unifor.segundachance.service.PedidoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponseDTO criarPedido(
            @Valid @RequestBody PedidoRequestDTO request
    ) {
        return pedidoService.criarPedido(request.anuncioId());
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
