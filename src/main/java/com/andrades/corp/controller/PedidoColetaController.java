package com.andrades.corp.controller;

import com.andrades.corp.dto.PedidoColetaDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.PedidoColetaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public List<PedidoColetaResponseDTO> listarTodos() {
        return pedidoColetaService.listarTodos();
    }

    @GetMapping("/{id}")
    public PedidoColetaResponseDTO buscarPorId(@PathVariable Long id) {
        return pedidoColetaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<PedidoColetaResponseDTO> criar(@Valid @RequestBody PedidoColetaRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        PedidoColetaResponseDTO pedido = pedidoColetaService.criar(dto, autenticado);
        return ResponseEntity.created(URI.create("/pedidos-coleta/" + pedido.id())).body(pedido);
    }

    @PutMapping("/{id}")
    public PedidoColetaResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody PedidoColetaAtualizacaoRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        return pedidoColetaService.atualizar(id, dto, autenticado);
    }

    @Papeis(Papel.CLIENTE)
    @PostMapping("/cliente")
    public ResponseEntity<PedidoColetaResponseDTO> criarComoCliente(@Valid @RequestBody PedidoColetaClienteRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        PedidoColetaResponseDTO pedido = pedidoColetaService.criarComoCliente(dto, autenticado);
        return ResponseEntity.created(URI.create("/pedidos-coleta/" + pedido.id())).body(pedido);
    }

    @PostMapping("/{id}/concluir")
    public PedidoColetaResponseDTO concluir(@PathVariable Long id, @Valid @RequestBody ConcluirPedidoColetaRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        return pedidoColetaService.concluir(id, dto, autenticado);
    }

    @Papeis(Papel.CLIENTE)
    @GetMapping("/meus")
    public List<PedidoColetaResponseDTO> listarDoCliente(@RequestAttribute("autenticado") Autenticado autenticado) {
        return pedidoColetaService.listarDoCliente(autenticado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pedidoColetaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
