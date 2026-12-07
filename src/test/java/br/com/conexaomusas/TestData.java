package br.com.conexaomusas;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import br.com.conexaomusas.dto.LojaRequest;
import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.dto.ProdutoRequest;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.dto.UsuarioRequest;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.service.LojaService;
import br.com.conexaomusas.service.ProdutoService;
import br.com.conexaomusas.service.UsuarioService;

/** Atalhos para criar dados nos testes (e-mails únicos). */
class TestData {

    private static final AtomicInteger SEQ = new AtomicInteger();

    static UsuarioResponse usuario(UsuarioService service, TipoUsuario tipo) {
        int n = SEQ.incrementAndGet();
        return service.cadastrar(new UsuarioRequest(
            "Teste " + n, "teste" + n + "@teste.com", null, tipo));
    }

    static LojaResponse loja(LojaService lojaService, UsuarioService usuarioService) {
        UsuarioResponse dona = usuario(usuarioService, TipoUsuario.ARTESA);
        return lojaService.cadastrar(new LojaRequest("Loja de " + dona.nome(), "Teste", dona.id()));
    }

    static ProdutoResponse produto(ProdutoService service, Long lojaId, int estoque) {
        return service.cadastrar(new ProdutoRequest(
            "Produto " + SEQ.incrementAndGet(), null, "Teste",
            new BigDecimal("10.00"), estoque, lojaId));
    }
}
