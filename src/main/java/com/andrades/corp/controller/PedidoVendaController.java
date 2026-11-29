package com.andrades.corp.controller;

import com.andrades.corp.dto.PedidoVendaDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.PedidoVendaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;

@Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
@RestController
@RequestMapping("/pedidos-venda")
public class PedidoVendaController {

    private final PedidoVendaService pedidoVendaService;

    public PedidoVendaController(PedidoVendaService pedidoVendaService) {
        this.pedidoVendaService = pedidoVendaService;
    }


    @GetMapping
    public List<PedidoVendaResponseDTO> listarTodos() {
        return pedidoVendaService.listarTodos();
    }

    @GetMapping("/{id}")
    public PedidoVendaResponseDTO buscarPorId(@PathVariable Long id) {
        return pedidoVendaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<PedidoVendaResponseDTO> criar(@Valid @RequestBody PedidoVendaRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        PedidoVendaResponseDTO pedido = pedidoVendaService.criar(dto, autenticado);
        return ResponseEntity.created(URI.create("/pedidos-venda/" + pedido.id())).body(pedido);
    }

    @PutMapping("/{id}")
    public PedidoVendaResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody PedidoVendaRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        return pedidoVendaService.atualizar(id, dto, autenticado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pedidoVendaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}