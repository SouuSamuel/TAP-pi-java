package br.com.conexaomusas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.conexaomusas.dto.ItemPedidoResponse;
import br.com.conexaomusas.dto.LojaRequest;
import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.dto.UsuarioResumo;
import br.com.conexaomusas.service.LojaService;
import br.com.conexaomusas.service.PedidoService;
import br.com.conexaomusas.service.ProdutoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lojas")
public class LojaController {

    private final LojaService lojaService;
    private final ProdutoService produtoService;
    private final PedidoService pedidoService;

    public LojaController(LojaService lojaService, ProdutoService produtoService, PedidoService pedidoService) {
        this.lojaService = lojaService;
        this.produtoService = produtoService;
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LojaResponse cadastrar(@Valid @RequestBody LojaRequest request) {
        return lojaService.cadastrar(request);
    }

    @GetMapping
    public List<LojaResponse> listar() {
        return lojaService.listar();
    }

    @GetMapping("/{id}")
    public LojaResponse buscar(@PathVariable Long id) {
        return lojaService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public LojaResponse atualizar(@PathVariable Long id, @Valid @RequestBody LojaRequest request) {
        return lojaService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        lojaService.excluir(id);
    }

    /** Navegação 1:N Loja -> Produtos. */
    @GetMapping("/{id}/produtos")
    public List<ProdutoResponse> produtos(@PathVariable Long id) {
        return produtoService.listarPorLoja(id);
    }

    /** Itens de pedidos que esta loja precisa atender. */
    @GetMapping("/{id}/itens-pedido")
    public List<ItemPedidoResponse> itensPedido(@PathVariable Long id) {
        return pedidoService.listarItensDaLoja(id);
    }

    // ----- N:N Loja <-> Usuario (ajudantes) -----

    @GetMapping("/{id}/ajudantes")
    public List<UsuarioResumo> ajudantes(@PathVariable Long id) {
        return lojaService.listarAjudantes(id);
    }

    @PostMapping("/{id}/ajudantes/{usuarioId}")
    public LojaResponse adicionarAjudante(@PathVariable Long id, @PathVariable Long usuarioId) {
        return lojaService.adicionarAjudante(id, usuarioId);
    }

    @DeleteMapping("/{id}/ajudantes/{usuarioId}")
    public LojaResponse removerAjudante(@PathVariable Long id, @PathVariable Long usuarioId) {
        return lojaService.removerAjudante(id, usuarioId);
    }
}
