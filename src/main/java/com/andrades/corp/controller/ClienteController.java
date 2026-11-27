package com.andrades.corp.controller;

import com.andrades.corp.dto.ClienteDTO.*;
import com.andrades.corp.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping("/login")
    public ClienteResponseDTO login(@Valid @RequestBody LoginClienteRequestDTO dto) {
        return clienteService.login(dto);
    }

    @PatchMapping("/{id}/senha")
    public ResponseEntity<Void> trocarSenha(@PathVariable Long id, @Valid @RequestBody TrocarSenhaRequestDTO dto) {
        clienteService.trocarSenha(id, dto);
        return ResponseEntity.noContent().build();
    }
}
