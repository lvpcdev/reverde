package com.andrades.corp.dto;

import com.andrades.corp.enums.Situacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public final class PontoColetaDTO {
    public record PontoColetaRequestDTO(
            @NotBlank(message = "O nome é obrigatório")
            String nome,

            @NotEmpty(message = "O ponto deve ter endereço")
            String endereco
    ){}

    public record PontoColetaResponseDTO(
            Long id,
            String nome,
            String endereco,
            Situacao situacao
    ){}
}
