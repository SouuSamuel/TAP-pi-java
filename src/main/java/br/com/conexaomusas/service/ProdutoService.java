package br.com.conexaomusas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.ProdutoRequest;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.entity.Loja;
import br.com.conexaomusas.entity.Produto;
import br.com.conexaomusas.exception.RecursoNaoEncontradoException;
import br.com.conexaomusas.exception.RegraNegocioException;
import br.com.conexaomusas.mapper.ProdutoMapper;
import br.com.conexaomusas.repository.ItemPedidoRepository;
import br.com.conexaomusas.repository.LojaRepository;
import br.com.conexaomusas.repository.ProdutoRepository;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final LojaRepository lojaRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ProdutoMapper produtoMapper;

    public ProdutoService(
        ProdutoRepository produtoRepository,
        LojaRepository lojaRepository,
        ItemPedidoRepository itemPedidoRepository,
        ProdutoMapper produtoMapper
    ) {
        this.produtoRepository = produtoRepository;
        this.lojaRepository = lojaRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.produtoMapper = produtoMapper;
    }

    @Transactional
    public ProdutoResponse cadastrar(ProdutoRequest request) {
        Loja loja = encontrarLojaAtiva(request.lojaId());
        Produto produto = produtoMapper.toEntity(request, loja);
        return produtoMapper.toResponse(produtoRepository.save(produto));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listar() {
        return produtoRepository.findAll().stream().map(produtoMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Long id) {
        return produtoMapper.toResponse(encontrarProduto(id));
    }

    @Transactional(readOnly = true)
    public List<ProdutoResponse> listarPorLoja(Long lojaId) {
        if (!lojaRepository.existsById(lojaId)) {
            throw new RecursoNaoEncontradoException("Loja não encontrada");
        }
        return produtoRepository.findByLojaId(lojaId).stream().map(produtoMapper::toResponse).toList();
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = encontrarProduto(id);
        Loja loja = encontrarLojaAtiva(request.lojaId());
        produtoMapper.atualizarEntity(produto, request, loja);
        return produtoMapper.toResponse(produto);
    }

    @Transactional
    public ProdutoResponse alterarAtivo(Long id, boolean ativo) {
        Produto produto = encontrarProduto(id);
        produto.setAtivo(ativo);
        return produtoMapper.toResponse(produto);
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = encontrarProduto(id);
        // Itens de pedido guardam a FK produto_id: produto vendido não pode sumir
        if (itemPedidoRepository.existsByProdutoId(id)) {
            throw new RegraNegocioException(
                "Produto já aparece em pedidos; desative-o em vez de excluir");
        }
        produtoRepository.delete(produto);
    }

    private Produto encontrarProduto(Long id) {
        return produtoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado"));
    }

    private Loja encontrarLojaAtiva(Long id) {
        Loja loja = lojaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Loja não encontrada"));
        if (!loja.isAtiva()) {
            throw new RegraNegocioException("A loja está inativa");
        }
        return loja;
    }
}
