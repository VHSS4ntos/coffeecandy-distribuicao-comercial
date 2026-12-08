package br.edu.utfpr.coffeecandy.distribuicao.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Representante comercial: pessoa que vende os produtos dos fornecedores aos
 * clientes do seu setor e recebe comissão sobre o que é faturado.
 *
 * @author Equipe CoffeeCandy
 */
public class Representante extends Pessoa {

    /** Escala (casas decimais) usada nos valores monetários. */
    private static final int ESCALA_MOEDA = 2;
    private static final BigDecimal CEM = new BigDecimal("100");

    private Setor setor;
    /** Percentual de comissão sobre o valor faturado (ex.: 5.00 = 5%). */
    private BigDecimal percentualComissao = BigDecimal.ZERO;
    private LocalDate dataAdmissao;

    public Setor getSetor() {
        return setor;
    }

    public void setSetor(Setor setor) {
        this.setor = setor;
    }

    public BigDecimal getPercentualComissao() {
        return percentualComissao;
    }

    public void setPercentualComissao(BigDecimal percentualComissao) {
        this.percentualComissao = percentualComissao;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public void setDataAdmissao(LocalDate dataAdmissao) {
        this.dataAdmissao = dataAdmissao;
    }

    /**
     * Calcula a comissão do representante sobre um valor faturado.
     *
     * @param valorFaturado valor sobre o qual incide a comissão
     * @return valor da comissão, arredondado para 2 casas decimais
     */
    public BigDecimal calcularComissao(BigDecimal valorFaturado) {
        if (valorFaturado == null || percentualComissao == null) {
            return BigDecimal.ZERO.setScale(ESCALA_MOEDA);
        }
        return valorFaturado.multiply(percentualComissao)
                .divide(CEM, ESCALA_MOEDA, RoundingMode.HALF_UP);
    }

    /**
     * Verifica se o representante pode atender o cliente informado, ou seja,
     * se ambos pertencem ao mesmo setor.
     *
     * @param cliente cliente a verificar
     * @return {@code true} se o cliente é do mesmo setor do representante
     */
    public boolean atendeCliente(Cliente cliente) {
        return cliente != null && setor != null && setor.equals(cliente.getSetor());
    }
}
