package com.andrades.corp.controller;

import com.andrades.corp.dto.ClienteDTO.*;
import com.andrades.corp.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
