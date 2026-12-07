package br.com.conexaomusas.entity;

/**
 * Status de cada item do pedido. Cada loja trata os seus itens,
 * por isso o status fica no item e não no pedido.
 */
public enum StatusItem {
    PENDENTE,
    ACEITO,
    EM_PRODUCAO,
    PRONTO,
    CONCLUIDO,
    RECUSADO,
    CANCELADO;

    /** Regra de negócio: transições permitidas na linha do tempo do item. */
    public boolean podeIrPara(StatusItem novo) {
        return switch (this) {
            case PENDENTE -> novo == ACEITO || novo == RECUSADO || novo == CANCELADO;
            case ACEITO -> novo == EM_PRODUCAO || novo == PRONTO || novo == CANCELADO;
            case EM_PRODUCAO -> novo == PRONTO || novo == CANCELADO;
            case PRONTO -> novo == CONCLUIDO || novo == CANCELADO;
            case CONCLUIDO, RECUSADO, CANCELADO -> false;
        };
    }

    public boolean exigeMotivo() {
        return this == RECUSADO || this == CANCELADO;
    }

    public boolean encerrado() {
        return this == CONCLUIDO || this == RECUSADO || this == CANCELADO;
    }

    public boolean devolveEstoque() {
        return this == RECUSADO || this == CANCELADO;
    }
}
