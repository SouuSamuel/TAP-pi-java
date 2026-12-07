package br.com.conexaomusas.mapper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import br.com.conexaomusas.dto.HistoricoStatusResponse;
import br.com.conexaomusas.dto.ItemPedidoResponse;
import br.com.conexaomusas.dto.PedidoLojaResponse;
import br.com.conexaomusas.dto.PedidoResponse;
import br.com.conexaomusas.entity.HistoricoStatus;
import br.com.conexaomusas.entity.ItemPedido;
import br.com.conexaomusas.entity.Loja;
import br.com.conexaomusas.entity.Pedido;

@Component
public class PedidoMapper {

    private final UsuarioMapper usuarioMapper;

    public PedidoMapper(UsuarioMapper usuarioMapper) {
        this.usuarioMapper = usuarioMapper;
    }

    /** Agrupa os itens por loja: é a "divisão do pedido por loja". */
    public PedidoResponse toResponse(Pedido pedido) {
        Map<Loja, List<ItemPedido>> porLoja = new LinkedHashMap<>();
        for (ItemPedido item : pedido.getItens()) {
            porLoja.computeIfAbsent(item.getLoja(), l -> new java.util.ArrayList<>()).add(item);
        }

        List<PedidoLojaResponse> lojas = porLoja.entrySet().stream()
            .map(e -> new PedidoLojaResponse(
                e.getKey().getId(),
                e.getKey().getNome(),
                e.getValue().stream()
                    .filter(i -> !i.getStatus().devolveEstoque())
                    .map(ItemPedido::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add),
                e.getValue().stream().map(this::toItemResponse).toList()
            ))
            .toList();

        return new PedidoResponse(
            pedido.getId(),
            usuarioMapper.toResumo(pedido.getCliente()),
            pedido.getStatus(),
            pedido.getLocalRetirada(),
            pedido.getTotal(),
            pedido.getCriadoEm(),
            lojas
        );
    }

    public ItemPedidoResponse toItemResponse(ItemPedido item) {
        return new ItemPedidoResponse(
            item.getId(),
            item.getPedido().getId(),
            item.getProduto().getId(),
            item.getNomeProduto(),
            item.getLoja().getId(),
            item.getPrecoUnitario(),
            item.getQuantidade(),
            item.getSubtotal(),
            item.getStatus()
        );
    }

    public HistoricoStatusResponse toHistoricoResponse(HistoricoStatus h) {
        return new HistoricoStatusResponse(
            h.getId(),
            h.getStatusAnterior(),
            h.getStatusNovo(),
            h.getMotivo(),
            usuarioMapper.toResumo(h.getResponsavel()),
            h.getDataHora()
        );
    }
}
