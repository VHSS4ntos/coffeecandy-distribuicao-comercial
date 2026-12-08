package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.dao.FornecedorDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link FornecedorDAO}.
 *
 * @author Equipe CoffeeCandy
 */
public class FornecedorJdbcDAO implements FornecedorDAO {

    private static final String SELECT_BASE = """
            SELECT id AS forn_id, razao_social AS forn_razao_social, nome_fantasia AS forn_nome_fantasia,
                   cnpj AS forn_cnpj, telefone AS forn_telefone, email AS forn_email,
                   logradouro AS forn_logradouro, numero AS forn_numero, bairro AS forn_bairro,
                   cidade AS forn_cidade, uf AS forn_uf, cep AS forn_cep, ativo AS forn_ativo
            FROM fornecedor
            """;

    @Override
    public void inserir(Fornecedor fornecedor) throws PersistenciaException {
        String sql = """
                INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, telefone, email,
                                        logradouro, numero, bairro, cidade, uf, cep, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametros(ps, fornecedor);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    fornecedor.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir fornecedor: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Fornecedor fornecedor) throws PersistenciaException {
        String sql = """
                UPDATE fornecedor
                SET razao_social = ?, nome_fantasia = ?, cnpj = ?, telefone = ?, email = ?,
                    logradouro = ?, numero = ?, bairro = ?, cidade = ?, uf = ?, cep = ?, ativo = ?
                WHERE id = ?
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencherParametros(ps, fornecedor);
            ps.setLong(13, fornecedor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar fornecedor: " + e.getMessage(), e);
        }
    }

    private void preencherParametros(PreparedStatement ps, Fornecedor fornecedor) throws SQLException {
        Endereco end = fornecedor.getEndereco() == null ? new Endereco() : fornecedor.getEndereco();
        ps.setString(1, fornecedor.getRazaoSocial());
        ps.setString(2, fornecedor.getNomeFantasia());
        ps.setString(3, fornecedor.getCnpj());
        ps.setString(4, fornecedor.getTelefone());
        ps.setString(5, fornecedor.getEmail());
        ps.setString(6, end.getLogradouro());
        ps.setString(7, end.getNumero());
        ps.setString(8, end.getBairro());
        ps.setString(9, end.getCidade());
        ps.setString(10, end.getUf());
        ps.setString(11, end.getCep());
        ps.setBoolean(12, fornecedor.isAtivo());
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM fornecedor WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir fornecedor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Fornecedor> buscarPorId(Long id) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE id = ?";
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
            throw new PersistenciaException("Erro ao buscar fornecedor por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Fornecedor> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY nome_fantasia";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Fornecedor> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar fornecedores: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Fornecedor> listarAtivos() throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE ativo = TRUE ORDER BY nome_fantasia";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Fornecedor> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar fornecedores ativos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Fornecedor> pesquisar(String termo) throws PersistenciaException {
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }
        String filtro = "%" + termo.trim().toLowerCase() + "%";
        String digitos = ValidadorDocumento.somenteDigitos(termo);
        String filtroCnpj = digitos.isEmpty() ? filtro : "%" + digitos + "%";
        String sql = SELECT_BASE + """
                WHERE LOWER(razao_social) LIKE ?
                   OR LOWER(nome_fantasia) LIKE ?
                   OR cnpj LIKE ?
                   OR LOWER(cidade) LIKE ?
                ORDER BY nome_fantasia
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtroCnpj);
            ps.setString(4, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                List<Fornecedor> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao pesquisar fornecedores: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterarAtivo(Long id, boolean ativo) throws PersistenciaException {
        String sql = "UPDATE fornecedor SET ativo = ? WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar situação do fornecedor: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean possuiVinculos(Long id) throws PersistenciaException {
        String sql = "SELECT EXISTS(SELECT 1 FROM produto WHERE fornecedor_id = ?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar vínculos do fornecedor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Fornecedor> buscarPorCnpj(String cnpj) throws PersistenciaException {
        String digitos = ValidadorDocumento.somenteDigitos(cnpj);
        if (digitos.isEmpty()) {
            return Optional.empty();
        }
        String sql = SELECT_BASE + "WHERE cnpj = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, digitos);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar fornecedor por CNPJ: " + e.getMessage(), e);
        }
    }

    static Fornecedor mapear(ResultSet rs) throws SQLException {
        return mapearPrefixado(rs, "forn_");
    }

    static Fornecedor mapearPrefixado(ResultSet rs, String prefixo) throws SQLException {
        Endereco endereco = new Endereco(
                rs.getString(prefixo + "logradouro"),
                rs.getString(prefixo + "numero"),
                rs.getString(prefixo + "bairro"),
                rs.getString(prefixo + "cidade"),
                rs.getString(prefixo + "uf"),
                rs.getString(prefixo + "cep")
        );
        Fornecedor f = new Fornecedor();
        f.setId(rs.getLong(prefixo + "id"));
        f.setRazaoSocial(rs.getString(prefixo + "razao_social"));
        f.setNomeFantasia(rs.getString(prefixo + "nome_fantasia"));
        f.setCnpj(rs.getString(prefixo + "cnpj"));
        f.setTelefone(rs.getString(prefixo + "telefone"));
        f.setEmail(rs.getString(prefixo + "email"));
        f.setEndereco(endereco);
        f.setAtivo(rs.getBoolean(prefixo + "ativo"));
        return f;
    }
}
