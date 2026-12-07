# Diagrama JPA — Conexão Musas (TAP)

![Diagrama JPA](diagrama-jpa-conexao-musas.png)

Versão vetorial: [diagrama-jpa-conexao-musas.svg](diagrama-jpa-conexao-musas.svg). Abaixo, o mesmo modelo em Mermaid.

```mermaid
erDiagram
    USUARIOS ||--o| LOJAS : "é dona de (1:1)"
    LOJAS }o--o{ USUARIOS : "ajudantes (N:N via LOJA_AJUDANTES)"
    LOJAS ||--o{ PRODUTOS : possui
    USUARIOS ||--o{ PEDIDOS : faz
    PEDIDOS ||--|{ ITENS_PEDIDO : contém
    PRODUTOS ||--o{ ITENS_PEDIDO : "é comprado em"
    LOJAS ||--o{ ITENS_PEDIDO : atende
    ITENS_PEDIDO ||--|{ HISTORICO_STATUS : "linha do tempo"
    USUARIOS ||--o{ HISTORICO_STATUS : "responsável"
    USUARIOS ||--o{ NOTIFICACOES : recebe

    USUARIOS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR email UK
        VARCHAR telefone
        VARCHAR tipo "CLIENTE | ARTESA | ADMIN"
        BOOLEAN ativo
        TIMESTAMP criado_em
    }
    LOJAS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR descricao
        BOOLEAN ativa
        BIGINT dona_id FK,UK
    }
    LOJA_AJUDANTES {
        BIGINT loja_id FK
        BIGINT usuario_id FK
    }
    PRODUTOS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR descricao
        VARCHAR categoria
        DECIMAL preco
        INT estoque
        BOOLEAN ativo
        BIGINT loja_id FK
    }
    PEDIDOS {
        BIGINT id PK
        BIGINT cliente_id FK
        VARCHAR status
        VARCHAR local_retirada
        TIMESTAMP criado_em
    }
    ITENS_PEDIDO {
        BIGINT id PK
        BIGINT pedido_id FK
        BIGINT produto_id FK
        BIGINT loja_id FK
        VARCHAR nome_produto
        DECIMAL preco_unitario
        INT quantidade
        VARCHAR status
    }
    HISTORICO_STATUS {
        BIGINT id PK
        BIGINT item_pedido_id FK
        BIGINT responsavel_id FK
        VARCHAR status_anterior
        VARCHAR status_novo
        VARCHAR motivo
        TIMESTAMP data_hora
    }
    NOTIFICACOES {
        BIGINT id PK
        BIGINT usuario_id FK
        VARCHAR mensagem
        BOOLEAN lida
        TIMESTAMP criada_em
    }
```

## Relacionamentos, cardinalidade e chaves estrangeiras

| Relação | Tipo JPA | Lado proprietário (tem a FK) | FK / tabela | Regra de negócio |
| --- | --- | --- | --- | --- |
| Artesã — Loja | `@OneToOne` | `Loja.dona` | `LOJAS.DONA_ID` (UNIQUE) | Cada artesã tem no máximo uma loja; cada loja tem uma dona. `Usuario.loja` é o lado inverso (`mappedBy = "dona"`). |
| Loja — Ajudantes | `@ManyToMany` + `@JoinTable` | `Loja.ajudantes` | Tabela de junção `LOJA_AJUDANTES (LOJA_ID, USUARIO_ID)` | Outras artesãs ajudam a gerenciar a loja; uma artesã pode ajudar várias lojas. |
| Loja — Produtos | `@OneToMany` / `@ManyToOne` | `Produto.loja` | `PRODUTOS.LOJA_ID` | Todo produto pertence a uma loja. |
| Cliente — Pedidos | `@ManyToOne` | `Pedido.cliente` | `PEDIDOS.CLIENTE_ID` | Uma cliente faz vários pedidos. |
| Pedido — Itens | `@OneToMany(cascade = ALL, orphanRemoval)` / `@ManyToOne` | `ItemPedido.pedido` | `ITENS_PEDIDO.PEDIDO_ID` | O item não existe sem o pedido; salvar o pedido salva os itens. |
| Item — Produto | `@ManyToOne` | `ItemPedido.produto` | `ITENS_PEDIDO.PRODUTO_ID` | Produto vendido não pode ser excluído (só desativado). |
| Item — Loja | `@ManyToOne` | `ItemPedido.loja` | `ITENS_PEDIDO.LOJA_ID` | É o que divide o pedido por loja: cada loja atende só os seus itens. |
| Item — Histórico | `@OneToMany(cascade = ALL)` / `@ManyToOne` | `HistoricoStatus.item` | `HISTORICO_STATUS.ITEM_PEDIDO_ID` | Linha do tempo de cada mudança de status, com motivo. |
| Histórico — Responsável | `@ManyToOne` | `HistoricoStatus.responsavel` | `HISTORICO_STATUS.RESPONSAVEL_ID` | Quem fez a mudança. |
| Usuário — Notificações | `@ManyToOne` | `Notificacao.usuario` | `NOTIFICACOES.USUARIO_ID` | Avisos de novo pedido, mudança de status e cancelamento. |

## Decisões de projeto

- **DTOs nas respostas:** a API nunca devolve entidades. `LojaResponse` traz a dona e as ajudantes como `UsuarioResumo (id, nome)`, o que evita o ciclo `Loja → Usuario → Loja` na serialização JSON.
- **Sincronização dos dois lados:** `Loja.setDona()` também atualiza `usuario.getLoja()`, e `Produto.setLoja()` atualiza `loja.getProdutos()`. O banco só lê o lado proprietário, mas sem isso o objeto em memória ficaria desatualizado na mesma transação (erro comum que um teste nosso pegou).
- **`FetchType.LAZY`** em todos os `@ManyToOne`, para não carregar dados desnecessários; as conversões para DTO acontecem dentro de `@Transactional` no Service.
- **Cópia de nome e preço no item:** se a artesã mudar o preço depois, o pedido antigo continua com o valor da compra.
