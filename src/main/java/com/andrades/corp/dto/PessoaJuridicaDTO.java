package com.andrades.corp.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CNPJ;

public final class PessoaJuridicaDTO {
    public record PessoaJuridicaRequestDTO(
            @NotBlank(message = "O nome não pode estar em branco.")
            String nome,

            @NotBlank(message = "O telefone não pode estar em branco.")
            String telefone,

            @NotBlank(message = "O endereço não pode estar em branco.")
            String endereco,

            @CNPJ(format = CNPJ.Format.ALPHANUMERIC, message = "CNPJ deve ser válido.")
            @NotBlank(message = "O CNPJ não pode estar em branco.")
            String cnpj,

            @NotBlank(message = "A razão social não pode estar em branco.")
            String razaoSocial
    ) {
    }

    public record PessoaJuridicaResponseDTO(
            Long id,
            String nome,
            String telefone,
            String endereco,
            String cnpj,
            String razaoSocial
    ) {
    }

    public record PessoaJuridicaCriadaResponseDTO(
            PessoaJuridicaResponseDTO pessoa,
            String senhaProvisoria
    ){}

    public record SenhaProvisoriaResponseDTO(
            String senhaProvisoria
    ) {}
}
