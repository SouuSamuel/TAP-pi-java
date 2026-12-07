package br.com.conexaomusas.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conexaomusas.dto.AlterarStatusRequest;
import br.com.conexaomusas.dto.HistoricoStatusResponse;
import br.com.conexaomusas.dto.ItemPedidoRequest;
import br.com.conexaomusas.dto.ItemPedidoResponse;
import br.com.conexaomusas.dto.PedidoRequest;
import br.com.conexaomusas.dto.PedidoResponse;
import br.com.conexaomusas.entity.ItemPedido;
import br.com.conexaomusas.entity.Loja;
import br.com.conexaomusas.entity.Pedido;
import br.com.conexaomusas.entity.Produto;
import br.com.conexaomusas.entity.StatusItem;
import br.com.conexaomusas.entity.TipoUsuario;
import br.com.conexaomusas.entity.Usuario;
import br.com.conexaomusas.exception.RecursoNaoEncontradoException;
import br.com.conexaomusas.exception.RegraNegocioException;
import br.com.conexaomusas.mapper.PedidoMapper;
import br.com.conexaomusas.repository.ItemPedidoRepository;
import br.com.conexaomusas.repository.LojaRepository;
import br.com.conexaomusas.repository.PedidoRepository;
import br.com.conexaomusas.repository.ProdutoRepository;
import br.com.conexaomusas.repository.UsuarioRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LojaRepository lojaRepository;
    private final NotificacaoService notificacaoService;
    private final PedidoMapper pedidoMapper;

    public PedidoService(
        PedidoRepository pedidoRepository,
        ItemPedidoRepository itemPedidoRepository,
        ProdutoRepository produtoRepository,
        UsuarioRepository usuarioRepository,
        LojaRepository lojaRepository,
        NotificacaoService notificacaoService,
        PedidoMapper pedidoMapper
    ) {
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.produtoRepository = produtoRepository;
        this.usuarioRepository = usuarioRepository;
        this.lojaRepository = lojaRepository;
        this.notificacaoService = notificacaoService;
        this.pedidoMapper = pedidoMapper;
    }

    /**
     * Finaliza o carrinho: cria um pedido com itens de uma ou várias lojas.
     * Regras: só CLIENTE compra; produto ativo; loja ativa; estoque suficiente
     * (o estoque é baixado na hora); retirada só no Shopping Cianê.
     */
    @Transactional
    public PedidoResponse criar(PedidoRequest request) {
        Usuario cliente = encontrarUsuario(request.clienteId());
        if (cliente.getTipo() != TipoUsuario.CLIENTE || !cliente.isAtivo()) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST,
                "Somente clientes ativas podem fazer pedidos");
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);

        for (ItemPedidoRequest itemReq : request.itens()) {
            Produto produto = produtoRepository.findById(itemReq.produtoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                    "Produto " + itemReq.produtoId() + " não encontrado"));

            if (!produto.isAtivo() || !produto.getLoja().isAtiva()) {
                throw new RegraNegocioException("Produto \"" + produto.getNome() + "\" não está disponível");
            }
            if (produto.getEstoque() < itemReq.quantidade()) {
                throw new RegraNegocioException("Estoque insuficiente para \"" + produto.getNome()
                    + "\" (disponível: " + produto.getEstoque() + ")");
            }

            produto.setEstoque(produto.getEstoque() - itemReq.quantidade());

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setLoja(produto.getLoja());
            item.setNomeProduto(produto.getNome());
            item.setPrecoUnitario(produto.getPreco());
            item.setQuantidade(itemReq.quantidade());
            item.registrarCriacao(cliente);
            pedido.adicionarItem(item);
        }

        Pedido salvo = pedidoRepository.save(pedido); // cascade salva itens e histórico

        notificacaoService.notificar(cliente, "Pedido #" + salvo.getId()
            + " criado. Retirada no " + Pedido.LOCAL_RETIRADA + ".");
        for (Loja loja : lojasDoPedido(salvo)) {
            notificacaoService.notificar(loja.getDona(),
                "Novo pedido #" + salvo.getId() + " para a loja " + loja.getNome() + ".");
        }

        return pedidoMapper.toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAll().stream().map(pedidoMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return pedidoMapper.toResponse(encontrarPedido(id));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarPorCliente(Long clienteId) {
        encontrarUsuario(clienteId);
        return pedidoRepository.findByClienteIdOrderByCriadoEmDesc(clienteId)
            .stream().map(pedidoMapper::toResponse).toList();
    }

    /** Visão da artesã: só os itens que a loja dela precisa atender. */
    @Transactional(readOnly = true)
    public List<ItemPedidoResponse> listarItensDaLoja(Long lojaId) {
        if (!lojaRepository.existsById(lojaId)) {
            throw new RecursoNaoEncontradoException("Loja não encontrada");
        }
        return itemPedidoRepository.findByLojaIdOrderByIdDesc(lojaId)
            .stream().map(pedidoMapper::toItemResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> historicoDoItem(Long itemId) {
        return encontrarItem(itemId).getHistorico().stream()
            .map(pedidoMapper::toHistoricoResponse).toList();
    }

    /**
     * Muda o status de um item seguindo a linha do tempo.
     * Dona/ajudante da loja (ou admin) avançam o item; a cliente só pode cancelar
     * antes da produção. Recusa e cancelamento exigem motivo e devolvem o estoque.
     */
    @Transactional
    public PedidoResponse alterarStatusItem(Long itemId, AlterarStatusRequest request) {
        ItemPedido item = encontrarItem(itemId);
        Usuario responsavel = encontrarUsuario(request.responsavelId());
        StatusItem novo = request.status();
        Pedido pedido = item.getPedido();

        boolean ehCliente = pedido.getCliente().getId().equals(responsavel.getId());
        boolean gerenciaLoja = responsavel.getTipo() == TipoUsuario.ADMIN
            || item.getLoja().podeSerGerenciadaPor(responsavel);

        if (!gerenciaLoja) {
            boolean clienteCancelando = ehCliente && novo == StatusItem.CANCELADO;
            if (!clienteCancelando) {
                throw new RegraNegocioException(HttpStatus.FORBIDDEN,
                    "Somente a dona, uma ajudante da loja ou um admin podem alterar este item");
            }
            if (!podeSerCanceladoPelaCliente(item)) {
                throw new RegraNegocioException(
                    "A cliente só pode cancelar itens PENDENTE ou ACEITO (antes da produção)");
            }
        }

        aplicarMudanca(item, novo, request.motivo(), responsavel);

        if (ehCliente) {
            notificacaoService.notificar(item.getLoja().getDona(), "A cliente cancelou \""
                + item.getNomeProduto() + "\" do pedido #" + pedido.getId() + ". Motivo: " + request.motivo());
        } else {
            notificacaoService.notificar(pedido.getCliente(), "\"" + item.getNomeProduto()
                + "\" do pedido #" + pedido.getId() + " agora está " + novo + ".");
        }
        return pedidoMapper.toResponse(pedido);
    }

    /** A cliente cancela o pedido inteiro: todos os itens que ainda podem ser cancelados. */
    @Transactional
    public PedidoResponse cancelarPedido(Long pedidoId, String motivo) {
        Pedido pedido = encontrarPedido(pedidoId);
        List<ItemPedido> cancelaveis = pedido.getItens().stream()
            .filter(this::podeSerCanceladoPelaCliente)
            .toList();

        if (cancelaveis.isEmpty()) {
            throw new RegraNegocioException(
                "Nenhum item pode ser cancelado: todos já estão em produção ou encerrados");
        }

        Set<Loja> lojasAfetadas = new LinkedHashSet<>();
        for (ItemPedido item : cancelaveis) {
            aplicarMudanca(item, StatusItem.CANCELADO, motivo, pedido.getCliente());
            lojasAfetadas.add(item.getLoja());
        }
        for (Loja loja : lojasAfetadas) {
            notificacaoService.notificar(loja.getDona(), "Pedido #" + pedido.getId()
                + " foi cancelado pela cliente. Motivo: " + motivo);
        }
        return pedidoMapper.toResponse(pedido);
    }

    private void aplicarMudanca(ItemPedido item, StatusItem novo, String motivo, Usuario responsavel) {
        if (!item.getStatus().podeIrPara(novo)) {
            throw new RegraNegocioException("Transição inválida: " + item.getStatus() + " -> " + novo);
        }
        if (novo.exigeMotivo() && (motivo == null || motivo.isBlank())) {
            throw new RegraNegocioException(HttpStatus.BAD_REQUEST,
                "Informe o motivo para " + novo);
        }
        if (novo.devolveEstoque()) {
            Produto produto = item.getProduto();
            produto.setEstoque(produto.getEstoque() + item.getQuantidade());
        }
        item.mudarStatus(novo, motivo, responsavel);
        item.getPedido().recalcularStatus();
    }

    private boolean podeSerCanceladoPelaCliente(ItemPedido item) {
        return item.getStatus() == StatusItem.PENDENTE || item.getStatus() == StatusItem.ACEITO;
    }

    private Set<Loja> lojasDoPedido(Pedido pedido) {
        Set<Loja> lojas = new LinkedHashSet<>();
        pedido.getItens().forEach(i -> lojas.add(i.getLoja()));
        return lojas;
    }

    private Pedido encontrarPedido(Long id) {
        return pedidoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado"));
    }

    private ItemPedido encontrarItem(Long id) {
        return itemPedidoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Item de pedido não encontrado"));
    }

    private Usuario encontrarUsuario(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }
}
