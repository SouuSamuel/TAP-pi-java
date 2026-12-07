package br.com.conexaomusas.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Formato único de erro devolvido pela API. */
public record ErroResponse(
    int status,
    String erro,
    String mensagem,
    String caminho,
    LocalDateTime dataHora,
    Map<String, String> campos
) {}
