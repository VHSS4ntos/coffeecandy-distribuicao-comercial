package br.edu.utfpr.coffeecandy.distribuicao.model.dto;

/**
 * Critérios de agrupamento do relatório de faturamento.
 *
 * @author Equipe CoffeeCandy
 */
public enum TipoAgrupamento {

    /** Faturamento somado pelo fornecedor de cada item. */
    FORNECEDOR("Por fornecedor"),
    /** Faturamento somado pelo representante do pedido, com cálculo de comissão. */
    REPRESENTANTE("Por representante"),
    /** Faturamento somado pelo setor do cliente. */
    SETOR("Por setor");

    private final String descricao;

    TipoAgrupamento(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna a descrição para exibição.
     *
     * @return descrição legível
     */
    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
