package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.ItemPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;
import br.edu.utfpr.coffeecandy.distribuicao.service.PedidoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Persistência JDBC de pedidos")
class PedidoJdbcDAOIntegrationTest {  // Roteiro Breno: integração com H2 em memória prova o rollback quando um item falha.

    private final PedidoJdbcDAO pedidoDAO = new PedidoJdbcDAO();

    @BeforeEach
    void prepararBanco() throws PersistenciaException {
        ConexaoBanco.configurarUrl("jdbc:h2:mem:pedido-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        InicializadorBanco.inicializar();
    }

    @AfterEach
    void restaurarBanco() {
        ConexaoBanco.restaurarUrlPadrao();
    }

    @Test
    @DisplayName("faz rollback do cabeçalho quando um item viola a unicidade")
    void inserirItensEmTransacao() throws Exception {
        Cliente cliente = new ClienteJdbcDAO().listarTodos().get(0);
        Representante representante = new RepresentanteJdbcDAO().listarTodos().get(0);
        Produto produto = new ProdutoJdbcDAO().listarTodos().get(0);

        List<ItemPedido> itensDuplicados = List.of(
                new ItemPedido(null, produto, 1, produto.getPrecoUnitario(), BigDecimal.ZERO),
                new ItemPedido(null, produto, 2, produto.getPrecoUnitario(), BigDecimal.ZERO)
        );
        Pedido pedido = new Pedido(null, cliente, representante, LocalDate.now(),
                null, StatusPedido.ABERTO, "teste de rollback", itensDuplicados);

        long antes = contarPedidos();

        assertThrows(PersistenciaException.class, () -> pedidoDAO.inserir(pedido));

        assertEquals(antes, contarPedidos(), "o cabeçalho não pode permanecer após a falha nos itens");
    }

    @Test
    @DisplayName("persiste e relê o percentual de comissão congelado no faturamento")
    void persisteSnapshotDeComissao() throws Exception {
        Cliente cliente = new ClienteJdbcDAO().listarTodos().get(0);
        Representante representante = new RepresentanteJdbcDAO().listarTodos().get(0);
        Produto produto = new ProdutoJdbcDAO().listarTodos().get(0);
        alterarComissaoDoRepresentante(representante.getId(), new BigDecimal("6.50"));
        representante.setPercentualComissao(new BigDecimal("6.50"));

        Pedido pedido = new Pedido(null, cliente, representante, LocalDate.now().minusDays(1),
                null, StatusPedido.ABERTO, null,
                List.of(new ItemPedido(null, produto, 2, produto.getPrecoUnitario(), BigDecimal.ZERO)));
        pedidoDAO.inserir(pedido);
        assertNotNull(pedido.getId());

        Pedido faturado = new PedidoService(pedidoDAO).faturar(pedido.getId(), LocalDate.now());
        assertEquals(StatusPedido.FATURADO, faturado.getStatus());
        assertEquals(new BigDecimal("6.50"), faturado.getPercentualComissao());

        Pedido relido = pedidoDAO.buscarPorId(pedido.getId()).orElseThrow();
        assertEquals(StatusPedido.FATURADO, relido.getStatus());
        assertEquals(0, new BigDecimal("6.50").compareTo(relido.getPercentualComissao()));

        BigDecimal comissaoOriginal = relido.calcularComissao();
        alterarComissaoDoRepresentante(relido.getRepresentante().getId(), new BigDecimal("99.00"));

        Pedido aposAlteracao = pedidoDAO.buscarPorId(pedido.getId()).orElseThrow();
        assertEquals(0, comissaoOriginal.compareTo(aposAlteracao.calcularComissao()));
    }

    private long contarPedidos() throws Exception {
        try (Connection con = ConexaoBanco.obterConexao();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM pedido")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private void alterarComissaoDoRepresentante(Long id, BigDecimal percentual) throws Exception {
        try (Connection con = ConexaoBanco.obterConexao();
             var ps = con.prepareStatement("UPDATE representante SET percentual_comissao = ? WHERE id = ?")) {
            ps.setBigDecimal(1, percentual);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }
}
