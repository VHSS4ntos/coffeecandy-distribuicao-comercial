package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.service.ClienteService;
import br.edu.utfpr.coffeecandy.distribuicao.service.SetorService;

import java.util.List;

/**
 * Controlador da tela de cadastro de {@link Cliente}.
 *
 * @author Equipe CoffeeCandy
 */
public class ClienteController extends CadastroController<Cliente> {

    private final ClienteService clienteService;
    private final SetorService setorService;

    public ClienteController() {
        this(new ClienteService(), new SetorService());
    }

    public ClienteController(ClienteService clienteService, SetorService setorService) {
        super(clienteService);
        this.clienteService = clienteService;
        this.setorService = setorService;
    }

    public List<Setor> listarSetoresAtivos() throws PersistenciaException {
        return setorService.listarAtivos();
    }

    public List<Cliente> listarAtivosPorSetor(Long setorId) throws PersistenciaException {
        return clienteService.listarAtivosPorSetor(setorId);
    }
}
