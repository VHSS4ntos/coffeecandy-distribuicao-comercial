package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso a dados de {@link Representante}.
 *
 * @author Equipe CoffeeCandy
 */
public interface RepresentanteDAO extends CadastroDAO<Representante> {

    /**
     * Busca um representante pelo CPF.
     *
     * @param cpf CPF somente com dígitos
     * @return o representante encontrado, se existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    Optional<Representante> buscarPorCpf(String cpf) throws PersistenciaException;

    /**
     * Lista os representantes ativos de um setor.
     *
     * @param setorId identificador do setor
     * @return representantes ativos do setor
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<Representante> listarAtivosPorSetor(Long setorId) throws PersistenciaException;
}
