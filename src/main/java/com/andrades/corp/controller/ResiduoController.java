package com.andrades.corp.controller;


import com.andrades.corp.dto.ResiduoDTO.ResiduoRequestDTO;
import com.andrades.corp.dto.ResiduoDTO.ResiduoResponseDTO;
import com.andrades.corp.enums.Categoria;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.service.ResiduoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Papeis({Papel.ADMINISTRADOR, Papel.FUNCIONARIO})
@RestController
@RequestMapping("/residuos")
public class ResiduoController {
    private final ResiduoService residuoService;

    public ResiduoController(ResiduoService residuoService) {
        this.residuoService = residuoService;
    }

    @PostMapping
    public ResponseEntity<ResiduoResponseDTO> criar(@Valid @RequestBody ResiduoRequestDTO dto) {
        ResiduoResponseDTO residuo = residuoService.criar(dto);
        return ResponseEntity.created(URI.create("/residuos/" + residuo.id())).body(residuo);
    }

    @GetMapping("/{id}")
    public ResiduoResponseDTO buscarPorId(@PathVariable Long id) {
        return residuoService.buscarPorId(id);
    }

    @GetMapping
    public List<ResiduoResponseDTO> listarTodos(@RequestParam(required = false) Categoria categoria) {
        if (categoria == null) return residuoService.listarTodos();
        return residuoService.listarPorCategoria(categoria);
    }

    @GetMapping("/inativos")
    public List<ResiduoResponseDTO> listarInativos(@RequestParam(required = false) Categoria categoria) {
        if (categoria == null) return residuoService.listarInativos();
        return residuoService.listarInativosPorCategoria(categoria);
    }

    @PutMapping("/{id}")
    public ResiduoResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody ResiduoRequestDTO dto) {
        return residuoService.atualizar(id, dto);
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        residuoService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(@PathVariable Long id) {
        residuoService.reativar(id);
        return ResponseEntity.noContent().build();
    }
}
