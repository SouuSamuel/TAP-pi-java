package br.com.conexaomusas.dto;

import br.com.conexaomusas.entity.StatusItem;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AlterarStatusRequest(
    @NotNull(message = "O novo status é obrigatório")
    StatusItem status,

    @NotNull(message = "Quem está alterando (responsavelId) é obrigatório")
    Long responsavelId,

    @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres")
    String motivo
) {}
