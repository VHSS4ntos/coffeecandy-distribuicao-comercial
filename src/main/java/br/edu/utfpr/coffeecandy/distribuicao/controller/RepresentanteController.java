package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.service.RepresentanteService;
import br.edu.utfpr.coffeecandy.distribuicao.service.SetorService;

import java.util.List;

/**
 * Controlador da tela de cadastro de {@link Representante}.
 *
 * @author Equipe CoffeeCandy
 */
public class RepresentanteController extends CadastroController<Representante> {

    private final RepresentanteService representanteService;
    private final SetorService setorService;

    public RepresentanteController() {
        this(new RepresentanteService(), new SetorService());
    }

    public RepresentanteController(RepresentanteService representanteService, SetorService setorService) {
        super(representanteService);
        this.representanteService = representanteService;
        this.setorService = setorService;
    }

    public List<Setor> listarSetoresAtivos() throws PersistenciaException {
        return setorService.listarAtivos();
    }

    public List<Representante> listarAtivosPorSetor(Long setorId) throws PersistenciaException {
        return representanteService.listarAtivosPorSetor(setorId);
    }
}
