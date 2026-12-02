package com.andrades.corp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class BaixaEstoqueDTO {
    public record BaixaEstoqueRequestDTO(
            @NotNull(message = "A quantidade é obrigatória.")
            @Positive(message = "A quantidade deve ser maior que zero.")
            Integer quantidade,

            @NotBlank(message = "A observação é obrigatória.")
            @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres.")
            String observacao
    ) {}

    public record BaixaEstoqueResponseDTO(
            Long id,
            Long residuoId,
            String residuoNome,
            Integer quantidade,
            String observacao,
            Long usuarioId,
            String usuarioNome,
            LocalDateTime dataHora,
            Integer saldoAnterior,
            Integer saldoPosterior
    ) {}
}
