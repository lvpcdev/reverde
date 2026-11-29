package com.andrades.corp.dto;

import com.andrades.corp.entities.PedidoColeta.Status;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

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
            @NotBlank(message = "A descrição do item é obrigatória.")
            @Size(max = 120)
            String descricao,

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
            String descricao,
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

    public record PedidoColetaAtualizacaoRequestDTO(
            Long usuarioId,

            @NotNull(message = "A data é obrigatória.")
            LocalDate dataDesejada,

            @NotNull(message = "O status é obrigatório.")
            Status status,

            @NotNull(message = "O ponto de coleta é obrigatório.")
            Long pontoColetaId
    ) {}

    public record VinculoItemRequestDTO(
            @NotNull(message = "O item é obrigatório.")
            Long itemId,

            @NotNull(message = "O resíduo é obrigatório.")
            Long residuoId
    ) {}

    public record ConcluirPedidoColetaRequestDTO(
            @NotNull(message = "O usuário é obrigatório.")
            Long usuarioId,

            @NotEmpty(message = "Os vínculos dos itens são obrigatórios.")
            List<@Valid VinculoItemRequestDTO> vinculos
    ) {}
}
