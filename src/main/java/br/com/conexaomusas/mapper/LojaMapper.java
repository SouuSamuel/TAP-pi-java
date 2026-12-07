package br.com.conexaomusas.mapper;

import org.springframework.stereotype.Component;

import br.com.conexaomusas.dto.LojaRequest;
import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.entity.Loja;
import br.com.conexaomusas.entity.Usuario;

@Component
public class LojaMapper {

    private final UsuarioMapper usuarioMapper;

    public LojaMapper(UsuarioMapper usuarioMapper) {
        this.usuarioMapper = usuarioMapper;
    }

    public Loja toEntity(LojaRequest request, Usuario dona) {
        Loja loja = new Loja();
        atualizarEntity(loja, request, dona);
        return loja;
    }

    public void atualizarEntity(Loja loja, LojaRequest request, Usuario dona) {
        loja.setNome(request.nome().trim());
        loja.setDescricao(request.descricao());
        loja.setDona(dona);
    }

    /** Devolve só resumos da dona e das ajudantes: sem ciclo Loja -> Usuario -> Loja. */
    public LojaResponse toResponse(Loja loja) {
        return new LojaResponse(
            loja.getId(),
            loja.getNome(),
            loja.getDescricao(),
            loja.isAtiva(),
            usuarioMapper.toResumo(loja.getDona()),
            loja.getAjudantes().stream().map(usuarioMapper::toResumo).toList(),
            loja.getProdutos().size()
        );
    }
}
