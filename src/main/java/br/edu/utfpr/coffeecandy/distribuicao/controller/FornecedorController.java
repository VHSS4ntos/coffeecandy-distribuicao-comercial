package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.service.FornecedorService;

/**
 * Controlador da tela de cadastro de {@link Fornecedor}.
 *
 * @author Equipe CoffeeCandy
 */
public class FornecedorController extends CadastroController<Fornecedor> {

    public FornecedorController() {
        this(new FornecedorService());
    }

    public FornecedorController(FornecedorService fornecedorService) {
        super(fornecedorService);
    }
}
