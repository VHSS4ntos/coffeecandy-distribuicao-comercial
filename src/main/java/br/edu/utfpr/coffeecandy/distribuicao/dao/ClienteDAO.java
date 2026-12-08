package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acesso a dados de {@link Cliente}.
 *
 * @author Equipe CoffeeCandy
 */
public interface ClienteDAO extends CadastroDAO<Cliente> {

    /**
     * Busca um cliente pelo CPF.
     *
     * @param cpf CPF somente com dígitos
     * @return o cliente encontrado, se existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    Optional<Cliente> buscarPorCpf(String cpf) throws PersistenciaException;

    /**
     * Lista os clientes ativos de um setor. Usado no lançamento de pedidos,
     * já que o representante só atende clientes do seu setor.
     *
     * @param setorId identificador do setor
     * @return clientes ativos do setor
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<Cliente> listarAtivosPorSetor(Long setorId) throws PersistenciaException;
}
