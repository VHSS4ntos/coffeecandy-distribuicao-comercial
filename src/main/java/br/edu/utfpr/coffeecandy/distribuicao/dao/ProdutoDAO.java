package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso a dados de {@link Produto}.
 *
 * @author Equipe CoffeeCandy
 */
public interface ProdutoDAO extends CadastroDAO<Produto> {

    /**
     * Busca um produto pelo código (sem diferenciar maiúsculas e minúsculas).
     *
     * @param codigo código do produto
     * @return o produto encontrado, se existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    Optional<Produto> buscarPorCodigo(String codigo) throws PersistenciaException;

    /**
     * Lista os produtos ativos de um fornecedor.
     *
     * @param fornecedorId identificador do fornecedor
     * @return produtos ativos do fornecedor
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<Produto> listarAtivosPorFornecedor(Long fornecedorId) throws PersistenciaException;
}
