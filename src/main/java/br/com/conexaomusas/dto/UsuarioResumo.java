package br.com.conexaomusas.dto;

/** Versão curta do usuário, usada dentro de outros JSONs (evita ciclos). */
public record UsuarioResumo(Long id, String nome) {}
