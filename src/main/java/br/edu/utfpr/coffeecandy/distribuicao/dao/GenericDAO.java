package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Entidade;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acesso a dados (padrão DAO) com as operações básicas
 * de CRUD, comuns a todas as entidades.
 *
 * <p>As implementações concretas ficam no pacote {@code dao.jdbc}. As camadas
 * superiores dependem apenas desta interface, e não da tecnologia de
 * persistência.</p>
 *
 * @param <T> tipo da entidade gerenciada
 * @author Equipe CoffeeCandy
 */
public interface GenericDAO<T extends Entidade> {  // Roteiro Victor: contrato genérico — o serviço depende da interface, não do JDBC.

    /**
     * Insere uma nova entidade no banco e preenche o identificador gerado.
     *
     * @param entidade entidade a inserir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    void inserir(T entidade) throws PersistenciaException;

    /**
     * Atualiza os dados de uma entidade existente.
     *
     * @param entidade entidade com os dados alterados (deve possuir id)
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    void atualizar(T entidade) throws PersistenciaException;

    /**
     * Exclui fisicamente o registro com o identificador informado.
     *
     * @param id identificador do registro
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    void excluir(Long id) throws PersistenciaException;

    /**
     * Busca uma entidade pelo identificador.
     *
     * @param id identificador do registro
     * @return a entidade encontrada, ou {@link Optional#empty()} se não existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    Optional<T> buscarPorId(Long id) throws PersistenciaException;

    /**
     * Lista todas as entidades cadastradas.
     *
     * @return lista de entidades (vazia se não houver registros)
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<T> listarTodos() throws PersistenciaException;
}
