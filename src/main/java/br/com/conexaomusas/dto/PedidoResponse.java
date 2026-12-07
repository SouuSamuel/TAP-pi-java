package br.com.conexaomusas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.com.conexaomusas.entity.StatusPedido;

/** O pedido volta agrupado por loja: cada loja vê e atende a sua parte. */
public record PedidoResponse(
    Long id,
    UsuarioResumo cliente,
    StatusPedido status,
    String localRetirada,
    BigDecimal total,
    LocalDateTime criadoEm,
    List<PedidoLojaResponse> lojas
) {}
