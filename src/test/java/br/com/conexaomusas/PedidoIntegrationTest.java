package br.com.conexaomusas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.AlterarStatusRequest;
import br.com.conexaomusas.dto.HistoricoStatusResponse;
import br.com.conexaomusas.dto.ItemPedidoRequest;
import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.dto.PedidoRequest;
import br.com.conexaomusas.dto.PedidoResponse;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.entity.StatusItem;
import br.com.conexaomusas.entity.StatusPedido;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.exception.RegraNegocioException;
import br.com.conexaomusas.service.LojaService;
import br.com.conexaomusas.service.NotificacaoService;
import br.com.conexaomusas.service.PedidoService;
import br.com.conexaomusas.service.ProdutoService;
import br.com.conexaomusas.service.UsuarioService;

@SpringBootTest
@Transactional
class PedidoIntegrationTest {

    @Autowired private LojaService lojaService;
    @Autowired private ProdutoService produtoService;
    @Autowired private UsuarioService usuarioService;
    @Autowired private PedidoService pedidoService;
    @Autowired private NotificacaoService notificacaoService;

    @Test
    void pedidoComDuasLojasEDivididoPorLojaEBaixaEstoque() {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaResponse loja1 = TestData.loja(lojaService, usuarioService);
        LojaResponse loja2 = TestData.loja(lojaService, usuarioService);
        ProdutoResponse p1 = TestData.produto(produtoService, loja1.id(), 5);
        ProdutoResponse p2 = TestData.produto(produtoService, loja2.id(), 5);

        PedidoResponse pedido = pedidoService.criar(new PedidoRequest(cliente.id(), List.of(
            new ItemPedidoRequest(p1.id(), 2), new ItemPedidoRequest(p2.id(), 1))));

        assertEquals(2, pedido.lojas().size());
        assertEquals(new BigDecimal("30.00"), pedido.total());
        assertEquals(StatusPedido.ABERTO, pedido.status());
        assertEquals(3, produtoService.buscarPorId(p1.id()).estoque());
        assertEquals(1, notificacaoService.listarPorUsuario(loja1.dona().id()).size());
    }

    @Test
    void naoPermiteEstoqueInsuficiente() {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse p = TestData.produto(produtoService, loja.id(), 1);

        assertThrows(RegraNegocioException.class, () -> pedidoService.criar(
            new PedidoRequest(cliente.id(), List.of(new ItemPedidoRequest(p.id(), 2)))));
    }

    @Test
    void recusaExigeMotivoEDevolveEstoque() {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse p = TestData.produto(produtoService, loja.id(), 4);
        PedidoResponse pedido = pedidoService.criar(
            new PedidoRequest(cliente.id(), List.of(new ItemPedidoRequest(p.id(), 3))));
        Long itemId = pedido.lojas().get(0).itens().get(0).id();
        Long donaId = loja.dona().id();

        RegraNegocioException semMotivo = assertThrows(RegraNegocioException.class, () ->
            pedidoService.alterarStatusItem(itemId, new AlterarStatusRequest(StatusItem.RECUSADO, donaId, " ")));
        assertEquals(HttpStatus.BAD_REQUEST, semMotivo.getStatus());

        PedidoResponse recusado = pedidoService.alterarStatusItem(itemId,
            new AlterarStatusRequest(StatusItem.RECUSADO, donaId, "Sem material"));

        assertEquals(StatusPedido.CANCELADO, recusado.status());
        assertEquals(4, produtoService.buscarPorId(p.id()).estoque());

        List<HistoricoStatusResponse> historico = pedidoService.historicoDoItem(itemId);
        assertEquals(2, historico.size());
        assertNull(historico.get(0).statusAnterior());
        assertEquals("Sem material", historico.get(1).motivo());
    }

    @Test
    void clienteNaoAvancaStatusETransicaoInvalidaEBloqueada() {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse p = TestData.produto(produtoService, loja.id(), 2);
        PedidoResponse pedido = pedidoService.criar(
            new PedidoRequest(cliente.id(), List.of(new ItemPedidoRequest(p.id(), 1))));
        Long itemId = pedido.lojas().get(0).itens().get(0).id();

        RegraNegocioException proibido = assertThrows(RegraNegocioException.class, () ->
            pedidoService.alterarStatusItem(itemId, new AlterarStatusRequest(StatusItem.ACEITO, cliente.id(), null)));
        assertEquals(HttpStatus.FORBIDDEN, proibido.getStatus());

        assertThrows(RegraNegocioException.class, () ->
            pedidoService.alterarStatusItem(itemId,
                new AlterarStatusRequest(StatusItem.CONCLUIDO, loja.dona().id(), null)));
    }

    @Test
    void cancelarPedidoCancelaSoItensAntesDaProducao() {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse p1 = TestData.produto(produtoService, loja.id(), 2);
        ProdutoResponse p2 = TestData.produto(produtoService, loja.id(), 2);
        PedidoResponse pedido = pedidoService.criar(new PedidoRequest(cliente.id(), List.of(
            new ItemPedidoRequest(p1.id(), 1), new ItemPedidoRequest(p2.id(), 1))));
        Long item1 = pedido.lojas().get(0).itens().get(0).id();
        Long donaId = loja.dona().id();

        pedidoService.alterarStatusItem(item1, new AlterarStatusRequest(StatusItem.ACEITO, donaId, null));
        pedidoService.alterarStatusItem(item1, new AlterarStatusRequest(StatusItem.EM_PRODUCAO, donaId, null));

        PedidoResponse cancelado = pedidoService.cancelarPedido(pedido.id(), "Desisti da compra");

        assertEquals(StatusPedido.PARCIALMENTE_CANCELADO, cancelado.status());
        assertEquals(StatusItem.EM_PRODUCAO, cancelado.lojas().get(0).itens().get(0).status());
        assertEquals(StatusItem.CANCELADO, cancelado.lojas().get(0).itens().get(1).status());
    }

    @Test
    void naoExcluiProdutoQueJaFoiVendido() {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse p = TestData.produto(produtoService, loja.id(), 2);
        pedidoService.criar(new PedidoRequest(cliente.id(), List.of(new ItemPedidoRequest(p.id(), 1))));

        assertThrows(RegraNegocioException.class, () -> produtoService.excluir(p.id()));
    }
}
