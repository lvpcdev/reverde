package com.andrades.corp.controller;

import com.andrades.corp.dto.PedidoVendaDTO;
import com.andrades.corp.service.PedidoVendaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pedidos-venda")
public class PedidoVendaController {

    private final PedidoVendaService pedidoVendaService;

    public PedidoVendaController(PedidoVendaService pedidoVendaService) {
        this.pedidoVendaService = pedidoVendaService;
    }

    @PostMapping
    public ResponseEntity<PedidoVendaDTO> criar(@RequestBody @Valid PedidoVendaDTO dto) {
        PedidoVendaDTO novoPedido = pedidoVendaService.salvar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoPedido);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoVendaDTO> buscarPorId(@PathVariable UUID id) {
        PedidoVendaDTO pedido = pedidoVendaService.buscarPorId(id);
        return ResponseEntity.ok(pedido);
    }

    @GetMapping
    public ResponseEntity<Page<PedidoVendaDTO>> listarTodos(Pageable pageable) {
        Page<PedidoVendaDTO> pedidos = pedidoVendaService.listarTodos(pageable);
        return ResponseEntity.ok(pedidos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoVendaDTO> atualizar(@PathVariable UUID id, @RequestBody @Valid PedidoVendaDTO dto) {
        PedidoVendaDTO pedidoAtualizado = pedidoVendaService.atualizar(id, dto);
        return ResponseEntity.ok(pedidoAtualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable UUID id) {
        pedidoVendaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}