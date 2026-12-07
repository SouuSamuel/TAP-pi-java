package br.com.conexaomusas.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** Carrinho finalizado: uma cliente e itens de uma ou várias lojas. */
public record PedidoRequest(
    @NotNull(message = "A cliente (clienteId) é obrigatória")
    Long clienteId,

    @NotEmpty(message = "O pedido precisa de pelo menos um item")
    List<@Valid ItemPedidoRequest> itens
) {}
