package br.edu.utfpr.coffeecandy.distribuicao.dao;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.EntidadeCadastral;

import java.util.List;

/**
 * Contrato de acesso a dados para os cadastros básicos (setor, representante,
 * cliente, fornecedor e produto).
 *
 * <p>Além do CRUD, oferece pesquisa textual, listagem dos registros ativos e
 * suporte à inativação de cadastros que possuem vínculos.</p>
 *
 * @param <T> tipo do cadastro
 * @author Equipe CoffeeCandy
 */
public interface CadastroDAO<T extends EntidadeCadastral> extends GenericDAO<T> {  // Roteiro Victor: acrescenta ativos, pesquisa, alteração de ativo e verificação de vínculos.

    /**
     * Lista apenas os cadastros ativos, que podem ser usados em novos pedidos.
     *
     * @return cadastros ativos
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<T> listarAtivos() throws PersistenciaException;

    /**
     * Pesquisa cadastros cujo nome, código ou documento contenha o termo informado
     * (sem diferenciar maiúsculas e minúsculas).
     *
     * @param termo texto a procurar; vazio retorna todos
     * @return cadastros encontrados
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    List<T> pesquisar(String termo) throws PersistenciaException;

    /**
     * Ativa ou inativa um cadastro.
     *
     * @param id    identificador do cadastro
     * @param ativo novo estado
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    void alterarAtivo(Long id, boolean ativo) throws PersistenciaException;

    /**
     * Verifica se o cadastro é referenciado por outros registros (por exemplo,
     * um produto que já aparece em pedidos), o que impede a exclusão física.
     *
     * @param id identificador do cadastro
     * @return {@code true} se houver vínculos
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    boolean possuiVinculos(Long id) throws PersistenciaException;
}
