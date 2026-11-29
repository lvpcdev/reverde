package com.andrades.corp.controller;

import com.andrades.corp.dto.PessoaJuridicaDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.PessoaJuridicaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Papeis({Papel.FUNCIONARIO, Papel.ADMINISTRADOR})
@RestController
@RequestMapping("/pessoas/juridica")
public class PessoaJuridicaController {

    private final PessoaJuridicaService pessoaJuridicaService;

    public PessoaJuridicaController(PessoaJuridicaService pessoaJuridicaService) {
        this.pessoaJuridicaService = pessoaJuridicaService;
    }

    @PostMapping
    public ResponseEntity<PessoaJuridicaCriadaResponseDTO> criar(@Valid @RequestBody CriarPessoaJuridicaRequestDTO dto) {
        PessoaJuridicaCriadaResponseDTO response = pessoaJuridicaService.criar(dto);
        return ResponseEntity.created(URI.create("/pessoas/juridica/" + response.pessoa().id())).body(response);
    }

    @Papeis(Papel.CLIENTE)
    @PutMapping("/{id}")
    public PessoaJuridicaResponseDTO atualizar(@Valid @RequestBody AtualizarPessoaJuridicaRequestDTO dto, @PathVariable Long id) {
        return pessoaJuridicaService.atualizar(dto, id);
    }

    @Papeis({Papel.CLIENTE, Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @GetMapping("/{id}")
    public PessoaJuridicaResponseDTO buscarPorId(@PathVariable Long id) {
        return pessoaJuridicaService.buscarPorId(id);
    }

    @GetMapping
    public List<PessoaJuridicaResponseDTO> listarTodos() {
        return pessoaJuridicaService.listarTodos();
    }

    @GetMapping("/inativos")
    public List<PessoaJuridicaResponseDTO> listarInativos() {
        return pessoaJuridicaService.listarInativos();
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        pessoaJuridicaService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(@PathVariable Long id) {
        pessoaJuridicaService.reativar(id);
        return ResponseEntity.noContent().build();
    }

}
