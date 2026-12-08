package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.dao.ProdutoDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link ProdutoDAO}.
 *
 * @author Equipe CoffeeCandy
 */
public class ProdutoJdbcDAO implements ProdutoDAO {

    private static final String SELECT_BASE = """
            SELECT p.id AS prod_id, p.codigo AS prod_codigo, p.descricao AS prod_descricao,
                   p.preco_unitario AS prod_preco_unitario, p.data_cadastro AS prod_data_cadastro,
                   p.observacoes AS prod_observacoes, p.ativo AS prod_ativo,
                   f.id AS forn_id, f.razao_social AS forn_razao_social, f.nome_fantasia AS forn_nome_fantasia,
                   f.cnpj AS forn_cnpj, f.telefone AS forn_telefone, f.email AS forn_email,
                   f.logradouro AS forn_logradouro, f.numero AS forn_numero, f.bairro AS forn_bairro,
                   f.cidade AS forn_cidade, f.uf AS forn_uf, f.cep AS forn_cep, f.ativo AS forn_ativo
            FROM produto p
            INNER JOIN fornecedor f ON f.id = p.fornecedor_id
            """;

    @Override
    public void inserir(Produto produto) throws PersistenciaException {
        String sql = """
                INSERT INTO produto (codigo, descricao, preco_unitario, fornecedor_id, data_cadastro, observacoes, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametros(ps, produto);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produto.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir produto: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Produto produto) throws PersistenciaException {
        String sql = """
                UPDATE produto
                SET codigo = ?, descricao = ?, preco_unitario = ?, fornecedor_id = ?,
                    data_cadastro = ?, observacoes = ?, ativo = ?
                WHERE id = ?
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencherParametros(ps, produto);
            ps.setLong(8, produto.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar produto: " + e.getMessage(), e);
        }
    }

    private void preencherParametros(PreparedStatement ps, Produto produto) throws SQLException {
        ps.setString(1, produto.getCodigo());
        ps.setString(2, produto.getDescricao());
        ps.setBigDecimal(3, produto.getPrecoUnitario());
        ps.setLong(4, produto.getFornecedor().getId());
        ps.setObject(5, produto.getDataCadastro());
        ps.setString(6, produto.getObservacoes());
        ps.setBoolean(7, produto.isAtivo());
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir produto: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE p.id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar produto por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Produto> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY p.descricao";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Produto> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Produto> listarAtivos() throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE p.ativo = TRUE AND f.ativo = TRUE ORDER BY p.descricao";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Produto> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos ativos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Produto> pesquisar(String termo) throws PersistenciaException {
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }
        String filtro = "%" + termo.trim().toLowerCase() + "%";
        String sql = SELECT_BASE + """
                WHERE LOWER(p.codigo) LIKE ?
                   OR LOWER(p.descricao) LIKE ?
                   OR LOWER(f.nome_fantasia) LIKE ?
                   OR LOWER(f.razao_social) LIKE ?
                ORDER BY p.descricao
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            ps.setString(4, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                List<Produto> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao pesquisar produtos: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterarAtivo(Long id, boolean ativo) throws PersistenciaException {
        String sql = "UPDATE produto SET ativo = ? WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar situação do produto: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean possuiVinculos(Long id) throws PersistenciaException {
        String sql = "SELECT EXISTS(SELECT 1 FROM item_pedido WHERE produto_id = ?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar vínculos do produto: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Produto> buscarPorCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        String sql = SELECT_BASE + "WHERE LOWER(p.codigo) = LOWER(?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar produto por código: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Produto> listarAtivosPorFornecedor(Long fornecedorId) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE p.ativo = TRUE AND p.fornecedor_id = ? ORDER BY p.descricao";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, fornecedorId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Produto> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos do fornecedor: " + e.getMessage(), e);
        }
    }

    static Produto mapear(ResultSet rs) throws SQLException {
        return mapearPrefixado(rs, "prod_", "forn_");
    }

    static Produto mapearPrefixado(ResultSet rs, String prefProd, String prefForn) throws SQLException {
        Fornecedor forn = FornecedorJdbcDAO.mapearPrefixado(rs, prefForn);
        Produto prod = new Produto();
        prod.setId(rs.getLong(prefProd + "id"));
        prod.setCodigo(rs.getString(prefProd + "codigo"));
        prod.setDescricao(rs.getString(prefProd + "descricao"));
        prod.setPrecoUnitario(rs.getBigDecimal(prefProd + "preco_unitario"));
        prod.setFornecedor(forn);
        prod.setDataCadastro(rs.getObject(prefProd + "data_cadastro", LocalDate.class));
        prod.setObservacoes(rs.getString(prefProd + "observacoes"));
        prod.setAtivo(rs.getBoolean(prefProd + "ativo"));
        return prod;
    }
}
