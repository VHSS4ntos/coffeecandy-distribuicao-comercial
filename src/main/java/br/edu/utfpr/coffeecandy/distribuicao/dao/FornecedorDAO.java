package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;

import java.util.Optional;

/**
 * Contrato de acesso a dados de {@link Fornecedor}.
 *
 * @author Equipe CoffeeCandy
 */
public interface FornecedorDAO extends CadastroDAO<Fornecedor> {

    /**
     * Busca um fornecedor pelo CNPJ.
     *
     * @param cnpj CNPJ somente com dígitos
     * @return o fornecedor encontrado, se existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    Optional<Fornecedor> buscarPorCnpj(String cnpj) throws PersistenciaException;
}
