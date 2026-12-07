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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class Pedido {

    /** No Conexão Musas a retirada é feita somente no Shopping Cianê. */
    public static final String LOCAL_RETIRADA = "Shopping Cianê - Sorocaba/SP";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** N:1 — uma cliente faz vários pedidos. FK cliente_id em PEDIDOS. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPedido status = StatusPedido.ABERTO;

    @Column(name = "local_retirada", nullable = false, length = 120)
    private String localRetirada = LOCAL_RETIRADA;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    /**
     * 1:N — o pedido é o "pai" dos itens. cascade + orphanRemoval:
     * salvar o pedido salva os itens juntos.
     */
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {}

    @PrePersist
    void aoCriar() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
    }

    /** Mantém os dois lados da associação sincronizados. */
    public void adicionarItem(ItemPedido item) {
        item.setPedido(this);
        itens.add(item);
    }

    public BigDecimal getTotal() {
        return itens.stream()
            .filter(i -> !i.getStatus().devolveEstoque())
            .map(ItemPedido::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Mesma regra do backend oficial: o status do pedido deriva dos itens. */
    public void recalcularStatus() {
        boolean todosCancelados = itens.stream().allMatch(i -> i.getStatus().devolveEstoque());
        boolean todosEncerrados = itens.stream().allMatch(i -> i.getStatus().encerrado());
        boolean algumCancelado = itens.stream().anyMatch(i -> i.getStatus().devolveEstoque());

        if (todosCancelados) {
            status = StatusPedido.CANCELADO;
        } else if (todosEncerrados) {
            status = StatusPedido.CONCLUIDO;
        } else if (algumCancelado) {
            status = StatusPedido.PARCIALMENTE_CANCELADO;
        } else {
            status = StatusPedido.ABERTO;
        }
    }

    public Long getId() { return id; }

    public Usuario getCliente() { return cliente; }
    public void setCliente(Usuario cliente) { this.cliente = cliente; }

    public StatusPedido getStatus() { return status; }

    public String getLocalRetirada() { return localRetirada; }

    public LocalDateTime getCriadoEm() { return criadoEm; }

    public List<ItemPedido> getItens() { return itens; }
}
