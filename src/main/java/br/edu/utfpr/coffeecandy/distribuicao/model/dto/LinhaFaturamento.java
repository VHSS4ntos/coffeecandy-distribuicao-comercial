package br.edu.utfpr.coffeecandy.distribuicao.model.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Linha do relatório de faturamento: um fornecedor, representante ou setor
 * com o número de pedidos faturados e o valor total no período.
 *
 * <p>Objeto imutável de transferência de dados (DTO).</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class LinhaFaturamento {

    private final String descricao;
    private final int quantidadePedidos;
    private final BigDecimal valorFaturado;
    /** Comissão do representante; {@code null} quando o agrupamento não é por representante. */
    private final BigDecimal comissao;

    /**
     * Cria uma linha do relatório.
     *
     * @param descricao         nome do fornecedor, representante ou setor
     * @param quantidadePedidos número de pedidos faturados distintos
     * @param valorFaturado     soma dos subtotais dos itens
     * @param comissao          comissão (apenas no agrupamento por representante)
     */
    public LinhaFaturamento(String descricao, int quantidadePedidos, BigDecimal valorFaturado,
                            BigDecimal comissao) {
        this.descricao = descricao;
        this.quantidadePedidos = quantidadePedidos;
        this.valorFaturado = valorFaturado;
        this.comissao = comissao;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getQuantidadePedidos() {
        return quantidadePedidos;
    }

    public BigDecimal getValorFaturado() {
        return valorFaturado;
    }

    public BigDecimal getComissao() {
        return comissao;
    }

    /**
     * Calcula a participação percentual desta linha no total geral.
     *
     * @param totalGeral soma de todas as linhas do relatório
     * @return percentual com 2 casas decimais (zero se o total for zero)
     */
    public BigDecimal calcularParticipacao(BigDecimal totalGeral) {
        if (totalGeral == null || totalGeral.signum() == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return valorFaturado.multiply(new BigDecimal("100"))
                .divide(totalGeral, 2, RoundingMode.HALF_UP);
    }
}
