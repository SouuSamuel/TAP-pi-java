package br.com.conexaomusas.mapper;

import org.springframework.stereotype.Component;

import br.com.conexaomusas.dto.UsuarioRequest;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.dto.UsuarioResumo;
import br.com.conexaomusas.entity.Loja;
import br.com.conexaomusas.entity.Usuario;

@Component
public class UsuarioMapper {

    public Usuario toEntity(UsuarioRequest request) {
        Usuario usuario = new Usuario();
        atualizarEntity(usuario, request);
        return usuario;
    }

    public void atualizarEntity(Usuario usuario, UsuarioRequest request) {
        usuario.setNome(request.nome().trim());
        usuario.setEmail(request.email().trim().toLowerCase());
        usuario.setTelefone(request.telefone() == null || request.telefone().isBlank() ? null : request.telefone());
        usuario.setTipo(request.tipo());
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        Loja loja = usuario.getLoja();
        return new UsuarioResponse(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getTelefone(),
            usuario.getTipo(),
            usuario.isAtivo(),
            usuario.getCriadoEm(),
            loja != null ? loja.getId() : null,
            loja != null ? loja.getNome() : null
        );
    }

    public UsuarioResumo toResumo(Usuario usuario) {
        return new UsuarioResumo(usuario.getId(), usuario.getNome());
    }
}
