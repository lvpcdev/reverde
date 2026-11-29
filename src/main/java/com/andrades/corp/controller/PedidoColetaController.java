package com.andrades.corp.controller;

import com.andrades.corp.dto.ClienteDTO.*;
import com.andrades.corp.dto.PedidoColetaDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.PedidoColetaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
@RestController
@RequestMapping("/pedidos-coleta")
public class PedidoColetaController {

    private final PedidoColetaService pedidoColetaService;

    public PedidoColetaController(PedidoColetaService pedidoColetaService) {
        this.pedidoColetaService = pedidoColetaService;
    }

    @PostMapping
    public ResponseEntity<PedidoColetaResponseDTO> criar(@Valid @RequestBody PedidoColetaRequestDTO dto) {
        PedidoColetaResponseDTO pedido = pedidoColetaService.criar(dto);
        return ResponseEntity.created(URI.create("/pedidos-coleta/" + pedido.id())).body(pedido);
    }

    @GetMapping
    public List<PedidoColetaResponseDTO> listarTodos() {
        return pedidoColetaService.listarTodos();
    }

    @GetMapping("/{id}")
    public PedidoColetaResponseDTO buscarPorId(@PathVariable Long id) {
        return pedidoColetaService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public PedidoColetaResponseDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PedidoColetaAtualizacaoRequestDTO dto
    ) {
        return pedidoColetaService.atualizar(id, dto);
    }

    @Papeis(Papel.CLIENTE)
    @PostMapping("/cliente")
    public ResponseEntity<PedidoColetaResponseDTO> criarComoCliente(@Valid @RequestBody PedidoColetaClienteRequestDTO dto) {
        PedidoColetaResponseDTO pedido = pedidoColetaService.criarComoCliente(dto);
        return ResponseEntity.created(URI.create("/pedidos-coleta/" + pedido.id())).body(pedido);
    }

    @PostMapping("/{id}/concluir")
    public PedidoColetaResponseDTO concluir(@PathVariable Long id, @Valid @RequestBody ConcluirPedidoColetaRequestDTO dto) {
        return pedidoColetaService.concluir(id, dto);
    }

    @Papeis(Papel.CLIENTE)
    @PostMapping("/meus")
    public List<PedidoColetaResponseDTO> listarDoCliente(@Valid @RequestBody LoginClienteRequestDTO dto) {
        return pedidoColetaService.listarDoCliente(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pedidoColetaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
