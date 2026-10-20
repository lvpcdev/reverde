package com.andrades.corp.dto;



import com.andrades.corp.entities.PedidoVenda.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


public final class PedidoVendaDTO{

        public record PedidoVendaRequestDTO(
                @NotNull
                Long clienteId,

                Status status,

                @NotEmpty
                List<@Valid PedidoVendaItemRequestDTO> itens
        ) {}

        public record PedidoVendaItemRequestDTO(
                @NotNull
                Long produtoId,

                @Positive
                @NotNull
                Integer quantidade,

                @Positive
                @NotNull
                BigDecimal precoUnitario
        ) {}

        public record PedidoVendaResponseDTO(
                Long id,
                Long clienteId,
                LocalDateTime dataCriacao,
                Status status,
                 List<PedidoVendaItemResponseDTO> itens,
                BigDecimal valorTotal
        ) {}

        public record PedidoVendaItemResponseDTO(
                Long id,
                Long produtoId,
                Integer quantidade,
                BigDecimal precoUnitario,
                BigDecimal subtotal
        ) {}
}