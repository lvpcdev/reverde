package com.andrades.corp.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

public final class UsuarioDTO {
    public record UsuarioRequestDTO
            (
            @CPF(message = "O CPF deve ser válido.")
            @NotBlank(message = "O CPF não pode estar em branco.")
            String cpf,

            @NotBlank(message = "O nome não pode estar em branco.")
            String nome,

            String telefone,

            @NotBlank(message = "A senha não pode estar em branco.")
            String senha
    ){}
    public record UsuarioResponseDTO(
            Long id,
            String cpf,
            String nome,
            String telefone,
            String senha
    ){}
}
