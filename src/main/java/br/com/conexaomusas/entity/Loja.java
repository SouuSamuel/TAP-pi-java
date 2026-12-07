package br.com.conexaomusas.entity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "lojas")
public class Loja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    private String descricao;

    @Column(nullable = false)
    private boolean ativa = true;

    /**
     * 1:1 — cada artesã é dona de no máximo uma loja e cada loja tem uma dona.
     * Lado proprietário: a FK dona_id (única) fica na tabela LOJAS.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dona_id", nullable = false, unique = true)
    private Usuario dona;

    /**
     * N:N — outras artesãs podem ajudar a gerenciar a loja, e uma artesã
     * pode ajudar em várias lojas. Tabela de junção LOJA_AJUDANTES.
     */
    @ManyToMany
    @JoinTable(
        name = "loja_ajudantes",
        joinColumns = @JoinColumn(name = "loja_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private Set<Usuario> ajudantes = new LinkedHashSet<>();

    /** 1:N — lado inverso; a FK loja_id fica em PRODUTOS. */
    @OneToMany(mappedBy = "loja")
    private List<Produto> produtos = new ArrayList<>();

    public Loja() {}

    public Long getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }

    public Usuario getDona() { return dona; }
    /**
     * Mantém os dois lados do 1:1 sincronizados em memória. O banco só olha
     * o lado proprietário (dona_id), mas sem isso usuario.getLoja() ficaria
     * desatualizado dentro da mesma transação.
     */
    public void setDona(Usuario dona) {
        if (this.dona != null && this.dona.getLoja() == this) {
            this.dona.setLoja(null);
        }
        this.dona = dona;
        if (dona != null) {
            dona.setLoja(this);
        }
    }

    public Set<Usuario> getAjudantes() { return ajudantes; }

    public List<Produto> getProdutos() { return produtos; }

    /** A dona ou uma ajudante pode gerenciar a loja. */
    public boolean podeSerGerenciadaPor(Usuario usuario) {
        return dona.getId().equals(usuario.getId())
            || ajudantes.stream().anyMatch(a -> a.getId().equals(usuario.getId()));
    }
}
