package br.com.conexaomusas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.LojaRequest;
import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.dto.ProdutoRequest;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.exception.RecursoNaoEncontradoException;
import br.com.conexaomusas.exception.RegraNegocioException;
import br.com.conexaomusas.service.LojaService;
import br.com.conexaomusas.service.ProdutoService;
import br.com.conexaomusas.service.UsuarioService;

@SpringBootTest
@Transactional
class LojaProdutoIntegrationTest {

    @Autowired private LojaService lojaService;
    @Autowired private ProdutoService produtoService;
    @Autowired private UsuarioService usuarioService;

    @Test
    void deveCadastrarLojaComDona() {
        UsuarioResponse dona = TestData.usuario(usuarioService, TipoUsuario.ARTESA);
        LojaResponse loja = lojaService.cadastrar(new LojaRequest("Loja Teste", "Descrição", dona.id()));

        assertNotNull(loja.id());
        assertEquals(dona.id(), loja.dona().id());
        assertEquals(loja.id(), usuarioService.buscarPorId(dona.id()).lojaId());
    }

    @Test
    void artesaNaoPodeTerDuasLojas() {
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        LojaRequest outra = new LojaRequest("Segunda loja", null, loja.dona().id());

        assertThrows(RegraNegocioException.class, () -> lojaService.cadastrar(outra));
    }

    @Test
    void clienteNaoPodeSerDonaDeLoja() {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaRequest request = new LojaRequest("Loja", null, cliente.id());

        assertThrows(RegraNegocioException.class, () -> lojaService.cadastrar(request));
    }

    @Test
    void deveAdicionarERemoverAjudante() {
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        UsuarioResponse ajudante = TestData.usuario(usuarioService, TipoUsuario.ARTESA);

        LojaResponse comAjudante = lojaService.adicionarAjudante(loja.id(), ajudante.id());
        assertEquals(1, comAjudante.ajudantes().size());

        assertThrows(RegraNegocioException.class,
            () -> lojaService.adicionarAjudante(loja.id(), ajudante.id()));
        assertThrows(RegraNegocioException.class,
            () -> lojaService.adicionarAjudante(loja.id(), loja.dona().id()));

        assertEquals(0, lojaService.removerAjudante(loja.id(), ajudante.id()).ajudantes().size());
    }

    @Test
    void deveCadastrarProdutoComLoja() {
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse produto = produtoService.cadastrar(new ProdutoRequest(
            "Bolsa de teste", null, "Bolsas", new BigDecimal("49.90"), 3, loja.id()));

        assertNotNull(produto.id());
        assertEquals(loja.id(), produto.lojaId());
        assertEquals(loja.nome(), produto.nomeLoja());
    }

    @Test
    void deveRejeitarProdutoSemLojaExistente() {
        ProdutoRequest request = new ProdutoRequest(
            "Produto inválido", null, null, new BigDecimal("25.00"), 1, -999L);

        assertThrows(RecursoNaoEncontradoException.class, () -> produtoService.cadastrar(request));
    }

    @Test
    void naoExcluiLojaComProdutos() {
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        TestData.produto(produtoService, loja.id(), 1);

        assertThrows(RegraNegocioException.class, () -> lojaService.excluir(loja.id()));
    }
}
