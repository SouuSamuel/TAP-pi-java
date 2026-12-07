package br.com.conexaomusas.dto;

import java.time.LocalDateTime;

import br.com.conexaomusas.entity.StatusItem;

public record HistoricoStatusResponse(
    Long id,
    StatusItem statusAnterior,
    StatusItem statusNovo,
    String motivo,
    UsuarioResumo responsavel,
    LocalDateTime dataHora
) {}
