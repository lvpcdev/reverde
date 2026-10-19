package com.andrades.corp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemPedidoVendaDTO(
        UUID id,

        @NotNull(message = "O ID do produto e obrigatorio")
        UUID produtoId,

        @NotNull(message = "A quantidade e obrigatoria")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade,

        @NotNull(message = "O preco unitario e obrigatorio")
        @Positive(message = "O preco unitario deve ser maior que zero")
        BigDecimal precoUnitario,

        BigDecimal subtotal
) {}