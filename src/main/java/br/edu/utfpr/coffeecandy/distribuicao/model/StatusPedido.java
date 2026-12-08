package br.edu.utfpr.coffeecandy.distribuicao.model;

/**
 * Situações possíveis de um {@link Pedido}.
 *
 * <p>Transições permitidas: {@code ABERTO → FATURADO} e {@code ABERTO → CANCELADO}.
 * Os estados {@code FATURADO} e {@code CANCELADO} são finais.</p>
 *
 * @author Equipe CoffeeCandy
 */
public enum StatusPedido {

    /** Pedido em digitação: pode ser alterado livremente. */
    ABERTO("Aberto"),
    /** Pedido faturado: entra no cálculo de faturamento e comissão. */
    FATURADO("Faturado"),
    /** Pedido cancelado: não entra no faturamento. */
    CANCELADO("Cancelado");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna o nome do status para exibição.
     *
     * @return descrição legível
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Indica se um pedido neste status ainda pode ser alterado.
     *
     * @return {@code true} apenas para {@link #ABERTO}
     */
    public boolean permiteAlteracao() {
        return this == ABERTO;
    }

    /**
     * Verifica se a transição deste status para o status de destino é permitida.
     *
     * @param destino status desejado
     * @return {@code true} se a transição é válida
     */
    public boolean podeMudarPara(StatusPedido destino) {
        return this == ABERTO && (destino == FATURADO || destino == CANCELADO);
    }

    @Override
    public String toString() {
        return descricao;
    }
}
