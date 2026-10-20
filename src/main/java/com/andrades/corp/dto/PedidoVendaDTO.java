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
                Long residuoId,

                @Positive(message = "A quantidade deve ser positiva.")
                @NotNull(message = "A quantidade é obrigatória.")
                Integer quantidade,

                @Positive(message = "O preço deve ser positivo.")
                @NotNull(message = "O preço é obrigatório.")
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
                Long residuoId,
                Integer quantidade,
                BigDecimal precoUnitario,
                BigDecimal subtotal
        ) {}
}