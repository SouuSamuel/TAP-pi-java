package br.com.conexaomusas.config;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.conexaomusas.dto.AlterarStatusRequest;
import br.com.conexaomusas.dto.ItemPedidoRequest;
import br.com.conexaomusas.dto.LojaRequest;
import br.com.conexaomusas.dto.LojaResponse;
import br.com.conexaomusas.dto.PedidoRequest;
import br.com.conexaomusas.dto.PedidoResponse;
import br.com.conexaomusas.dto.ProdutoRequest;
import br.com.conexaomusas.dto.ProdutoResponse;
import br.com.conexaomusas.dto.UsuarioRequest;
import br.com.conexaomusas.dto.UsuarioResponse;
import br.com.conexaomusas.entity.StatusItem;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.repository.UsuarioRepository;
import br.com.conexaomusas.service.LojaService;
import br.com.conexaomusas.service.PedidoService;
import br.com.conexaomusas.service.ProdutoService;
import br.com.conexaomusas.service.UsuarioService;

/**
 * Dados de demonstração. Passa pelos Services (e não direto pelos Repositories)
 * para que as mesmas regras de negócio da API sejam aplicadas ao seed.
 */
@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    CommandLineRunner carregarDados(
        UsuarioRepository usuarioRepository,
        UsuarioService usuarioService,
        LojaService lojaService,
        ProdutoService produtoService,
        PedidoService pedidoService
    ) {
        return args -> {
            if (usuarioRepository.count() > 0) {
                return;
            }

            // Usuários
            UsuarioResponse admin = usuarioService.cadastrar(new UsuarioRequest(
                "Admin Instituto Empodera", "admin@conexaomusas.com", "15999990000", TipoUsuario.ADMIN));
            UsuarioResponse maria = usuarioService.cadastrar(new UsuarioRequest(
                "Maria Aparecida", "maria@conexaomusas.com", "15999990001", TipoUsuario.ARTESA));
            UsuarioResponse joana = usuarioService.cadastrar(new UsuarioRequest(
                "Joana Silva", "joana@conexaomusas.com", "15999990002", TipoUsuario.ARTESA));
            UsuarioResponse rosa = usuarioService.cadastrar(new UsuarioRequest(
                "Rosa Lima", "rosa@conexaomusas.com", "15999990003", TipoUsuario.ARTESA));
            UsuarioResponse carla = usuarioService.cadastrar(new UsuarioRequest(
                "Carla Souza", "carla@email.com", "15988880001", TipoUsuario.CLIENTE));
            UsuarioResponse beatriz = usuarioService.cadastrar(new UsuarioRequest(
                "Beatriz Santos", "beatriz@email.com", "15988880002", TipoUsuario.CLIENTE));

            // Lojas (1:1 com a dona) e ajudante (N:N)
            LojaResponse atelie = lojaService.cadastrar(new LojaRequest(
                "Ateliê Musas Sorocaba", "Bolsas e acessórios em crochê", maria.id()));
            LojaResponse encantos = lojaService.cadastrar(new LojaRequest(
                "Encantos Artesanais", "Decoração e peças em macramê", joana.id()));
            lojaService.adicionarAjudante(atelie.id(), rosa.id());

            // Produtos (N:1 com a loja)
            ProdutoResponse bolsa = produtoService.cadastrar(new ProdutoRequest(
                "Bolsa de crochê", "Bolsa média feita à mão, alça de madeira", "Bolsas",
                new BigDecimal("89.90"), 5, atelie.id()));
            ProdutoResponse colar = produtoService.cadastrar(new ProdutoRequest(
                "Colar de miçangas", "Colar colorido com fecho de aço", "Acessórios",
                new BigDecimal("39.90"), 10, atelie.id()));
            produtoService.cadastrar(new ProdutoRequest(
                "Tiara bordada", "Tiara com bordado floral", "Acessórios",
                new BigDecimal("24.90"), 8, atelie.id()));
            ProdutoResponse painel = produtoService.cadastrar(new ProdutoRequest(
                "Painel de macramê", "Painel de parede 60 cm", "Decoração",
                new BigDecimal("129.00"), 3, encantos.id()));
            produtoService.cadastrar(new ProdutoRequest(
                "Porta-vaso de macramê", "Suporte para vaso de até 20 cm", "Decoração",
                new BigDecimal("49.50"), 6, encantos.id()));

            // Pedido 1: Carla compra de duas lojas -> pedido dividido por loja
            PedidoResponse pedido1 = pedidoService.criar(new PedidoRequest(carla.id(), List.of(
                new ItemPedidoRequest(bolsa.id(), 1),
                new ItemPedidoRequest(colar.id(), 2),
                new ItemPedidoRequest(painel.id(), 1))));

            // A loja da Maria aceita a bolsa e a ajudante Rosa coloca em produção
            Long itemBolsa = pedido1.lojas().get(0).itens().get(0).id();
            pedidoService.alterarStatusItem(itemBolsa,
                new AlterarStatusRequest(StatusItem.ACEITO, maria.id(), null));
            pedidoService.alterarStatusItem(itemBolsa,
                new AlterarStatusRequest(StatusItem.EM_PRODUCAO, rosa.id(), null));

            // A Joana recusa o painel, com motivo
            Long itemPainel = pedido1.lojas().get(1).itens().get(0).id();
            pedidoService.alterarStatusItem(itemPainel,
                new AlterarStatusRequest(StatusItem.RECUSADO, joana.id(), "Peça reservada para exposição"));

            // Pedido 2: Beatriz compra só da Encantos
            pedidoService.criar(new PedidoRequest(beatriz.id(), List.of(
                new ItemPedidoRequest(painel.id(), 1))));

            log.info("Seed carregado: 6 usuários, 2 lojas, 5 produtos, 2 pedidos (admin id={})", admin.id());
        };
    }
}
