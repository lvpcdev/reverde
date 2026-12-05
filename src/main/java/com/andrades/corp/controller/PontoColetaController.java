package com.andrades.corp.controller;

import com.andrades.corp.dto.PontoColetaDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.PontoColetaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Papeis({Papel.ADMINISTRADOR, Papel.CLIENTE, Papel.FUNCIONARIO})
@RestController
@RequestMapping("/pontos-coleta")
public class PontoColetaController {

    private final PontoColetaService pontoColetaService;

    public PontoColetaController(PontoColetaService pontoColetaService){
        this.pontoColetaService = pontoColetaService;
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @PostMapping
    public ResponseEntity<PontoColetaResponseDTO> criar(@Valid @RequestBody PontoColetaRequestDTO dto){
        PontoColetaResponseDTO pontoColeta = pontoColetaService.criar(dto);
        return ResponseEntity.created(URI.create("/pontos-coleta/" + pontoColeta.id())).body(pontoColeta);
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @PutMapping("/{id}")
    public PontoColetaResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody PontoColetaRequestDTO dto){
        return pontoColetaService.atualizar(dto, id);
    }

    @GetMapping("/{id}")
    public PontoColetaResponseDTO buscarPorId(@PathVariable Long id){
        return pontoColetaService.buscarPorId(id);
    }

    @GetMapping("/buscar")
    public PontoColetaResponseDTO buscarPorNome(@RequestParam String nome) {
        return pontoColetaService.buscarPorNome(nome);
    }

    @GetMapping
    public List<PontoColetaResponseDTO> listarTodos(){
        return pontoColetaService.listarTodos();
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @GetMapping("/inativos")
    public List<PontoColetaResponseDTO> listarInativos(){
        return pontoColetaService.listarInativos();
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        pontoColetaService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    @Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(@PathVariable Long id) {
        pontoColetaService.reativar(id);
        return ResponseEntity.noContent().build();
    }

}
