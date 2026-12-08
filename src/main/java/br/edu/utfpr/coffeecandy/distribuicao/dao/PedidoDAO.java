package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.FiltroPedido;

import java.util.List;

/**
 * Contrato de acesso a dados de {@link Pedido} e seus itens.
 *
 * <p>As operações de inserção e atualização gravam o pedido e os itens em uma
 * única transação.</p>
 *
 * @author Equipe CoffeeCandy
 */
public interface PedidoDAO extends GenericDAO<Pedido> {

    /**
     * Consulta pedidos de acordo com os critérios do filtro.
     *
     * @param filtro critérios da consulta (campos nulos são ignorados)
     * @return pedidos encontrados, do mais recente para o mais antigo
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<Pedido> consultar(FiltroPedido filtro) throws PersistenciaException;

    /**
     * Grava apenas o status e a data de faturamento do pedido.
     *
     * @param pedido pedido com o novo status
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    void atualizarStatus(Pedido pedido) throws PersistenciaException;
}
