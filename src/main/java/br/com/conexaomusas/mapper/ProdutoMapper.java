package br.com.conexaomusas.mapper;

import org.springframework.stereotype.Component;

import br.com.conexaomusas.dto.ProdutoRequest;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.entity.Loja;
import br.com.conexaomusas.entity.Produto;

@Component
public class ProdutoMapper {

    public Produto toEntity(ProdutoRequest request, Loja loja) {
        Produto produto = new Produto();
        atualizarEntity(produto, request, loja);
        return produto;
    }

    public void atualizarEntity(Produto produto, ProdutoRequest request, Loja loja) {
        produto.setNome(request.nome().trim());
        produto.setDescricao(request.descricao());
        produto.setCategoria(request.categoria());
        produto.setPreco(request.preco());
        produto.setEstoque(request.estoque());
        produto.setLoja(loja);
    }

    public ProdutoResponse toResponse(Produto produto) {
        return new ProdutoResponse(
            produto.getId(),
            produto.getNome(),
            produto.getDescricao(),
            produto.getCategoria(),
            produto.getPreco(),
            produto.getEstoque(),
            produto.isAtivo(),
            produto.getLoja().getId(),
            produto.getLoja().getNome()
        );
    }
}
