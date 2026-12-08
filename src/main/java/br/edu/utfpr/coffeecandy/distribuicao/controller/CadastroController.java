package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.EntidadeCadastral;
import br.edu.utfpr.coffeecandy.distribuicao.service.CadastroService;

import java.util.List;
import java.util.Optional;

/**
 * Controlador abstrato genérico para operações de manutenção dos cadastros básicos.
 *
 * @param <T> tipo da entidade cadastral
 * @author Equipe CoffeeCandy
 */
public abstract class CadastroController<T extends EntidadeCadastral> {

    private final CadastroService<T> service;

    /**
     * Cria o controlador associado ao serviço da entidade.
     *
     * @param service serviço de negócio correspondente
     */
    protected CadastroController(CadastroService<T> service) {
        this.service = service;
    }

    public void salvar(T entidade) throws NegocioException, PersistenciaException {
        service.salvar(entidade);
    }

    public void excluir(Long id) throws NegocioException, PersistenciaException {
        service.excluir(id);
    }

    public void alterarAtivo(Long id, boolean ativo) throws NegocioException, PersistenciaException {
        service.alterarAtivo(id, ativo);
    }

    public boolean possuiVinculos(Long id) throws PersistenciaException {
        return service.possuiVinculos(id);
    }

    public Optional<T> buscarPorId(Long id) throws PersistenciaException {
        return service.buscarPorId(id);
    }

    public List<T> listarTodos() throws PersistenciaException {
        return service.listarTodos();
    }

    public List<T> listarAtivos() throws PersistenciaException {
        return service.listarAtivos();
    }

    public List<T> pesquisar(String termo) throws PersistenciaException {
        return service.pesquisar(termo);
    }
}
