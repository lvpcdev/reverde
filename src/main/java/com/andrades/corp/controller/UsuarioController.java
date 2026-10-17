package com.andrades.corp.controller;

import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public UsuarioResponseDTO cadastrarUsuario(@Valid @RequestBody UsuarioRequestDTO dto) {
        return usuarioService.cadastrarUsuario(dto);
    }

    @PutMapping("/{codigo}")
    public UsuarioResponseDTO atualizarUsuario(@Valid @RequestBody UsuarioRequestDTO dto, @PathVariable Long codigo) {
        return usuarioService.atualizarUsuario(dto, codigo);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> deletarUsuario(@PathVariable Long codigo) {
        usuarioService.removerUsuario(codigo);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{codigo}")
    public UsuarioResponseDTO buscarUsuarioPorCodigo(@PathVariable Long codigo) {
        return usuarioService.buscarUsuarioPorCodigo(codigo);
    }

    @GetMapping
    public List<UsuarioResponseDTO> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }
}
