package com.andrades.corp.dto;

import com.andrades.corp.entities.PedidoColeta.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public final class PedidoColetaDTO {

    public record PedidoColetaRequestDTO(
            @NotBlank String nomeSolicitante,
            String telefone,
            @NotBlank String endereco,
            @NotNull LocalDate dataDesejada,
            Status status,
            @NotEmpty List<@Valid PedidoColetaItemRequestDTO> itens
    ) {}

    public record PedidoColetaItemRequestDTO(
            @NotBlank String descricao,
            @NotNull @Min(0) @Max(4) Integer categoriaId,
            @NotNull @Positive Integer quantidade
    ) {}

    public record PedidoColetaResponseDTO(
            Long id,
            String nomeSolicitante,
            String telefone,
            String endereco,
            LocalDate dataDesejada,
            Status status,
            List<PedidoColetaItemResponseDTO> itens
    ) {}

    public record PedidoColetaItemResponseDTO(
            Long id,
            String descricao,
            Integer categoriaId,
            Integer quantidade
    ) {}
}
