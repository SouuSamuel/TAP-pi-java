package br.com.conexaomusas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LojaRequest(
    @NotBlank(message = "O nome da loja é obrigatório")
    @Size(max = 120, message = "Máximo de 120 caracteres")
    String nome,

    @Size(max = 255, message = "Máximo de 255 caracteres")
    String descricao,

    @NotNull(message = "A dona da loja (donaId) é obrigatória")
    Long donaId
) {}
