package com.andrades.corp.controller;


import com.andrades.corp.dto.ResiduoDTO.ResiduoRequestDTO;
import com.andrades.corp.dto.ResiduoDTO.ResiduoResponseDTO;
import com.andrades.corp.service.ResiduoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/residuos")
public class ResiduoController {
    private final ResiduoService residuoService;

    public ResiduoController(ResiduoService residuoService) {
        this.residuoService = residuoService;
    }

    @PostMapping
    public ResponseEntity<ResiduoResponseDTO> criar(@Valid @RequestBody ResiduoRequestDTO dto, @RequestParam Integer categoriaId) {
        ResiduoResponseDTO residuo = residuoService.criar(dto, categoriaId);
        return ResponseEntity.created(URI.create("/residuos/" + residuo.codigo())).body(residuo);
    }

    @GetMapping("/{codigo}")
    public ResiduoResponseDTO buscarPorCodigo(@PathVariable Long codigo) {
        return residuoService.buscarPorCodigo(codigo);
    }

    @GetMapping
    public List<ResiduoResponseDTO> listarTodos(@RequestParam(required = false) Integer categoriaId) {
        if (categoriaId == null) return residuoService.listarTodos();
        return residuoService.listarPorCategoria(categoriaId);
    }

    @PutMapping("/{codigo}")
    public ResiduoResponseDTO atualizar(@PathVariable Long codigo, @Valid @RequestBody ResiduoRequestDTO dto) {
        return residuoService.atualizar(codigo, dto);
    }
}
