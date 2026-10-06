package com.andrades.corp.controller;


import com.andrades.corp.dto.ResiduoDTO.ResiduoRequestDTO;
import com.andrades.corp.dto.ResiduoDTO.ResiduoResponseDTO;
import com.andrades.corp.service.ResiduoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/residuos")
public class ResiduoController {
    private final ResiduoService residuoService;

    public ResiduoController(ResiduoService residuoService) {
        this.residuoService = residuoService;
    }

    @PostMapping
    public ResiduoResponseDTO cadastrarResiduo(@Valid @RequestBody ResiduoRequestDTO dto, @RequestParam Integer categoriaId) {
        return residuoService.cadastrarResiduo(dto, categoriaId);
    }

    @GetMapping()
    public List<ResiduoResponseDTO> listarPorCategoria(@RequestParam Integer categoriaId) {
        return residuoService.listarPorCategoria(categoriaId);
    }
}
