# Conexão Musas — Backend Java (TAP)

Backend em **Java + Spring Boot + Spring Data JPA + H2** do Projeto Integrador **Conexão Musas**, feito para a disciplina **Técnicas Avançadas de Programação** (Fatec Sorocaba, ADS).

## Objetivo do PI

O Conexão Musas é um marketplace das artesãs do Instituto Empodera / LaçosEmpodera. Clientes compram peças de várias lojas num só pedido; cada artesã vê e atende só a parte do pedido que é da loja dela. A retirada é feita somente no **Shopping Cianê**, em Sorocaba.

O site oficial do PI usa outro backend (Node/Fastify). Este módulo Java reimplementa o núcleo do domínio (usuários, lojas, produtos, pedidos, status e notificações) para atender aos requisitos da disciplina. Ele é independente do site.

## Grupo

| Nome | Papel |
| --- | --- |
| Samuel Jesus Gonzaga do Nascimento | Líder e backend |
| Samuel Lara | Banco de dados |
| Stella Azevedo | Frontend |

## Tecnologias

Java 21+ (testado com JDK 25) · Spring Boot 4.2 · Spring Web MVC · Spring Data JPA (Hibernate) · Bean Validation · H2 em memória · Maven Wrapper · JUnit 5 e MockMvc.

## Requisitos atendidos

| Requisito | Onde está |
| --- | --- |
| Camadas Controller → Service → Repository | `controller/`, `service/`, `repository/` |
| CRUD completo | Usuários, Lojas e Produtos (POST, GET lista, GET por id, PUT, DELETE) |
| Relacionamentos JPA reais | `@OneToOne`, `@ManyToMany`, `@OneToMany`/`@ManyToOne` (veja [Docs/diagrama-jpa.md](Docs/diagrama-jpa.md)) |
| DTOs e Mappers | `dto/` (records de entrada e saída) e `mapper/` |
| Bean Validation | `@NotBlank`, `@Email`, `@Pattern`, `@Min`, `@DecimalMin`, `@NotEmpty`, `@Valid` em listas |
| Erros em JSON | `exception/GlobalExceptionHandler` (400, 403, 404 e 409, com mensagem por campo) |
| Regras de negócio | Nos Services (lista abaixo) |
| Seed | `config/DataSeeder` (passa pelos Services, então segue as mesmas regras) |
| H2 com console | `http://localhost:8080/h2-console` |
| Testes | 20 testes de integração e de HTTP em `src/test` |

## Como executar

Pré-requisito: JDK 21 ou mais novo no `PATH` (`java -version`). O Maven vem junto, pelo wrapper.

```powershell
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. O banco é recriado a cada execução, já com os dados de demonstração.

Para rodar os testes:

```powershell
.\mvnw.cmd test
```

Se o PC tiver pouca memória, limite o Maven antes de rodar: `$env:MAVEN_OPTS="-Xmx512m"`.

## Banco H2

| Campo | Valor |
| --- | --- |
| Console | http://localhost:8080/h2-console |
| JDBC URL | `jdbc:h2:mem:conexaomusas` |
| Usuário | `sa` |
| Senha | (vazia) |

As tabelas são criadas pelo Hibernate a partir das entidades (`ddl-auto=create-drop`). Consultas úteis para a apresentação:

```sql
-- 1:1 artesã -> loja (FK DONA_ID)
SELECT l.ID, l.NOME AS LOJA, u.NOME AS DONA FROM LOJAS l JOIN USUARIOS u ON u.ID = l.DONA_ID;

-- N:N tabela de junção
SELECT l.NOME AS LOJA, u.NOME AS AJUDANTE
FROM LOJA_AJUDANTES la JOIN LOJAS l ON l.ID = la.LOJA_ID JOIN USUARIOS u ON u.ID = la.USUARIO_ID;

-- Pedido dividido por loja
SELECT i.PEDIDO_ID, l.NOME AS LOJA, i.NOME_PRODUTO, i.QUANTIDADE, i.STATUS
FROM ITENS_PEDIDO i JOIN LOJAS l ON l.ID = i.LOJA_ID ORDER BY i.PEDIDO_ID, l.NOME;

-- Linha do tempo de um item
SELECT * FROM HISTORICO_STATUS WHERE ITEM_PEDIDO_ID = 1 ORDER BY DATA_HORA;

-- Chaves estrangeiras criadas
SELECT TABLE_NAME, CONSTRAINT_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
WHERE CONSTRAINT_TYPE = 'FOREIGN KEY' ORDER BY TABLE_NAME;
```

## Modelo e relacionamentos

![Diagrama JPA](Docs/diagrama-jpa-conexao-musas.png)

O diagrama completo e a justificativa de cada FK estão em [Docs/diagrama-jpa.md](Docs/diagrama-jpa.md). Resumo:

- **Usuário 1:1 Loja** (`@OneToOne`): a FK `dona_id` (única) fica em `LOJAS`.
- **Loja N:N Usuário** (`@ManyToMany` + `@JoinTable`): artesãs ajudantes, na tabela `LOJA_AJUDANTES`.
- **Loja 1:N Produto**: FK `loja_id` em `PRODUTOS`.
- **Usuário 1:N Pedido 1:N ItemPedido**: o pedido tem `cascade = ALL`, então salvar o pedido salva os itens.
- **ItemPedido N:1 Produto e N:1 Loja**: a FK `loja_id` no item divide o pedido por loja.
- **ItemPedido 1:N HistoricoStatus**: a linha do tempo, com motivo e responsável.
- **Usuário 1:N Notificação**.

## Regras de negócio

- Só usuárias do tipo `ARTESA` podem ter loja ou ser ajudantes; cada artesã tem no máximo **uma** loja (409).
- A dona não pode ser ajudante da própria loja; a mesma ajudante não entra duas vezes.
- O e-mail do usuário é único (409).
- Só `CLIENTE` faz pedido. O produto precisa estar ativo e ter **estoque**; o estoque baixa na compra.
- O pedido é **dividido por loja** e a retirada é sempre no **Shopping Cianê**.
- O status de cada item segue a linha do tempo: `PENDENTE → ACEITO → EM_PRODUCAO → PRONTO → CONCLUIDO`. Pode ir para `RECUSADO` (a partir de PENDENTE) ou `CANCELADO` (antes de CONCLUIDO). Transição fora disso dá 409.
- **Recusa e cancelamento exigem motivo** (400) e **devolvem o estoque**.
- Só a dona, uma ajudante da loja ou um admin avançam o status (403). A cliente só pode cancelar itens `PENDENTE` ou `ACEITO`.
- O status do pedido é calculado a partir dos itens: `ABERTO`, `PARCIALMENTE_CANCELADO`, `CONCLUIDO` ou `CANCELADO`.
- Pedido não é apagado nem editado livremente: ele é cancelado, e o histórico fica guardado.
- Não se exclui loja com produtos ou pedidos, produto já vendido (desative-o) nem usuário com loja ou pedidos (409).
- Cada evento gera uma notificação: novo pedido para a dona, mudança de status para a cliente e cancelamento para a dona.

## Dados de demonstração (seed)

| ID | Usuário | Tipo | Observação |
| --- | --- | --- | --- |
| 1 | Admin Instituto Empodera | ADMIN | |
| 2 | Maria Aparecida | ARTESA | Dona da loja 1 (Ateliê Musas Sorocaba) |
| 3 | Joana Silva | ARTESA | Dona da loja 2 (Encantos Artesanais) |
| 4 | Rosa Lima | ARTESA | Ajudante da loja 1 |
| 5 | Carla Souza | CLIENTE | Pedido 1 (duas lojas) |
| 6 | Beatriz Santos | CLIENTE | Pedido 2 |

Há 5 produtos (3 na loja 1 e 2 na loja 2). No pedido 1, a bolsa está `EM_PRODUCAO` (aceita pela Maria e colocada em produção pela ajudante Rosa), o colar está `PENDENTE` e o painel foi `RECUSADO` com motivo.

## Endpoints

### Usuários `/api/usuarios`
| Método | Rota | Descrição |
| --- | --- | --- |
| POST | `/api/usuarios` | Cadastrar (201) |
| GET | `/api/usuarios` | Listar |
| GET | `/api/usuarios/{id}` | Buscar |
| PUT | `/api/usuarios/{id}` | Atualizar |
| DELETE | `/api/usuarios/{id}` | Excluir (204) |
| GET | `/api/usuarios/{id}/pedidos` | Pedidos da cliente |
| GET | `/api/usuarios/{id}/notificacoes` | Notificações do usuário |

### Lojas `/api/lojas`
| Método | Rota | Descrição |
| --- | --- | --- |
| POST | `/api/lojas` | Cadastrar com `donaId` (201) |
| GET | `/api/lojas` | Listar |
| GET | `/api/lojas/{id}` | Buscar |
| PUT | `/api/lojas/{id}` | Atualizar |
| DELETE | `/api/lojas/{id}` | Excluir (204, ou 409 se tiver produtos) |
| GET | `/api/lojas/{id}/produtos` | Produtos da loja |
| GET | `/api/lojas/{id}/itens-pedido` | Itens de pedido que a loja deve atender |
| GET | `/api/lojas/{id}/ajudantes` | Ajudantes (N:N) |
| POST | `/api/lojas/{id}/ajudantes/{usuarioId}` | Adicionar ajudante |
| DELETE | `/api/lojas/{id}/ajudantes/{usuarioId}` | Remover ajudante |

### Produtos `/api/produtos`
| Método | Rota | Descrição |
| --- | --- | --- |
| POST | `/api/produtos` | Cadastrar com `lojaId` (201) |
| GET | `/api/produtos` | Listar |
| GET | `/api/produtos/{id}` | Buscar |
| PUT | `/api/produtos/{id}` | Atualizar |
| PATCH | `/api/produtos/{id}/desativar` e `/ativar` | Tirar ou voltar à venda |
| DELETE | `/api/produtos/{id}` | Excluir (204, ou 409 se já vendido) |

### Pedidos `/api/pedidos`
| Método | Rota | Descrição |
| --- | --- | --- |
| POST | `/api/pedidos` | Finalizar o carrinho (201) |
| GET | `/api/pedidos` | Listar |
| GET | `/api/pedidos/{id}` | Buscar (agrupado por loja) |
| POST | `/api/pedidos/{id}/cancelar` | Cliente cancela, com motivo |
| PATCH | `/api/pedidos/itens/{itemId}/status` | Mudar o status de um item |
| GET | `/api/pedidos/itens/{itemId}/historico` | Linha do tempo do item |

### Notificações
| Método | Rota | Descrição |
| --- | --- | --- |
| PATCH | `/api/notificacoes/{id}/lida` | Marcar como lida |

A coleção pronta para o Postman está em [Docs/conexao-musas-tap.postman_collection.json](Docs/conexao-musas-tap.postman_collection.json) (no Postman: *Import* e escolher o arquivo).

## Exemplos de requisições

**Cadastrar uma artesã e a loja dela (1:1)**

```http
POST /api/usuarios
{ "nome": "Lúcia Ferreira", "email": "lucia@conexaomusas.com", "telefone": "15999990009", "tipo": "ARTESA" }
```

```http
POST /api/lojas
{ "nome": "Bordados da Lúcia", "descricao": "Bordado livre", "donaId": 7 }
```

Resposta `201`:

```json
{ "id": 3, "nome": "Bordados da Lúcia", "descricao": "Bordado livre", "ativa": true,
  "dona": { "id": 7, "nome": "Lúcia Ferreira" }, "ajudantes": [], "quantidadeProdutos": 0 }
```

**Adicionar uma ajudante (N:N)**

```http
POST /api/lojas/3/ajudantes/4
```

**Cadastrar um produto (N:1)**

```http
POST /api/produtos
{ "nome": "Toalha bordada", "descricao": "Toalha de lavabo", "categoria": "Casa",
  "preco": 45.00, "estoque": 4, "lojaId": 3 }
```

**Fazer um pedido com produtos de duas lojas**

```http
POST /api/pedidos
{ "clienteId": 5, "itens": [ { "produtoId": 3, "quantidade": 1 }, { "produtoId": 5, "quantidade": 2 } ] }
```

Resposta `201` (resumida):

```json
{
  "id": 3, "cliente": { "id": 5, "nome": "Carla Souza" }, "status": "ABERTO",
  "localRetirada": "Shopping Cianê - Sorocaba/SP", "total": 123.90,
  "lojas": [
    { "lojaId": 1, "nomeLoja": "Ateliê Musas Sorocaba", "subtotal": 24.90,
      "itens": [ { "id": 5, "nomeProduto": "Tiara bordada", "quantidade": 1, "status": "PENDENTE" } ] },
    { "lojaId": 2, "nomeLoja": "Encantos Artesanais", "subtotal": 99.00,
      "itens": [ { "id": 6, "nomeProduto": "Porta-vaso de macramê", "quantidade": 2, "status": "PENDENTE" } ] }
  ]
}
```

**A artesã aceita o item e depois o recusa, com motivo**

```http
PATCH /api/pedidos/itens/5/status
{ "status": "ACEITO", "responsavelId": 2 }
```

```http
PATCH /api/pedidos/itens/5/status
{ "status": "CANCELADO", "responsavelId": 2, "motivo": "Material em falta" }
```

**A cliente cancela o pedido**

```http
POST /api/pedidos/3/cancelar
{ "motivo": "Comprei errado" }
```

**Erro de validação** (`POST /api/lojas` com `{"nome": ""}`) → `400`:

```json
{ "status": 400, "erro": "Bad Request", "mensagem": "Dados inválidos", "caminho": "/api/lojas",
  "campos": { "nome": "O nome da loja é obrigatório", "donaId": "A dona da loja (donaId) é obrigatória" } }
```

## Estrutura

```
src/main/java/br/com/conexaomusas
├── config/        DataSeeder (dados iniciais)
├── controller/    Endpoints REST
├── dto/           Records de entrada (Request) e saída (Response)
├── entity/        Entidades JPA e enums
├── exception/     Exceções de negócio e handler global
├── mapper/        Conversão Entity <-> DTO
├── repository/    Interfaces JpaRepository
└── service/       Regras de negócio e transações
```
