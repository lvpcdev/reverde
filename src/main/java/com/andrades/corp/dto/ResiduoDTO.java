package com.andrades.corp.dto;


import jakarta.validation.constraints.NotBlank;

public final class ResiduoDTO {
    public record ResiduoRequestDTO(
            @NotBlank(message = "O nome do resíduo não pode estar em branco.")
            String nome,
            Integer quantidade
    ) {}
    public record ResiduoResponseDTO(
            Long codigo,
            String nome,
            Integer quantidade
    ) {}
}
