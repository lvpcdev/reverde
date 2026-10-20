package com.andrades.corp.dto;

import com.andrades.corp.entities.StatusPedido;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PedidoVendaDTO(
        UUID id,

        @NotNull(message = "O ID do cliente e obrigatorio")
        UUID clienteId,

        LocalDateTime dataCriacao,

        StatusPedido status,

        @NotEmpty(message = "O pedido deve ter pelo menos um item")
        List<ItemPedidoVendaDTO> itens,

        @NotNull(message = "O valor total e obrigatorio")
        @Positive(message = "O valor total deve ser maior que zero")
        BigDecimal valorTotal
) {}