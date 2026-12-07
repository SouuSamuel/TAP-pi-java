package br.com.conexaomusas.dto;

import java.util.List;

public record LojaResponse(
    Long id,
    String nome,
    String descricao,
    boolean ativa,
    UsuarioResumo dona,
    List<UsuarioResumo> ajudantes,
    int quantidadeProdutos
) {}
