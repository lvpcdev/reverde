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

            @NotBlank(message = "O CNPJ não pode estar em branco.")
            @CNPJ(message = "CNPJ inválido.")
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
}
