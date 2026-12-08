package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.service.FornecedorService;
import br.edu.utfpr.coffeecandy.distribuicao.service.ProdutoService;

import java.util.List;

/**
 * Controlador da tela de cadastro de {@link Produto}.
 *
 * @author Equipe CoffeeCandy
 */
public class ProdutoController extends CadastroController<Produto> {

    private final ProdutoService produtoService;
    private final FornecedorService fornecedorService;

    public ProdutoController() {
        this(new ProdutoService(), new FornecedorService());
    }

    public ProdutoController(ProdutoService produtoService, FornecedorService fornecedorService) {
        super(produtoService);
        this.produtoService = produtoService;
        this.fornecedorService = fornecedorService;
    }

    public List<Fornecedor> listarFornecedoresAtivos() throws PersistenciaException {
        return fornecedorService.listarAtivos();
    }

    public List<Produto> listarAtivosPorFornecedor(Long fornecedorId) throws PersistenciaException {
        return produtoService.listarAtivosPorFornecedor(fornecedorId);
    }
}
