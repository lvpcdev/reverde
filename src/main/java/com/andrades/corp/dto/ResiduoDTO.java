package com.andrades.corp.dto;


public final class ResiduoDTO {
    public record ResiduoRequestDTO(
            String nome,
            Integer quantidade
    ) {}
    public record ResiduoResponseDTO(
            Long codigo,
            String nome,
            Integer quantidade
    ) {}
}
