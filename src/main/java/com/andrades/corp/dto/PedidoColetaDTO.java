package com.andrades.corp.dto;

import com.andrades.corp.entities.PedidoColeta.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public final class PedidoColetaDTO {

    public record PedidoColetaRequestDTO(
            @NotNull(message = "A pessoa é obrigatória.")
            Long pessoaId,

            Long usuarioId,

            @NotNull(message = "A data desejada é obrigatória.")
            LocalDate dataDesejada,

            @NotNull(message = "O status do pedido de coleta é obrigatório.")
            Status status,

            @NotEmpty(message = "A lista de itens não pode estar vazia.")
            List<@Valid PedidoColetaItemRequestDTO> itens,

            @NotNull(message = "O ponto de coleta é obrigatório.")
            Long pontoColetaId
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
            Long pessoaId,
            Long usuarioId,
            LocalDate dataDesejada,
            Status status,
            List<PedidoColetaItemResponseDTO> itens,
            Long pontoColetaId
    ) {}

    public record PedidoColetaItemResponseDTO(
            Long id,
            Long residuoId,
            Integer quantidade
    ) {}

    public record PedidoColetaClienteRequestDTO(
            @NotNull(message = "As credenciais do cliente são obrigatórias.")
            @Valid
            ClienteDTO.LoginClienteRequestDTO autorizacao,

            @NotNull(message = "A data desejada é obrigatória.")
            LocalDate dataDesejada,

            @NotEmpty(message = "A lista de itens não pode estar vazia.")
            List<@Valid PedidoColetaItemRequestDTO> itens,

            @NotNull(message = "O ponto de coleta é obrigatório.")
            Long pontoColetaId
    ) {}
}
