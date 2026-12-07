package br.com.conexaomusas.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Item do pedido. Cada item pertence a um pedido, aponta para o produto
 * comprado e para a loja que vai atender — é assim que o pedido é
 * "dividido por loja".
 */
@Entity
@Table(name = "itens_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** N:1 — FK pedido_id. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    /** N:1 — FK produto_id. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    /** N:1 — FK loja_id. Guardada no item para cada loja ver só os seus itens. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loja_id", nullable = false)
    private Loja loja;

    /** Cópia do nome e do preço no momento da compra. */
    @Column(name = "nome_produto", nullable = false, length = 150)
    private String nomeProduto;

    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    @Column(nullable = false)
    private Integer quantidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusItem status = StatusItem.PENDENTE;

    /** 1:N — linha do tempo do item. FK item_pedido_id em HISTORICO_STATUS. */
    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataHora ASC")
    private List<HistoricoStatus> historico = new ArrayList<>();

    public ItemPedido() {}

    /** Primeiro registro da linha do tempo: item criado como PENDENTE. */
    public void registrarCriacao(Usuario cliente) {
        HistoricoStatus registro = new HistoricoStatus();
        registro.setItem(this);
        registro.setStatusAnterior(null);
        registro.setStatusNovo(StatusItem.PENDENTE);
        registro.setMotivo("Pedido criado");
        registro.setResponsavel(cliente);
        registro.setDataHora(LocalDateTime.now());
        historico.add(registro);
    }

    /** Muda o status e registra a mudança na linha do tempo. */
    public void mudarStatus(StatusItem novo, String motivo, Usuario responsavel) {
        HistoricoStatus registro = new HistoricoStatus();
        registro.setItem(this);
        registro.setStatusAnterior(this.status);
        registro.setStatusNovo(novo);
        registro.setMotivo(motivo);
        registro.setResponsavel(responsavel);
        registro.setDataHora(LocalDateTime.now());
        historico.add(registro);
        this.status = novo;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }

    public Long getId() { return id; }

    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }

    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }

    public Loja getLoja() { return loja; }
    public void setLoja(Loja loja) { this.loja = loja; }

    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public BigDecimal getPrecoUnitario() { return precoUnitario; }
    public void setPrecoUnitario(BigDecimal precoUnitario) { this.precoUnitario = precoUnitario; }

    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }

    public StatusItem getStatus() { return status; }

    public List<HistoricoStatus> getHistorico() { return historico; }
}
