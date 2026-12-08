package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.dao.PedidoDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.ItemPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.FiltroPedido;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementação JDBC de {@link PedidoDAO}.
 *
 * <p>Garante que o cabeçalho do pedido e seus itens sejam gravados na mesma
 * transação de banco de dados.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class PedidoJdbcDAO implements PedidoDAO {

    private static final String SELECT_PEDIDO = """
            SELECT p.id AS ped_id, p.data_pedido AS ped_data_pedido,
                   p.data_faturamento AS ped_data_faturamento,
                   p.status AS ped_status, p.observacoes AS ped_observacoes,
                   p.percentual_comissao AS ped_percentual_comissao,
                   c.id AS cli_id, c.codigo AS cli_codigo, c.nome AS cli_nome, c.cpf AS cli_cpf,
                   c.telefone AS cli_telefone, c.email AS cli_email,
                   c.logradouro AS cli_logradouro, c.numero AS cli_numero, c.bairro AS cli_bairro,
                   c.cidade AS cli_cidade, c.uf AS cli_uf, c.cep AS cli_cep,
                   c.data_cadastro AS cli_data_cadastro, c.observacoes AS cli_observacoes, c.ativo AS cli_ativo,
                   sc.id AS scli_id, sc.nome AS scli_nome, sc.descricao AS scli_descricao, sc.ativo AS scli_ativo,
                   r.id AS rep_id, r.nome AS rep_nome, r.cpf AS rep_cpf,
                   r.telefone AS rep_telefone, r.email AS rep_email,
                   r.percentual_comissao AS rep_percentual_comissao,
                   r.data_admissao AS rep_data_admissao, r.ativo AS rep_ativo,
                   sr.id AS srep_id, sr.nome AS srep_nome, sr.descricao AS srep_descricao, sr.ativo AS srep_ativo
            FROM pedido p
            INNER JOIN cliente c ON c.id = p.cliente_id
            INNER JOIN setor sc ON sc.id = c.setor_id
            INNER JOIN representante r ON r.id = p.representante_id
            INNER JOIN setor sr ON sr.id = r.setor_id
            """;

    private static final String SELECT_ITENS_BASE = """
            SELECT ip.id AS item_id, ip.pedido_id AS item_pedido_id,
                   ip.quantidade AS item_quantidade, ip.preco_unitario AS item_preco_unitario,
                   ip.percentual_desconto AS item_percentual_desconto,
                   pr.id AS prod_id, pr.codigo AS prod_codigo, pr.descricao AS prod_descricao,
                   pr.preco_unitario AS prod_preco_unitario, pr.data_cadastro AS prod_data_cadastro,
                   pr.observacoes AS prod_observacoes, pr.ativo AS prod_ativo,
                   f.id AS forn_id, f.razao_social AS forn_razao_social, f.nome_fantasia AS forn_nome_fantasia,
                   f.cnpj AS forn_cnpj, f.telefone AS forn_telefone, f.email AS forn_email,
                   f.logradouro AS forn_logradouro, f.numero AS forn_numero, f.bairro AS forn_bairro,
                   f.cidade AS forn_cidade, f.uf AS forn_uf, f.cep AS forn_cep, f.ativo AS forn_ativo
            FROM item_pedido ip
            INNER JOIN produto pr ON pr.id = ip.produto_id
            INNER JOIN fornecedor f ON f.id = pr.fornecedor_id
            """;

    @Override
    public void inserir(Pedido pedido) throws PersistenciaException {  // Roteiro Victor: inserir() grava cabeçalho + itens na mesma transação.
        String sqlPedido = """
                INSERT INTO pedido (cliente_id, representante_id, data_pedido, data_faturamento, status, observacoes, percentual_comissao)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = ConexaoBanco.obterConexao()) {
            boolean autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false);  // Roteiro Breno: breakpoint PedidoJdbcDAO:87 — início da transação.
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {  // Roteiro Victor: RETURN_GENERATED_KEYS fornece o id usado nos itens.
                    preencherCabecalho(ps, pedido);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new PersistenciaException("O banco não retornou o número do pedido.");
                        }
                        pedido.setId(rs.getLong(1));
                    }
                }
                inserirItens(con, pedido);
                con.commit();  // Roteiro Victor: commit() após gravar cabeçalho e itens.
            } catch (SQLException | PersistenciaException e) {
                con.rollback();  // Roteiro Victor: qualquer SQLException cai no rollback().
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Erro ao inserir pedido: " + e.getMessage(), e);
            } finally {
                con.setAutoCommit(autoCommitOriginal);  // Roteiro Victor: finally restaura o autoCommit original.
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Pedido pedido) throws PersistenciaException {  // Roteiro Victor: atualizar() repete o padrão transacional.
        String sqlPedido = """
                UPDATE pedido
                SET cliente_id = ?, representante_id = ?, data_pedido = ?,
                    data_faturamento = ?, status = ?, observacoes = ?, percentual_comissao = ?
                WHERE id = ?
                """;
        String sqlRemoverItens = "DELETE FROM item_pedido WHERE pedido_id = ?";

        try (Connection con = ConexaoBanco.obterConexao()) {
            boolean autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlPedido)) {
                    preencherCabecalho(ps, pedido);
                    ps.setLong(8, pedido.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement psDel = con.prepareStatement(sqlRemoverItens)) {
                    psDel.setLong(1, pedido.getId());
                    psDel.executeUpdate();
                }
                inserirItens(con, pedido);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw new PersistenciaException("Erro ao atualizar pedido: " + e.getMessage(), e);
            } finally {
                con.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar pedido: " + e.getMessage(), e);
        }
    }

    private void preencherCabecalho(PreparedStatement ps, Pedido pedido) throws SQLException {
        ps.setLong(1, pedido.getCliente().getId());
        ps.setLong(2, pedido.getRepresentante().getId());
        ps.setObject(3, pedido.getDataPedido());
        if (pedido.getDataFaturamento() == null) {
            ps.setNull(4, Types.DATE);
        } else {
            ps.setObject(4, pedido.getDataFaturamento());
        }
        ps.setString(5, pedido.getStatus().name());
        ps.setString(6, pedido.getObservacoes());
        if (pedido.getPercentualComissao() == null) {
            ps.setNull(7, Types.DECIMAL);
        } else {
            ps.setBigDecimal(7, pedido.getPercentualComissao());
        }
    }

    private void inserirItens(Connection con, Pedido pedido) throws SQLException {
        String sqlItem = """
                INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario, percentual_desconto)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sqlItem, Statement.RETURN_GENERATED_KEYS)) {
            for (ItemPedido item : pedido.getItens()) {
                ps.setLong(1, pedido.getId());
                ps.setLong(2, item.getProduto().getId());
                ps.setInt(3, item.getQuantidade());
                ps.setBigDecimal(4, item.getPrecoUnitario());
                ps.setBigDecimal(5, item.getPercentualDesconto());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        item.setId(rs.getLong(1));
                    }
                }
            }
        }
    }

    @Override
    public void atualizarStatus(Pedido pedido) throws PersistenciaException {  // Roteiro Victor: atualizarStatus() persiste também o percentual_comissao congelado.
        String sql = """
                UPDATE pedido
                SET status = ?, data_faturamento = ?, percentual_comissao = ?
                WHERE id = ?
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pedido.getStatus().name());
            if (pedido.getDataFaturamento() == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setObject(2, pedido.getDataFaturamento());
            }
            if (pedido.getPercentualComissao() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setBigDecimal(3, pedido.getPercentualComissao());
            }
            ps.setLong(4, pedido.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar status do pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM pedido WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(Long id) throws PersistenciaException {
        String sql = SELECT_PEDIDO + "WHERE p.id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Map<Long, List<ItemPedido>> mapaItens = carregarItensPorPedidos(con, List.of(id));
                List<ItemPedido> itens = mapaItens.getOrDefault(id, Collections.emptyList());
                return Optional.of(mapearPedido(rs, itens));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar pedido por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pedido> listarTodos() throws PersistenciaException {
        return consultar(new FiltroPedido());
    }

    @Override
    public List<Pedido> consultar(FiltroPedido filtro) throws PersistenciaException {
        StringBuilder sql = new StringBuilder(SELECT_PEDIDO).append("WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();

        if (filtro != null) {
            if (filtro.getDataInicial() != null) {
                sql.append("AND p.data_pedido >= ? ");
                parametros.add(filtro.getDataInicial());
            }
            if (filtro.getDataFinal() != null) {
                sql.append("AND p.data_pedido <= ? ");
                parametros.add(filtro.getDataFinal());
            }
            if (filtro.getFornecedor() != null && filtro.getFornecedor().getId() != null) {
                sql.append("""
                        AND EXISTS (
                            SELECT 1 FROM item_pedido ipf
                            INNER JOIN produto prf ON prf.id = ipf.produto_id
                            WHERE ipf.pedido_id = p.id AND prf.fornecedor_id = ?
                        )
                        """);
                parametros.add(filtro.getFornecedor().getId());
            }
            if (filtro.getRepresentante() != null && filtro.getRepresentante().getId() != null) {
                sql.append("AND p.representante_id = ? ");
                parametros.add(filtro.getRepresentante().getId());
            }
            if (filtro.getCliente() != null && filtro.getCliente().getId() != null) {
                sql.append("AND p.cliente_id = ? ");
                parametros.add(filtro.getCliente().getId());
            }
            if (filtro.getSetor() != null && filtro.getSetor().getId() != null) {
                sql.append("AND c.setor_id = ? ");
                parametros.add(filtro.getSetor().getId());
            }
            if (filtro.getStatus() != null) {
                sql.append("AND p.status = ? ");
                parametros.add(filtro.getStatus().name());
            }
        }
        sql.append("ORDER BY p.data_pedido DESC, p.id DESC");

        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            List<CabecalhoBruto> cabecalhos = new ArrayList<>();
            List<Long> idsPedidos = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CabecalhoBruto cb = lerCabecalho(rs);
                    cabecalhos.add(cb);
                    idsPedidos.add(cb.id());
                }
            }

            if (cabecalhos.isEmpty()) {
                return Collections.emptyList();
            }

            Map<Long, List<ItemPedido>> mapaItens = carregarItensPorPedidos(con, idsPedidos);
            List<Pedido> resultado = new ArrayList<>(cabecalhos.size());
            for (CabecalhoBruto cb : cabecalhos) {
                List<ItemPedido> itens = mapaItens.getOrDefault(cb.id(), Collections.emptyList());
                resultado.add(new Pedido(
                        cb.id(), cb.cliente(), cb.representante(),
                        cb.dataPedido(), cb.dataFaturamento(), cb.status(),
                        cb.observacoes(), cb.percentualComissao(), itens
                ));
            }
            return resultado;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar pedidos: " + e.getMessage(), e);
        }
    }

    private Map<Long, List<ItemPedido>> carregarItensPorPedidos(Connection con, List<Long> idsPedidos)
            throws SQLException {
        if (idsPedidos.isEmpty()) {
            return Collections.emptyMap();
        }
        String marcadores = idsPedidos.stream().map(id -> "?").collect(Collectors.joining(", "));
        String sql = SELECT_ITENS_BASE + "WHERE ip.pedido_id IN (" + marcadores + ") ORDER BY ip.id";  // Roteiro Victor: carrega itens em lote com IN (...) para evitar N+1.

        Map<Long, List<ItemPedido>> mapa = new HashMap<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < idsPedidos.size(); i++) {
                ps.setLong(i + 1, idsPedidos.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long pedidoId = rs.getLong("item_pedido_id");
                    Produto produto = ProdutoJdbcDAO.mapearPrefixado(rs, "prod_", "forn_");
                    ItemPedido item = new ItemPedido(
                            rs.getLong("item_id"),
                            produto,
                            rs.getInt("item_quantidade"),
                            rs.getBigDecimal("item_preco_unitario"),
                            rs.getBigDecimal("item_percentual_desconto")
                    );
                    mapa.computeIfAbsent(pedidoId, k -> new ArrayList<>()).add(item);
                }
            }
        }
        return mapa;
    }

    private Pedido mapearPedido(ResultSet rs, List<ItemPedido> itens) throws SQLException {
        CabecalhoBruto cb = lerCabecalho(rs);
        return new Pedido(
                cb.id(), cb.cliente(), cb.representante(),
                cb.dataPedido(), cb.dataFaturamento(), cb.status(),
                cb.observacoes(), cb.percentualComissao(), itens
        );
    }

    private CabecalhoBruto lerCabecalho(ResultSet rs) throws SQLException {
        Cliente cliente = ClienteJdbcDAO.mapearPrefixado(rs, "cli_", "scli_");
        Setor setorRep = SetorJdbcDAO.mapearPrefixado(rs, "srep_");
        Representante rep = new Representante();
        rep.setId(rs.getLong("rep_id"));
        rep.setNome(rs.getString("rep_nome"));
        rep.setCpf(rs.getString("rep_cpf"));
        rep.setTelefone(rs.getString("rep_telefone"));
        rep.setEmail(rs.getString("rep_email"));
        rep.setSetor(setorRep);
        rep.setPercentualComissao(rs.getBigDecimal("rep_percentual_comissao"));
        rep.setDataAdmissao(rs.getObject("rep_data_admissao", LocalDate.class));
        rep.setAtivo(rs.getBoolean("rep_ativo"));

        return new CabecalhoBruto(
                rs.getLong("ped_id"),
                cliente,
                rep,
                rs.getObject("ped_data_pedido", LocalDate.class),
                rs.getObject("ped_data_faturamento", LocalDate.class),
                StatusPedido.valueOf(rs.getString("ped_status")),
                rs.getString("ped_observacoes"),
                rs.getBigDecimal("ped_percentual_comissao")  // Roteiro Victor: o percentual congelado também é lido do banco.
        );
    }

    private record CabecalhoBruto(
            Long id,
            Cliente cliente,
            Representante representante,
            LocalDate dataPedido,
            LocalDate dataFaturamento,
            StatusPedido status,
            String observacoes,
            BigDecimal percentualComissao
    ) {
    }
}
