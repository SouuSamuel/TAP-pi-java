package br.com.conexaomusas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoRequest(
    @NotNull(message = "O produto (produtoId) é obrigatório")
    Long produtoId,

    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 1, message = "A quantidade mínima é 1")
    @Max(value = 99, message = "A quantidade máxima é 99")
    Integer quantidade
) {}
