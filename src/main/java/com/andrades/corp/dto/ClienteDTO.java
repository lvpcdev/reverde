package com.andrades.corp.dto;

import com.andrades.corp.enums.TipoPessoa;
import jakarta.validation.constraints.NotBlank;

public final class ClienteDTO {
    public record LoginClienteRequestDTO(
            @NotBlank(message = "O documento não pode estar em branco.")
            String documento,

            @NotBlank(message = "A senha não pode estar em branco.")
            String senha
    ){}

    public record ClienteResponseDTO(
            Long id,
            String nome,
            String documento,
            TipoPessoa tipo
    ){}

}
