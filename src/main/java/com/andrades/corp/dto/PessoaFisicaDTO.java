package com.andrades.corp.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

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
}
