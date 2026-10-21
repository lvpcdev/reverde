package com.andrades.corp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;

public final class UsuarioDTO {
    public record UsuarioRequestDTO(
            @CPF(message = "O CPF deve ser válido.")
            @NotBlank(message = "O CPF não pode estar em branco.")
            String cpf,

            @NotBlank(message = "O nome não pode estar em branco.")
            String nome,

            String telefone,

            @NotBlank(message = "A senha não pode estar em branco.")
            @Pattern(regexp = "[\\x20-\\x7E]+", message = "A senha só pode ter caracteres sem acento.")
            @Size(max = 50, min = 6, message = "A senha deve ter entre 6 e 50 caracteres.")
            String senha
    ){}
    public record UsuarioResponseDTO(
            Long id,
            String cpf,
            String nome,
            String telefone
    ){}
    public record LoginRequestDTO(
            @NotBlank(message = "O CPF é obrigatório.")
            String cpf,

            @NotBlank(message = "A senha é obrigatória.")
            @Pattern(regexp = "[\\x20-\\x7E]+", message = "A senha só pode ter caracteres sem acento.")
            String senha
    ){}
}
