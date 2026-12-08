package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.LinhaFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.TipoAgrupamento;
import br.edu.utfpr.coffeecandy.distribuicao.service.PedidoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("Comissões históricas com dados de exemplo")
class ComissaoHistoricaIntegrationTest {  // Roteiro Breno: altera representantes para 99% e comprova que o histórico não muda.

    private final PedidoService pedidoService = new PedidoService();
    private final RelatorioJdbcDAO relatorioDAO = new RelatorioJdbcDAO();

    @BeforeEach
    void prepararBanco() throws Exception {
        ConexaoBanco.configurarUrl("jdbc:h2:mem:comissao-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        InicializadorBanco.inicializar();
    }

    @AfterEach
    void restaurarBanco() {
        ConexaoBanco.restaurarUrlPadrao();
    }

    @Test
    @DisplayName("todo pedido faturado possui percentual registrado")
    void todoFaturadoPossuiSnapshot() throws Exception {
        List<Pedido> faturados = pedidoService.listarTodos().stream()
                .filter(p -> p.getStatus() == StatusPedido.FATURADO)
                .toList();

        assertEquals(7, faturados.size(), "os dados de exemplo têm 7 pedidos faturados");
        for (Pedido pedido : faturados) {
            assertNotNull(pedido.getPercentualComissao(), "pedido " + pedido.getId());
        }
    }

    @Test
    @DisplayName("alterar o percentual do representante não muda comissões já faturadas")
    void alteracaoDoCadastroNaoMudaHistorico() throws Exception {
        BigDecimal antes = somarComissoesFaturadas();

        try (Connection con = ConexaoBanco.obterConexao(); Statement st = con.createStatement()) {
            st.executeUpdate("UPDATE representante SET percentual_comissao = 99.00");
        }

        assertEquals(0, antes.compareTo(somarComissoesFaturadas()));
    }

    @Test
    @DisplayName("relatório por representante soma as comissões congeladas de cada pedido")
    void relatorioUsaSnapshotDosPedidos() throws Exception {
        BigDecimal somaModelo = somarComissoesFaturadas();

        List<LinhaFaturamento> linhas = relatorioDAO.consultarFaturamento(
                LocalDate.of(2000, 1, 1), LocalDate.now(), TipoAgrupamento.REPRESENTANTE);

        BigDecimal somaRelatorio = linhas.stream()
                .map(LinhaFaturamento::getComissao)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(0, somaModelo.compareTo(somaRelatorio),
                "relatório deve refletir o mesmo total do modelo: " + somaRelatorio);
        assertEquals(0, somarValoresFaturados().compareTo(somarValoresDoRelatorio(linhas)));
    }

    private BigDecimal somarComissoesFaturadas() throws Exception {
        return pedidoService.listarTodos().stream()
                .filter(p -> p.getStatus() == StatusPedido.FATURADO)
                .map(Pedido::calcularComissao)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal somarValoresFaturados() throws Exception {
        return pedidoService.listarTodos().stream()
                .filter(p -> p.getStatus() == StatusPedido.FATURADO)
                .map(Pedido::calcularTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal somarValoresDoRelatorio(List<LinhaFaturamento> linhas) {
        return linhas.stream()
                .map(LinhaFaturamento::getValorFaturado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
