package com.andrades.corp.controller;

import com.andrades.corp.dto.BaixaEstoqueDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.BaixaEstoqueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Papeis(Papel.ADMINISTRADOR)
@RestController
public class BaixaEstoqueController {

    private final BaixaEstoqueService baixaEstoqueService;

    public BaixaEstoqueController(BaixaEstoqueService baixaEstoqueService) {
        this.baixaEstoqueService = baixaEstoqueService;
    }

    @PostMapping("/residuos/{residuoId}/baixas-estoque")
    public ResponseEntity<BaixaEstoqueResponseDTO> baixar(@PathVariable Long residuoId, @Valid @RequestBody BaixaEstoqueRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(baixaEstoqueService.baixar(residuoId, dto, autenticado));
    }

    @GetMapping("/baixas-estoque")
    public List<BaixaEstoqueResponseDTO> listar(@RequestParam(required = false) Long residuoId, @RequestAttribute("autenticado") Autenticado autenticado) {
        return baixaEstoqueService.listar(residuoId, autenticado);
    }
}
