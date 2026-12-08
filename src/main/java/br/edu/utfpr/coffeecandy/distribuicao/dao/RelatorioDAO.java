package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.LinhaFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.TipoAgrupamento;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato das consultas de faturamento.
 *
 * <p>Somente pedidos com status FATURADO são considerados, filtrados pela
 * <b>data de faturamento</b>. Os valores são calculados a partir dos itens.</p>
 *
 * @author Equipe CoffeeCandy
 */
public interface RelatorioDAO {

    /**
     * Calcula o faturamento do período, agrupado pelo critério informado.
     *
     * @param dataInicial início do período (inclusive)
     * @param dataFinal   fim do período (inclusive)
     * @param agrupamento critério de agrupamento
     * @return linhas do relatório, da maior para a menor em valor
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<LinhaFaturamento> consultarFaturamento(LocalDate dataInicial, LocalDate dataFinal,
                                                TipoAgrupamento agrupamento) throws PersistenciaException;
}
