package com.andrades.corp.dto;

import com.andrades.corp.enums.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class ResiduoDTO {
    public record ResiduoRequestDTO(
            @NotBlank(message = "O nome do resíduo não pode estar em branco.")
            String nome,

            @NotNull(message = "A categoria é obrigatória.")
            Categoria categoria
    ) {}
    public record ResiduoResponseDTO(
            Long id,
            String nome,
            Integer quantidade,
            Categoria categoria
    ) {}
}
