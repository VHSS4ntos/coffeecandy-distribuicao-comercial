package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.FiltroPedido;
import br.edu.utfpr.coffeecandy.distribuicao.service.ClienteService;
import br.edu.utfpr.coffeecandy.distribuicao.service.FornecedorService;
import br.edu.utfpr.coffeecandy.distribuicao.service.PedidoService;
import br.edu.utfpr.coffeecandy.distribuicao.service.ProdutoService;
import br.edu.utfpr.coffeecandy.distribuicao.service.RepresentanteService;
import br.edu.utfpr.coffeecandy.distribuicao.service.SetorService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Controlador responsável pelo gerenciamento e consulta de {@link Pedido}.
 *
 * @author Equipe CoffeeCandy
 */
public class PedidoController {

    private final PedidoService pedidoService;
    private final RepresentanteService representanteService;
    private final ClienteService clienteService;
    private final FornecedorService fornecedorService;
    private final ProdutoService produtoService;
    private final SetorService setorService;

    public PedidoController() {
        this(new PedidoService(), new RepresentanteService(), new ClienteService(),
                new FornecedorService(), new ProdutoService(), new SetorService());
    }

    public PedidoController(PedidoService pedidoService, RepresentanteService representanteService,
                            ClienteService clienteService, FornecedorService fornecedorService,
                            ProdutoService produtoService, SetorService setorService) {
        this.pedidoService = pedidoService;
        this.representanteService = representanteService;
        this.clienteService = clienteService;
        this.fornecedorService = fornecedorService;
        this.produtoService = produtoService;
        this.setorService = setorService;
    }

    public void salvar(Pedido pedido) throws NegocioException, PersistenciaException {
        pedidoService.salvar(pedido);
    }

    public Pedido faturar(Long pedidoId, LocalDate dataFaturamento)
            throws NegocioException, PersistenciaException {
        return pedidoService.faturar(pedidoId, dataFaturamento);
    }

    public Pedido cancelar(Long pedidoId) throws NegocioException, PersistenciaException {
        return pedidoService.cancelar(pedidoId);
    }

    public void excluir(Long pedidoId) throws NegocioException, PersistenciaException {
        pedidoService.excluir(pedidoId);
    }

    public Optional<Pedido> buscarPorId(Long id) throws PersistenciaException {
        return pedidoService.buscarPorId(id);
    }

    public List<Pedido> listarTodos() throws PersistenciaException {
        return pedidoService.listarTodos();
    }

    public List<Pedido> consultar(FiltroPedido filtro) throws NegocioException, PersistenciaException {
        return pedidoService.consultar(filtro);
    }

    public List<Representante> listarRepresentantesAtivos() throws PersistenciaException {
        return representanteService.listarAtivos();
    }

    public List<Representante> listarTodosRepresentantes() throws PersistenciaException {
        return representanteService.listarTodos();
    }

    public List<Cliente> listarClientesAtivosPorSetor(Long setorId) throws PersistenciaException {
        return clienteService.listarAtivosPorSetor(setorId);
    }

    public List<Cliente> listarTodosClientes() throws PersistenciaException {
        return clienteService.listarTodos();
    }

    public List<Fornecedor> listarFornecedoresAtivos() throws PersistenciaException {
        return fornecedorService.listarAtivos();
    }

    public List<Fornecedor> listarTodosFornecedores() throws PersistenciaException {
        return fornecedorService.listarTodos();
    }

    public List<Produto> listarProdutosAtivos() throws PersistenciaException {
        return produtoService.listarAtivos();
    }

    public List<Produto> listarProdutosAtivosPorFornecedor(Long fornecedorId) throws PersistenciaException {
        return produtoService.listarAtivosPorFornecedor(fornecedorId);
    }

    public List<Setor> listarTodosSetores() throws PersistenciaException {
        return setorService.listarTodos();
    }
}
