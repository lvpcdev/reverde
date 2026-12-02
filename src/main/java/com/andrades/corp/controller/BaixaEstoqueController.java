package com.andrades.corp.controller;

import com.andrades.corp.dto.BaixaEstoqueDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.enums.StatusBaixa;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.BaixaEstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BaixaEstoqueController {

    private final BaixaEstoqueService baixaEstoqueService;

    public BaixaEstoqueController(BaixaEstoqueService baixaEstoqueService) {
        this.baixaEstoqueService = baixaEstoqueService;
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @PostMapping("/residuos/{residuoId}/baixas-estoque")
    public ResponseEntity<BaixaEstoqueResponseDTO> solicitar(@PathVariable Long residuoId, @Valid @RequestBody BaixaEstoqueRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(baixaEstoqueService.solicitar(residuoId, dto, autenticado));
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @PutMapping("/baixas-estoque/{id}")
    public BaixaEstoqueResponseDTO editar(@PathVariable Long id, @Valid @RequestBody BaixaEstoqueRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        return baixaEstoqueService.editar(id, dto, autenticado);
    }

    @Papeis(Papel.ADMINISTRADOR)
    @PostMapping("/baixas-estoque/{id}/aprovar")
    public BaixaEstoqueResponseDTO aprovar(@PathVariable Long id, @RequestAttribute("autenticado") Autenticado autenticado) {
        return baixaEstoqueService.aprovar(id, autenticado);
    }

    @Papeis(Papel.ADMINISTRADOR)
    @PostMapping("/baixas-estoque/{id}/cancelar")
    public BaixaEstoqueResponseDTO cancelar(@PathVariable Long id, @RequestAttribute("autenticado") Autenticado autenticado) {
        return baixaEstoqueService.cancelar(id, autenticado);
    }

    @Papeis(Papel.ADMINISTRADOR)
    @DeleteMapping("/baixas-estoque/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id, @RequestAttribute("autenticado") Autenticado autenticado) {
        baixaEstoqueService.remover(id, autenticado);
        return ResponseEntity.noContent().build();
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @GetMapping("/baixas-estoque")
    public List<BaixaEstoqueResponseDTO> listar(@RequestParam(required = false) Long residuoId, @RequestParam(required = false) StatusBaixa status, @RequestAttribute("autenticado") Autenticado autenticado) {
        return baixaEstoqueService.listar(residuoId, status, autenticado);
    }
}
