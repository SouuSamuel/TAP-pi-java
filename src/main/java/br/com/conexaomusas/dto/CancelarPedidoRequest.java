package br.com.conexaomusas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelarPedidoRequest(
    @NotBlank(message = "O motivo do cancelamento é obrigatório")
    @Size(min = 5, max = 255, message = "O motivo deve ter entre 5 e 255 caracteres")
    String motivo
) {}
