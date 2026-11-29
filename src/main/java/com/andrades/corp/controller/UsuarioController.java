package com.andrades.corp.controller;

import com.andrades.corp.dto.UsuarioDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.security.Publico;
import com.andrades.corp.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Papeis(Papel.ADMINISTRADOR)
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }


    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        UsuarioResponseDTO usuario = usuarioService.criar(dto, autenticado);
        return ResponseEntity.created(URI.create("/usuarios/" + usuario.id())).body(usuario);
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequestDTO dto) {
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

    @GetMapping("/inativos")
    public List<UsuarioResponseDTO> listarInativos() {
        return usuarioService.listarInativos();
    }

    @Publico
    @PostMapping("/login")
    public LoginUsuarioResponseDTO autenticar(@Valid @RequestBody LoginRequestDTO dto) {
        return usuarioService.autenticar(dto);
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        usuarioService.inativar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativar(@PathVariable Long id) {
        usuarioService.reativar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/anonimizar")
    public ResponseEntity<Void> anonimizar(@PathVariable Long id, @RequestAttribute("autenticado") Autenticado autenticado) {
        usuarioService.anonimizar(id, autenticado);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/perfil")
    public UsuarioResponseDTO alterarPerfil(@PathVariable Long id, @Valid @RequestBody AlterarPerfilRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        return usuarioService.alterarPerfil(id, dto, autenticado);
    }
}
