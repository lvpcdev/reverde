package com.andrades.corp.controller;

import com.andrades.corp.dto.PessoaFisicaDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.security.Publico;
import com.andrades.corp.service.PessoaFisicaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Papeis({Papel.FUNCIONARIO, Papel.ADMINISTRADOR})
@RestController
@RequestMapping("/pessoas/fisica")
public class PessoaFisicaController {
    private final PessoaFisicaService pessoaFisicaService;

    public PessoaFisicaController(PessoaFisicaService pessoaFisicaService) {
        this.pessoaFisicaService = pessoaFisicaService;
    }

    @Publico
    @PostMapping
    public ResponseEntity<PessoaFisicaResponseDTO> criar(@Valid @RequestBody PessoaFisicaCadastroRequestDTO dto) {
        PessoaFisicaResponseDTO response = pessoaFisicaService.criar(dto);
        return ResponseEntity.created(URI.create("/pessoas/fisica/" + response.id())).body(response);
    }

    @GetMapping
    public List<PessoaFisicaResponseDTO> listarTodos() {
        return pessoaFisicaService.listarTodos();
    }

    @Papeis(Papel.CLIENTE)
    @PutMapping("/{id}")
    public PessoaFisicaResponseDTO atualizar(@Valid @RequestBody PessoaFisicaRequestDTO dto, @PathVariable Long id, @RequestAttribute("autenticado") Autenticado autenticado) {
        return pessoaFisicaService.atualizar(dto, id, autenticado);
    }

    @Papeis({Papel.FUNCIONARIO, Papel.CLIENTE, Papel.ADMINISTRADOR})
    @GetMapping("/{id}")
    public PessoaFisicaResponseDTO buscarPorId(@PathVariable Long id, @RequestAttribute("autenticado") Autenticado autenticado) {
        return pessoaFisicaService.buscarPorId(id, autenticado);
    }

    @Papeis(Papel.ADMINISTRADOR)
    @PostMapping("/{id}/anonimizar")
    public ResponseEntity<Void> anonimizar(@PathVariable Long id, @RequestAttribute("autenticado") Autenticado autenticado) {
        pessoaFisicaService.anonimizar(id, autenticado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/inativos")
    public List<PessoaFisicaResponseDTO> listarInativos() {
        return pessoaFisicaService.listarInativos();
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        pessoaFisicaService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(@PathVariable Long id) {
        pessoaFisicaService.reativar(id);
        return ResponseEntity.noContent().build();
    }
}

