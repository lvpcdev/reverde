package com.andrades.corp.controller;

import com.andrades.corp.dto.ClienteDTO.*;
import com.andrades.corp.enums.Papel;
import com.andrades.corp.security.Autenticado;
import com.andrades.corp.security.Papeis;
import com.andrades.corp.security.Publico;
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

    @Publico
    @PostMapping("/login")
    public ClienteResponseDTO login(@Valid @RequestBody LoginClienteRequestDTO dto) {
        return clienteService.login(dto);
    }

    @Papeis(Papel.CLIENTE)
    @PatchMapping("/senha")
    public ResponseEntity<Void> trocarSenha(@Valid @RequestBody TrocarSenhaRequestDTO dto, @RequestAttribute("autenticado") Autenticado autenticado) {
        clienteService.trocarSenha(autenticado, dto);
        return ResponseEntity.noContent().build();
    }
}
