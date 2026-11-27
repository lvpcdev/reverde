package com.andrades.corp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.andrades.corp.dto.UsuarioDTO.*;
import org.hibernate.validator.constraints.br.CNPJ;
import com.andrades.corp.dto.ClienteDTO.*;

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

    public record CriarPessoaJuridicaRequestDTO(
            @NotNull(message = "Os dados da pessoa jurídica devem estar preenchidos.")
            @Valid
            PessoaJuridicaRequestDTO pessoa,

            @NotNull(message = "Os dados da autorização devem estar preenchidos.")
            @Valid
            AutorizacaoRequestDTO autorizacao
    ) {}

    public record PessoaJuridicaCriadaResponseDTO(
            PessoaJuridicaResponseDTO pessoa,
            String senhaProvisoria
    ){}

    public record AtualizarPessoaJuridicaRequestDTO(
            @NotNull(message = "Os dados devem estar preenchidos.")
            @Valid
            PessoaJuridicaRequestDTO dados,

            @NotNull(message = "Os dados da autorização devem estar preenchidos.")
            @Valid
            LoginClienteRequestDTO autorizacao
    ){}
}
