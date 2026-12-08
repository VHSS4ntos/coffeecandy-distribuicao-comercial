package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.dao.SetorDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JDBC de {@link SetorDAO}.
 *
 * @author Equipe CoffeeCandy
 */
public class SetorJdbcDAO implements SetorDAO {

    private static final String SELECT_BASE = "SELECT id, nome, descricao, ativo FROM setor ";

    @Override
    public void inserir(Setor setor) throws PersistenciaException {
        String sql = "INSERT INTO setor (nome, descricao, ativo) VALUES (?, ?, ?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, setor.getNome());
            ps.setString(2, setor.getDescricao());
            ps.setBoolean(3, setor.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    setor.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir setor: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Setor setor) throws PersistenciaException {
        String sql = "UPDATE setor SET nome = ?, descricao = ?, ativo = ? WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, setor.getNome());
            ps.setString(2, setor.getDescricao());
            ps.setBoolean(3, setor.isAtivo());
            ps.setLong(4, setor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar setor: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM setor WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir setor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Setor> buscarPorId(Long id) throws PersistenciaException {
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
            throw new PersistenciaException("Erro ao buscar setor por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Setor> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Setor> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar setores: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Setor> listarAtivos() throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE ativo = TRUE ORDER BY nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Setor> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar setores ativos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Setor> pesquisar(String termo) throws PersistenciaException {
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }
        String sql = SELECT_BASE
                + "WHERE LOWER(nome) LIKE ? OR LOWER(COALESCE(descricao, '')) LIKE ? ORDER BY nome";
        String filtro = "%" + termo.trim().toLowerCase() + "%";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                List<Setor> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao pesquisar setores: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterarAtivo(Long id, boolean ativo) throws PersistenciaException {
        String sql = "UPDATE setor SET ativo = ? WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar situação do setor: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean possuiVinculos(Long id) throws PersistenciaException {
        String sql = "SELECT EXISTS(SELECT 1 FROM representante WHERE setor_id = ?) "
                + "OR EXISTS(SELECT 1 FROM cliente WHERE setor_id = ?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar vínculos do setor: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Setor> buscarPorNome(String nome) throws PersistenciaException {
        if (nome == null || nome.isBlank()) {
            return Optional.empty();
        }
        String sql = SELECT_BASE + "WHERE LOWER(nome) = LOWER(?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar setor por nome: " + e.getMessage(), e);
        }
    }

    static Setor mapear(ResultSet rs) throws SQLException {
        return mapearPrefixado(rs, "");
    }

    static Setor mapearPrefixado(ResultSet rs, String prefixo) throws SQLException {
        Setor s = new Setor();
        s.setId(rs.getLong(prefixo + "id"));
        s.setNome(rs.getString(prefixo + "nome"));
        s.setDescricao(rs.getString(prefixo + "descricao"));
        s.setAtivo(rs.getBoolean(prefixo + "ativo"));
        return s;
    }
}
