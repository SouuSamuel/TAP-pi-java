package br.com.conexaomusas.entity;

/** Status geral do pedido, calculado a partir do status dos itens. */
public enum StatusPedido {
    ABERTO,
    PARCIALMENTE_CANCELADO,
    CONCLUIDO,
    CANCELADO
}
