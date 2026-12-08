package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.RelatorioDAO;
import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.RelatorioJdbcDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.LinhaFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.TipoAgrupamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Serviço responsável pelas consultas gerenciais e relatórios de faturamento.
 *
 * @author Equipe CoffeeCandy
 */
public class RelatorioService {

    private final RelatorioDAO relatorioDAO;

    /** Cria o serviço com a implementação JDBC padrão. */
    public RelatorioService() {
        this(new RelatorioJdbcDAO());
    }

    /**
     * Cria o serviço injetando o repositório desejado.
     *
     * @param relatorioDAO implementação de {@link RelatorioDAO}
     */
    public RelatorioService(RelatorioDAO relatorioDAO) {
        this.relatorioDAO = relatorioDAO;
    }

    /**
     * Consulta o faturamento consolidado no período pelo agrupamento escolhido.
     *
     * @param dataInicial início do período de faturamento (inclusive)
     * @param dataFinal   fim do período de faturamento (inclusive)
     * @param agrupamento critério de agrupamento
     * @return linhas ordenadas do maior para o menor valor faturado
     * @throws NegocioException      se os parâmetros forem inválidos
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<LinhaFaturamento> consultarFaturamento(LocalDate dataInicial, LocalDate dataFinal,
                                                       TipoAgrupamento agrupamento)
            throws NegocioException, PersistenciaException {
        if (dataInicial == null) {
            throw new ValidacaoException("dataInicial", "Informe a data inicial do período.");
        }
        if (dataFinal == null) {
            throw new ValidacaoException("dataFinal", "Informe a data final do período.");
        }
        if (dataFinal.isBefore(dataInicial)) {
            throw new ValidacaoException("dataFinal",
                    "A data final não pode ser anterior à data inicial.");
        }
        if (agrupamento == null) {
            throw new ValidacaoException("agrupamento", "Selecione o critério de agrupamento.");
        }
        return relatorioDAO.consultarFaturamento(dataInicial, dataFinal, agrupamento);
    }

    /**
     * Calcula o valor total geral faturado somando todas as linhas do relatório.
     *
     * @param linhas linhas retornadas pela consulta
     * @return soma total com 2 casas decimais
     */
    public BigDecimal calcularTotalGeral(List<LinhaFaturamento> linhas) {
        if (linhas == null || linhas.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return linhas.stream()
                .map(LinhaFaturamento::getValorFaturado)
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
    }

    /**
     * Calcula o total de comissões das linhas do relatório (quando agrupado por representante).
     *
     * @param linhas linhas retornadas pela consulta
     * @return soma das comissões com 2 casas decimais
     */
    public BigDecimal calcularTotalComissoes(List<LinhaFaturamento> linhas) {
        if (linhas == null || linhas.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return linhas.stream()
                .map(l -> l.getComissao() == null ? BigDecimal.ZERO : l.getComissao())
                .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
    }
}
