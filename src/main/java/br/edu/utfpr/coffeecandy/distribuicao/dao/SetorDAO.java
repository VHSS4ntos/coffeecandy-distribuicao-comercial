package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;

import java.util.Optional;

/**
 * Contrato de acesso a dados de {@link Setor}.
 *
 * @author Equipe CoffeeCandy
 */
public interface SetorDAO extends CadastroDAO<Setor> {

    /**
     * Busca um setor pelo nome exato (sem diferenciar maiúsculas e minúsculas).
     *
     * @param nome nome do setor
     * @return o setor encontrado, se existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    Optional<Setor> buscarPorNome(String nome) throws PersistenciaException;
}
