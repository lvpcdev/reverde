package com.andrades.corp.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CNPJ;

public final class PessoaJuridicaDTO {
    public record PessoaJuridicaRequestDTO(
            @NotBlank(message = "O nome não pode estar em branco.")
            String nome,

            String telefone,

            String endereco,

            @NotBlank(message = "O CNPJ não pode estar vazio.")
            @CNPJ(message = "O CNPJ deve ser válido.")
            String cnpj,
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
