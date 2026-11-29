package com.andrades.corp.dto;

import com.andrades.corp.enums.Perfil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
            @Size(max = 50, min = 6, message = "A senha deve ter entre 6 e 50 caracteres.")
            String senha
    ){}
    public record UsuarioResponseDTO(
            Long id,
            String cpf,
            String nome,
            String telefone,
            Perfil perfil
    ){}
    public record LoginRequestDTO(
            @NotBlank(message = "O CPF é obrigatório.")
            String cpf,

            @NotBlank(message = "A senha é obrigatória.")
            String senha
    ){}
    public record AnonimizarRequestDTO(
            @NotBlank(message = "O CPF é obrigatório.")
            String cpf,

            @NotBlank(message = "A senha é obrigatória.")
            String senha,

            @NotNull(message = "O solicitante é obrigatório.")
            Long solicitanteId
    ){}

    public record AutorizacaoRequestDTO(
            @NotBlank(message = "O CPF é obrigatório.")
            String cpf,

            @NotBlank(message = "A senha é obrigatória.")
            String senha
    ){}

    public record AlterarPerfilRequestDTO(
            @NotBlank(message = "O CPF é obrigatório.")
            String cpf,

            @NotBlank(message = "A senha é obrigatória.")
            String senha,

            @NotNull(message = "O perfil é obrigatório.")
            Perfil perfil

    ){}

    public record CriarUsuarioRequestDTO(
            @NotNull(message = "Os dados do usuário devem estar preenchidos.")
            @Valid
            UsuarioRequestDTO usuario,

            @NotNull(message = "Os dados da autorização devem estar preenchidos.")
            @Valid
            AutorizacaoRequestDTO autorizacao
    ){}

    public record LoginUsuarioResponseDTO(
            Long id,
            String cpf,
            String nome,
            String telefone,
            Perfil perfil,
            String token
    ) {}
}
