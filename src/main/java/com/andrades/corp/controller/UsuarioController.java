package com.andrades.corp.controller;

import com.andrades.corp.dto.UsuarioDTO;
import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        UsuarioDTO.UsuarioResponseDTO usuario = usuarioService.criar(dto);
        return ResponseEntity.created(URI.create("/usuario/" + usuario.id())).body(usuario);
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(@Valid @RequestBody UsuarioRequestDTO dto, @PathVariable Long id) {
        return usuarioService.atualizar(dto, id);
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @GetMapping
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioService.listarTodos();
    }
}
