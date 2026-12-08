package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.CadastroDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.EntidadeCadastral;

import java.util.List;
import java.util.Optional;

/**
 * Serviço abstrato genérico para os cadastros básicos do sistema.
 *
 * <p>Aplica o padrão <i>Template Method</i>: concentra o fluxo comum de gravação,
 * pesquisa, inativação e bloqueio de exclusão física quando há vínculos, delegando
 * às subclasses a validação específica de cada entidade.</p>
 *
 * @param <T> tipo da entidade cadastral
 * @author Equipe CoffeeCandy
 */
public abstract class CadastroService<T extends EntidadeCadastral> {

    private final CadastroDAO<T> dao;
    private final String nomeEntidade;

    /**
     * Cria o serviço associado a um DAO cadastral.
     *
     * @param dao          repositório da entidade
     * @param nomeEntidade nome legível da entidade (no singular, em minúsculas)
     */
    protected CadastroService(CadastroDAO<T> dao, String nomeEntidade) {
        this.dao = dao;
        this.nomeEntidade = nomeEntidade;
    }

    /**
     * Valida e grava (insere ou atualiza) a entidade no banco de dados.
     *
     * @param entidade entidade a salvar
     * @throws NegocioException      se alguma regra de negócio ou validação for violada
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public void salvar(T entidade) throws NegocioException, PersistenciaException {  // Roteiro Breno: Template Method — salvar() define o esqueleto (validar, inserir/atualizar, DAO).
        if (entidade == null) {
            throw new NegocioException("Dados inválidos para salvar " + nomeEntidade + ".");
        }
        validar(entidade);
        if (entidade.isNova()) {
            dao.inserir(entidade);
        } else {
            dao.atualizar(entidade);
        }
    }

    /**
     * Exclui fisicamente um cadastro caso ele não possua vínculos no histórico.
     *
     * @param id identificador do registro
     * @throws NegocioException      se o registro possuir vínculos que impeçam a exclusão
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public void excluir(Long id) throws NegocioException, PersistenciaException {  // Roteiro Breno: excluir() bloqueia exclusão física quando há vínculos.
        if (id == null) {
            throw new NegocioException("Selecione um " + nomeEntidade + " para excluir.");
        }
        if (dao.possuiVinculos(id)) {  // Roteiro Victor/Breno: integridade referencial — vínculos exigem inativação.
            throw new NegocioException("Não é possível excluir este " + nomeEntidade
                    + " porque ele já possui vínculos no sistema. "
                    + "Utilize a opção de inativar para preservar o histórico comercial.");
        }
        dao.excluir(id);
    }

    /**
     * Ativa ou inativa um cadastro.
     *
     * @param id    identificador do cadastro
     * @param ativo novo estado
     * @throws NegocioException      se o identificador não for informado
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public void alterarAtivo(Long id, boolean ativo) throws NegocioException, PersistenciaException {  // Roteiro Victor: reativar/inativar preserva o histórico em vez de apagar.
        if (id == null) {
            throw new NegocioException("Selecione um " + nomeEntidade + ".");
        }
        dao.alterarAtivo(id, ativo);
    }

    /**
     * Verifica se o registro possui vínculos em outras tabelas.
     *
     * @param id identificador do registro
     * @return {@code true} se houver vínculos
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public boolean possuiVinculos(Long id) throws PersistenciaException {
        return id != null && dao.possuiVinculos(id);
    }

    /**
     * Busca um cadastro pelo seu identificador.
     *
     * @param id identificador do registro
     * @return entidade encontrada, se existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public Optional<T> buscarPorId(Long id) throws PersistenciaException {
        return id == null ? Optional.empty() : dao.buscarPorId(id);
    }

    /**
     * Lista todos os registros cadastrados (ativos e inativos).
     *
     * @return lista completa
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<T> listarTodos() throws PersistenciaException {
        return dao.listarTodos();
    }

    /**
     * Lista apenas os registros ativos.
     *
     * @return lista de ativos
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<T> listarAtivos() throws PersistenciaException {
        return dao.listarAtivos();
    }

    /**
     * Pesquisa registros pelo termo informado.
     *
     * @param termo filtro textual
     * @return registros correspondentes
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<T> pesquisar(String termo) throws PersistenciaException {
        return dao.pesquisar(termo);
    }

    /**
     * Executa as validações específicas da entidade antes de inserir ou atualizar.
     *
     * @param entidade entidade a validar (seus campos textuais podem ser normalizados)
     * @throws NegocioException      em caso de violação de validação ou regra de negócio
     * @throws PersistenciaException em caso de falha ao consultar unicidade no banco
     */
    protected abstract void validar(T entidade) throws NegocioException, PersistenciaException;  // Roteiro Breno: subclasses implementam apenas validar(T).
}
