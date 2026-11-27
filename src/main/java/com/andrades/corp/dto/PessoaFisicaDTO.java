package com.andrades.corp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;
import com.andrades.corp.dto.ClienteDTO.*;

import java.time.LocalDate;

public final class PessoaFisicaDTO {
    public record PessoaFisicaRequestDTO(
            @NotBlank(message = "O nome não pode estar em branco.")
            String nome,

            @NotBlank(message = "O telefone não pode estar em branco.")
            String telefone,

            @NotBlank(message = "O endereço não pode estar em branco.")
            String endereco,

            @CPF(message = "O CPF deve ser válido.")
            @NotBlank(message = "O CPF não pode estar em branco.")
            String cpf,

            LocalDate dataNascimento
    ) {
    }

    public record PessoaFisicaResponseDTO(
            Long id,
            String nome,
            String telefone,
            String endereco,
            String cpf,
            LocalDate dataNascimento
    ) {
    }

    public record PessoaFisicaCadastroRequestDTO(
            @NotBlank(message = "O nome não pode estar em branco.")
            String nome,

            @NotBlank(message = "O telefone não pode estar em branco.")
            String telefone,

            @NotBlank(message = "O endereço não pode estar em branco.")
            String endereco,

            @CPF(message = "O CPF deve ser válido.")
            @NotBlank(message = "O CPF não pode estar em branco.")
            String cpf,

            LocalDate dataNascimento,

            @NotBlank(message = "A senha não pode estar em branco.")
            @Size(max = 50, min = 6, message = "A senha deve ter entre 6 e 50 caracteres.")
            String senha
    ) {}

    public record AtualizarPessoaFisicaRequestDTO(
            @NotNull(message = "Os dados devem estar preenchidos.")
            @Valid
            PessoaFisicaRequestDTO dados,

            @NotNull(message = "Os dados da autorização devem estar preenchidos.")
            @Valid
            LoginClienteRequestDTO autorizacao
    ){}
}
