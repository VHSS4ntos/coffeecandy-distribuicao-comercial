package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.PedidoDAO;
import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.PedidoJdbcDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.FiltroPedido;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Regras de negócio para o ciclo de vida de {@link Pedido}: lançamento,
 * alteração, faturamento, cancelamento, exclusão e consulta filtrada.
 *
 * @author Equipe CoffeeCandy
 */
public class PedidoService {

    private final PedidoDAO pedidoDAO;

    /** Cria o serviço com a implementação JDBC padrão. */
    public PedidoService() {
        this(new PedidoJdbcDAO());
    }

    /**
     * Cria o serviço injetando o repositório desejado.
     *
     * @param pedidoDAO implementação de {@link PedidoDAO}
     */
    public PedidoService(PedidoDAO pedidoDAO) {
        this.pedidoDAO = pedidoDAO;
    }

    /**
     * Valida e grava um pedido em aberto (inserção ou alteração).
     *
     * @param pedido pedido a salvar
     * @throws NegocioException      se alguma regra de negócio ou validação for violada
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public void salvar(Pedido pedido) throws NegocioException, PersistenciaException {
        if (pedido == null) {
            throw new NegocioException("Dados do pedido não informados.");
        }

        if (!pedido.isNova()) {
            Pedido atualNoBanco = buscarPorIdObrigatorio(pedido.getId());
            if (!atualNoBanco.isAlteravel()) {
                throw new NegocioException("O pedido nº " + pedido.getId() + " está "
                        + atualNoBanco.getStatus().getDescricao().toLowerCase()
                        + " e não pode mais ser alterado.");
            }
        }

        Representante rep = pedido.getRepresentante();
        if (rep == null || rep.getId() == null) {
            throw new ValidacaoException("representante", "Selecione o representante do pedido.");
        }
        Cliente cli = pedido.getCliente();
        if (cli == null || cli.getId() == null) {
            throw new ValidacaoException("cliente", "Selecione o cliente do pedido.");
        }

        if (pedido.isNova()) {
            if (!rep.isAtivo()) {
                throw new NegocioException("O representante selecionado está inativo.");
            }
            if (!cli.isAtivo()) {
                throw new NegocioException("O cliente selecionado está inativo.");
            }
        }

        if (!rep.atendeCliente(cli)) {  // Roteiro Breno: breakpoint PedidoService:81 — regra de setor representante x cliente.
            String setorRep = rep.getSetor() != null ? rep.getSetor().getNome() : "não informado";
            String setorCli = cli.getSetor() != null ? cli.getSetor().getNome() : "não informado";
            throw new NegocioException("O representante \"" + rep.getNome()
                    + "\" atende o setor \"" + setorRep
                    + "\" e não pode realizar vendas para clientes do setor \"" + setorCli + "\".");
        }

        if (pedido.getDataPedido() == null) {
            throw new ValidacaoException("dataPedido", "Informe a data do pedido.");
        }
        if (pedido.getDataPedido().isAfter(LocalDate.now())) {
            throw new ValidacaoException("dataPedido", "A data do pedido não pode ser futura.");
        }

        pedido.setObservacoes(ValidadorCampos.opcional(
                pedido.getObservacoes(), "observacoes", "Observações", 500));
  // Roteiro Breno: pedido vazio é bloqueado no serviço, não apenas na tela.
        if (pedido.getItens().isEmpty()) {
            throw new NegocioException("Adicione ao menos um item ao pedido antes de salvar.");
        }

        if (pedido.isNova()) {
            pedidoDAO.inserir(pedido);
        } else {
            pedidoDAO.atualizar(pedido);
        }
    }

    /**
     * Fatura um pedido em aberto na data informada.
     *
     * @param pedidoId        identificador do pedido
     * @param dataFaturamento data do faturamento
     * @return pedido faturado atualizado
     * @throws NegocioException      se o pedido não puder ser faturado ou a data for inválida
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public Pedido faturar(Long pedidoId, LocalDate dataFaturamento)
            throws NegocioException, PersistenciaException {
        Pedido pedido = buscarPorIdObrigatorio(pedidoId);
        pedido.faturar(dataFaturamento);
        pedidoDAO.atualizarStatus(pedido);
        return pedido;
    }

    /**
     * Cancela um pedido que esteja em aberto.
     *
     * @param pedidoId identificador do pedido
     * @return pedido cancelado
     * @throws NegocioException      se o pedido não estiver em aberto
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public Pedido cancelar(Long pedidoId) throws NegocioException, PersistenciaException {
        Pedido pedido = buscarPorIdObrigatorio(pedidoId);
        pedido.cancelar();
        pedidoDAO.atualizarStatus(pedido);
        return pedido;
    }

    /**
     * Exclui fisicamente um pedido caso ele não esteja faturado.
     *
     * @param pedidoId identificador do pedido
     * @throws NegocioException      se o pedido já estiver faturado
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public void excluir(Long pedidoId) throws NegocioException, PersistenciaException {
        Pedido pedido = buscarPorIdObrigatorio(pedidoId);
        if (pedido.getStatus() == StatusPedido.FATURADO) {
            throw new NegocioException(
                    "Pedidos já faturados não podem ser excluídos para preservar o histórico comercial.");
        }
        pedidoDAO.excluir(pedidoId);
    }

    /**
     * Busca um pedido pelo identificador.
     *
     * @param id número do pedido
     * @return pedido encontrado, se existir
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public Optional<Pedido> buscarPorId(Long id) throws PersistenciaException {
        return id == null ? Optional.empty() : pedidoDAO.buscarPorId(id);
    }

    /**
     * Lista todos os pedidos cadastrados.
     *
     * @return lista de pedidos
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<Pedido> listarTodos() throws PersistenciaException {
        return pedidoDAO.listarTodos();
    }

    /**
     * Consulta pedidos com base nos critérios informados no filtro.
     *
     * @param filtro critérios opcionais de pesquisa
     * @return pedidos encontrados
     * @throws NegocioException      se o intervalo de datas for inválido
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<Pedido> consultar(FiltroPedido filtro) throws NegocioException, PersistenciaException {
        if (filtro != null && filtro.getDataInicial() != null && filtro.getDataFinal() != null
                && filtro.getDataFinal().isBefore(filtro.getDataInicial())) {
            throw new ValidacaoException("dataFinal",
                    "A data final do filtro não pode ser anterior à data inicial.");
        }
        return pedidoDAO.consultar(filtro);
    }

    private Pedido buscarPorIdObrigatorio(Long id) throws NegocioException, PersistenciaException {
        if (id == null) {
            throw new NegocioException("Selecione um pedido.");
        }
        return pedidoDAO.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Pedido nº " + id + " não encontrado."));
    }
}
