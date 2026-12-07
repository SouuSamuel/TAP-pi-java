package br.com.conexaomusas.dto;

import java.math.BigDecimal;

import br.com.conexaomusas.entity.StatusItem;

public record ItemPedidoResponse(
    Long id,
    Long pedidoId,
    Long produtoId,
    String nomeProduto,
    Long lojaId,
    BigDecimal precoUnitario,
    Integer quantidade,
    BigDecimal subtotal,
    StatusItem status
) {}
