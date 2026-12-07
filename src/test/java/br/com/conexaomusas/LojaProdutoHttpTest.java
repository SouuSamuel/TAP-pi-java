package br.com.conexaomusas;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.service.LojaService;
import br.com.conexaomusas.service.ProdutoService;
import br.com.conexaomusas.service.UsuarioService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LojaProdutoHttpTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private LojaService lojaService;
    @Autowired private ProdutoService produtoService;
    @Autowired private UsuarioService usuarioService;

    @Test
    void deveRetornar400ComMensagensDosCampos() throws Exception {
        mockMvc.perform(post("/api/lojas")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"\",\"descricao\":\"Teste\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.campos.nome").value("O nome da loja é obrigatório"))
            .andExpect(jsonPath("$.campos.donaId").exists());
    }

    @Test
    void deveRetornar400ParaTipoDeUsuarioInvalido() throws Exception {
        mockMvc.perform(post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Ana\",\"email\":\"ana@x.com\",\"tipo\":\"VENDEDORA\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404ParaLojaInexistente() throws Exception {
        mockMvc.perform(get("/api/lojas/{id}", 99999))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensagem").value("Loja não encontrada"));
    }

    @Test
    void deveRetornar409AoExcluirLojaComProdutos() throws Exception {
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        TestData.produto(produtoService, loja.id(), 1);

        mockMvc.perform(delete("/api/lojas/{id}", loja.id()))
            .andExpect(status().isConflict());
    }

    @Test
    void deveListarProdutosDaLojaPelaApi() throws Exception {
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse produto = TestData.produto(produtoService, loja.id(), 1);

        mockMvc.perform(get("/api/lojas/{id}/produtos", loja.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].nome").value(produto.nome()))
            .andExpect(jsonPath("$[0].lojaId").value(loja.id()));
    }

    @Test
    void deveCriarPedidoPelaApi() throws Exception {
        UsuarioResponse cliente = TestData.usuario(usuarioService, TipoUsuario.CLIENTE);
        LojaResponse loja = TestData.loja(lojaService, usuarioService);
        ProdutoResponse produto = TestData.produto(produtoService, loja.id(), 3);

        String json = "{\"clienteId\":" + cliente.id()
            + ",\"itens\":[{\"produtoId\":" + produto.id() + ",\"quantidade\":2}]}";

        mockMvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ABERTO"))
            .andExpect(jsonPath("$.localRetirada").value("Shopping Cianê - Sorocaba/SP"))
            .andExpect(jsonPath("$.lojas[0].lojaId").value(loja.id()))
            .andExpect(jsonPath("$.lojas[0].itens[0].status").value("PENDENTE"));
    }
}
