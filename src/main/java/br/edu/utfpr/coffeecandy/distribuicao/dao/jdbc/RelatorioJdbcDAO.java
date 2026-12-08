package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.dao.RelatorioDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.LinhaFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.TipoAgrupamento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementação JDBC de {@link RelatorioDAO}.
 *
 * <p>Considera exclusivamente pedidos com status {@code FATURADO} filtrados pela
 * data de faturamento, calculando os valores a partir dos itens.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class RelatorioJdbcDAO implements RelatorioDAO {

    private static final String SQL_POR_FORNECEDOR = """
            SELECT f.nome_fantasia AS descricao,
                   COUNT(DISTINCT p.id) AS qtd_pedidos,
                   SUM(ROUND(ip.preco_unitario * ip.quantidade * (100 - ip.percentual_desconto) / 100, 2)) AS valor_faturado
            FROM pedido p
            INNER JOIN item_pedido ip ON ip.pedido_id = p.id
            INNER JOIN produto pr ON pr.id = ip.produto_id
            INNER JOIN fornecedor f ON f.id = pr.fornecedor_id
            WHERE p.status = 'FATURADO'
              AND p.data_faturamento BETWEEN ? AND ?
            GROUP BY f.id, f.nome_fantasia
            ORDER BY valor_faturado DESC, f.nome_fantasia ASC
            """;

    private static final String SQL_POR_REPRESENTANTE = """
            SELECT r.nome AS descricao,
                   COUNT(*) AS qtd_pedidos,
                   SUM(t.valor_pedido) AS valor_faturado,
                   SUM(ROUND(t.valor_pedido * COALESCE(p.percentual_comissao, r.percentual_comissao) / 100, 2)) AS comissao
            FROM pedido p
            INNER JOIN representante r ON r.id = p.representante_id
            INNER JOIN (
                SELECT ip.pedido_id AS pedido_id,
                       SUM(ROUND(ip.preco_unitario * ip.quantidade * (100 - ip.percentual_desconto) / 100, 2)) AS valor_pedido
                FROM item_pedido ip
                GROUP BY ip.pedido_id
            ) t ON t.pedido_id = p.id
            WHERE p.status = 'FATURADO'
              AND p.data_faturamento BETWEEN ? AND ?
            GROUP BY r.id, r.nome
            ORDER BY valor_faturado DESC, r.nome ASC
            """;

    private static final String SQL_POR_SETOR = """
            SELECT s.nome AS descricao,
                   COUNT(DISTINCT p.id) AS qtd_pedidos,
                   SUM(ROUND(ip.preco_unitario * ip.quantidade * (100 - ip.percentual_desconto) / 100, 2)) AS valor_faturado
            FROM pedido p
            INNER JOIN item_pedido ip ON ip.pedido_id = p.id
            INNER JOIN cliente c ON c.id = p.cliente_id
            INNER JOIN setor s ON s.id = c.setor_id
            WHERE p.status = 'FATURADO'
              AND p.data_faturamento BETWEEN ? AND ?
            GROUP BY s.id, s.nome
            ORDER BY valor_faturado DESC, s.nome ASC
            """;

    @Override
    public List<LinhaFaturamento> consultarFaturamento(LocalDate dataInicial, LocalDate dataFinal,  // Roteiro Victor: agregações por fornecedor/representante/setor sobre FATURADO; COALESCE só como fallback legado.
                                                       TipoAgrupamento agrupamento) throws PersistenciaException {
        String sql = switch (agrupamento) {
            case FORNECEDOR -> SQL_POR_FORNECEDOR;
            case REPRESENTANTE -> SQL_POR_REPRESENTANTE;
            case SETOR -> SQL_POR_SETOR;
        };

        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, dataInicial);
            ps.setObject(2, dataFinal);
            try (ResultSet rs = ps.executeQuery()) {
                List<LinhaFaturamento> linhas = new ArrayList<>();
                while (rs.next()) {
                    String descricao = rs.getString("descricao");
                    int qtdPedidos = rs.getInt("qtd_pedidos");
                    BigDecimal valorFaturado = rs.getBigDecimal("valor_faturado")
                            .setScale(2, RoundingMode.HALF_UP);
                    BigDecimal comissao = null;
                    if (agrupamento == TipoAgrupamento.REPRESENTANTE) {
                        comissao = rs.getBigDecimal("comissao");
                        if (comissao == null) {
                            comissao = BigDecimal.ZERO;
                        }
                        comissao = comissao.setScale(2, RoundingMode.HALF_UP);
                    }
                    linhas.add(new LinhaFaturamento(descricao, qtdPedidos, valorFaturado, comissao));
                }
                return linhas;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar relatório de faturamento: " + e.getMessage(), e);
        }
    }
}
