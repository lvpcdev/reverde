package com.andrades.corp.controller;

import com.andrades.corp.dto.PessoaFisicaDTO.*;
import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.enums.Papel;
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

    @Papeis(Papel.CLIENTE)
    @PutMapping("/{id}")
    public PessoaFisicaResponseDTO atualizar(@Valid @RequestBody AtualizarPessoaFisicaRequestDTO dto, @PathVariable Long id) {
        return pessoaFisicaService.atualizar(dto, id);
    }

    @Papeis({Papel.FUNCIONARIO, Papel.CLIENTE, Papel.ADMINISTRADOR})
    @GetMapping("/{id}")
    public PessoaFisicaResponseDTO buscarPorId(@PathVariable Long id) {
        return pessoaFisicaService.buscarPorId(id);
    }

    @GetMapping
    public List<PessoaFisicaResponseDTO> listarTodos() {
        return pessoaFisicaService.listarTodos();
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

    @PostMapping("/{id}/anonimizar")
    public ResponseEntity<Void> anonimizar(@PathVariable Long id, @Valid @RequestBody AutorizacaoRequestDTO dto) {
        pessoaFisicaService.anonimizar(id, dto);
        return ResponseEntity.noContent().build();
    }
}

