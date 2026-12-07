package br.com.conexaomusas.dto;

import java.time.LocalDateTime;

import br.com.conexaomusas.entity.TipoUsuario;

public record UsuarioResponse(
    Long id,
    String nome,
    String email,
    String telefone,
    TipoUsuario tipo,
    boolean ativo,
    LocalDateTime criadoEm,
    Long lojaId,
    String nomeLoja
) {}
