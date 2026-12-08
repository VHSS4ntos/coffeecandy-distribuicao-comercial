package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.LinhaFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.TipoAgrupamento;
import br.edu.utfpr.coffeecandy.distribuicao.service.ClienteService;
import br.edu.utfpr.coffeecandy.distribuicao.service.FornecedorService;
import br.edu.utfpr.coffeecandy.distribuicao.service.PedidoService;
import br.edu.utfpr.coffeecandy.distribuicao.service.ProdutoService;
import br.edu.utfpr.coffeecandy.distribuicao.service.RelatorioService;
import br.edu.utfpr.coffeecandy.distribuicao.service.RepresentanteService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador responsável pelo relatório de faturamento e indicadores do painel inicial.
 *
 * @author Equipe CoffeeCandy
 */
public class RelatorioController {

    private final RelatorioService relatorioService;
    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final RepresentanteService representanteService;
    private final FornecedorService fornecedorService;
    private final ProdutoService produtoService;

    public RelatorioController() {
        this(new RelatorioService(), new PedidoService(), new ClienteService(),
                new RepresentanteService(), new FornecedorService(), new ProdutoService());
    }

    public RelatorioController(RelatorioService relatorioService, PedidoService pedidoService,
                               ClienteService clienteService, RepresentanteService representanteService,
                               FornecedorService fornecedorService, ProdutoService produtoService) {
        this.relatorioService = relatorioService;
        this.pedidoService = pedidoService;
        this.clienteService = clienteService;
        this.representanteService = representanteService;
        this.fornecedorService = fornecedorService;
        this.produtoService = produtoService;
    }

    public List<LinhaFaturamento> consultarFaturamento(LocalDate dataInicial, LocalDate dataFinal,
                                                       TipoAgrupamento agrupamento)
            throws NegocioException, PersistenciaException {
        return relatorioService.consultarFaturamento(dataInicial, dataFinal, agrupamento);
    }

    public BigDecimal calcularTotalGeral(List<LinhaFaturamento> linhas) {
        return relatorioService.calcularTotalGeral(linhas);
    }

    public BigDecimal calcularTotalComissoes(List<LinhaFaturamento> linhas) {
        return relatorioService.calcularTotalComissoes(linhas);
    }

    /**
     * Calcula os indicadores gerais, ranking de fornecedores e pedidos recentes
     * exibidos na tela inicial do sistema.
     *
     * @return resumo consolidado dos cadastros e pedidos
     * @throws PersistenciaException em caso de falha ao ler dados do banco
     */
    public ResumoSistema carregarResumoSistema() throws PersistenciaException {
        int clientesAtivos = clienteService.listarAtivos().size();
        int representantesAtivos = representanteService.listarAtivos().size();
        int fornecedoresAtivos = fornecedorService.listarAtivos().size();
        int produtosAtivos = produtoService.listarAtivos().size();

        List<Pedido> todosPedidos = pedidoService.listarTodos();
        int pedidosAbertos = 0;
        int pedidosFaturados = 0;
        BigDecimal valorEmAberto = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal faturamentoAcumulado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal comissoesAcumuladas = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Pedido p : todosPedidos) {
            if (p.getStatus() == StatusPedido.ABERTO) {
                pedidosAbertos++;
                valorEmAberto = valorEmAberto.add(p.calcularTotal());
            } else if (p.getStatus() == StatusPedido.FATURADO) {
                pedidosFaturados++;
                faturamentoAcumulado = faturamentoAcumulado.add(p.calcularTotal());
                comissoesAcumuladas = comissoesAcumuladas.add(p.calcularComissao());
            }
        }

        List<LinhaFaturamento> topFornecedores;
        try {
            topFornecedores = relatorioService.consultarFaturamento(
                    LocalDate.of(2000, 1, 1), LocalDate.now(), TipoAgrupamento.FORNECEDOR);
        } catch (NegocioException e) {
            topFornecedores = List.of();
        }

        List<Pedido> pedidosRecentes = todosPedidos.size() > 7
                ? todosPedidos.subList(0, 7)
                : todosPedidos;

        return new ResumoSistema(
                clientesAtivos, representantesAtivos, fornecedoresAtivos, produtosAtivos,
                pedidosAbertos, pedidosFaturados, valorEmAberto, faturamentoAcumulado,
                comissoesAcumuladas, topFornecedores, pedidosRecentes
        );
    }

    /**
     * DTO imutável com os números e listas exibidos no painel de boas-vindas.
     */
    public record ResumoSistema(
            int clientesAtivos,
            int representantesAtivos,
            int fornecedoresAtivos,
            int produtosAtivos,
            int pedidosAbertos,
            int pedidosFaturados,
            BigDecimal valorEmAberto,
            BigDecimal faturamentoAcumulado,
            BigDecimal comissoesAcumuladas,
            List<LinhaFaturamento> faturamentoPorFornecedor,
            List<Pedido> pedidosRecentes
    ) {
    }
}
