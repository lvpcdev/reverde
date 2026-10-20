package com.andrades.corp.dto;

import com.andrades.corp.entities.PedidoColeta.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public final class PedidoColetaDTO {

    public record PedidoColetaRequestDTO(
            @NotBlank(message = "O nome do solicitante é obrigatório.")
            String nomeSolicitante,

            String telefone,

            @NotBlank(message = "O endereço é obrigatório.")
            String endereco,

            @NotNull(message = "A data desejada é obrigatória.")
            LocalDate dataDesejada,

            @NotNull(message = "O status do pedido de coleta é obrigatório.")
            Status status,

            @NotEmpty(message = "A lista de itens não pode estar vazia.")
            List<@Valid PedidoColetaItemRequestDTO> itens
    ) {}

    public record PedidoColetaItemRequestDTO(
            @NotNull(message = "O Resíduo é obrigatório.")
            Long residuoId,

            @NotNull(message = "A quantidade é obrigatória.")
            @Positive(message = "A quantidade deve ser positiva.")
            Integer quantidade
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
            Long residuoId,
            Integer quantidade
    ) {}
}
