package com.andrades.corp.dto;

import com.andrades.corp.enums.TipoPessoa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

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
            TipoPessoa tipo,
            String token
    ){}

    public record TrocarSenhaRequestDTO(
            @NotBlank(message = "A senha atual não pode estar em branco.")
            String senhaAtual,

            @NotBlank(message = "A nova senha não pode estar em branco.")
            @Size(min = 6, max = 50, message = "A nova senha deve ter entre 6 e 50 caracteres.")
            String novaSenha
    ) {}

}
