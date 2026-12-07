package br.com.conexaomusas.dto;

import java.math.BigDecimal;

public record ProdutoResponse(
    Long id,
    String nome,
    String descricao,
    String categoria,
    BigDecimal preco,
    Integer estoque,
    boolean ativo,
    Long lojaId,
    String nomeLoja
) {}
