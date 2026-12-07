package br.com.conexaomusas.dto;

import java.math.BigDecimal;
import java.util.List;

public record PedidoLojaResponse(
    Long lojaId,
    String nomeLoja,
    BigDecimal subtotal,
    List<ItemPedidoResponse> itens
) {}
