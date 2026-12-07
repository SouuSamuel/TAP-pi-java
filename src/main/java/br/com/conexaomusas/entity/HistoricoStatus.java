package br.com.conexaomusas.entity;

import java.time.LocalDateTime;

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
import jakarta.persistence.Table;

/** Um registro da linha do tempo de um item do pedido. */
@Entity
@Table(name = "historico_status")
public class HistoricoStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** N:1 — FK item_pedido_id. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_pedido_id", nullable = false)
    private ItemPedido item;

    /** Nulo no primeiro registro (criação do item). */
    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", length = 20)
    private StatusItem statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo", nullable = false, length = 20)
    private StatusItem statusNovo;

    @Column(length = 255)
    private String motivo;

    /** N:1 — quem fez a mudança (FK responsavel_id). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsavel_id", nullable = false)
    private Usuario responsavel;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    public HistoricoStatus() {}

    public Long getId() { return id; }

    public ItemPedido getItem() { return item; }
    public void setItem(ItemPedido item) { this.item = item; }

    public StatusItem getStatusAnterior() { return statusAnterior; }
    public void setStatusAnterior(StatusItem statusAnterior) { this.statusAnterior = statusAnterior; }

    public StatusItem getStatusNovo() { return statusNovo; }
    public void setStatusNovo(StatusItem statusNovo) { this.statusNovo = statusNovo; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Usuario getResponsavel() { return responsavel; }
    public void setResponsavel(Usuario responsavel) { this.responsavel = responsavel; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
