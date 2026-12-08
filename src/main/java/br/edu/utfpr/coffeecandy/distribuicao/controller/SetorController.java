package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.service.SetorService;

/**
 * Controlador da tela de cadastro de {@link Setor}.
 *
 * @author Equipe CoffeeCandy
 */
public class SetorController extends CadastroController<Setor> {

    public SetorController() {
        this(new SetorService());
    }

    public SetorController(SetorService setorService) {
        super(setorService);
    }
}
