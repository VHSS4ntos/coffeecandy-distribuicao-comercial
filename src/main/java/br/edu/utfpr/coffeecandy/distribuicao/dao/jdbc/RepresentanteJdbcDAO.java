package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.dao.RepresentanteDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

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
 * Implementação JDBC de {@link RepresentanteDAO}.
 *
 * @author Equipe CoffeeCandy
 */
public class RepresentanteJdbcDAO implements RepresentanteDAO {

    private static final String SELECT_BASE = """
            SELECT r.id AS rep_id, r.nome AS rep_nome, r.cpf AS rep_cpf,
                   r.telefone AS rep_telefone, r.email AS rep_email,
                   r.percentual_comissao AS rep_percentual_comissao,
                   r.data_admissao AS rep_data_admissao, r.ativo AS rep_ativo,
                   s.id AS set_id, s.nome AS set_nome, s.descricao AS set_descricao, s.ativo AS set_ativo
            FROM representante r
            INNER JOIN setor s ON s.id = r.setor_id
            """;

    @Override
    public void inserir(Representante rep) throws PersistenciaException {
        String sql = """
                INSERT INTO representante (nome, cpf, telefone, email, setor_id, percentual_comissao, data_admissao, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherParametros(ps, rep);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    rep.setId(rs.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir representante: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Representante rep) throws PersistenciaException {
        String sql = """
                UPDATE representante
                SET nome = ?, cpf = ?, telefone = ?, email = ?, setor_id = ?,
                    percentual_comissao = ?, data_admissao = ?, ativo = ?
                WHERE id = ?
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencherParametros(ps, rep);
            ps.setLong(9, rep.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar representante: " + e.getMessage(), e);
        }
    }

    private void preencherParametros(PreparedStatement ps, Representante rep) throws SQLException {
        ps.setString(1, rep.getNome());
        ps.setString(2, rep.getCpf());
        ps.setString(3, rep.getTelefone());
        ps.setString(4, rep.getEmail());
        ps.setLong(5, rep.getSetor().getId());
        ps.setBigDecimal(6, rep.getPercentualComissao());
        ps.setObject(7, rep.getDataAdmissao());
        ps.setBoolean(8, rep.isAtivo());
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM representante WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir representante: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Representante> buscarPorId(Long id) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE r.id = ?";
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
            throw new PersistenciaException("Erro ao buscar representante por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Representante> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY r.nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Representante> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar representantes: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Representante> listarAtivos() throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE r.ativo = TRUE ORDER BY r.nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Representante> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar representantes ativos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Representante> pesquisar(String termo) throws PersistenciaException {
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }
        String filtro = "%" + termo.trim().toLowerCase() + "%";
        String digitos = ValidadorDocumento.somenteDigitos(termo);
        String filtroCpf = digitos.isEmpty() ? filtro : "%" + digitos + "%";
        String sql = SELECT_BASE
                + "WHERE LOWER(r.nome) LIKE ? OR r.cpf LIKE ? OR LOWER(s.nome) LIKE ? ORDER BY r.nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtroCpf);
            ps.setString(3, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                List<Representante> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao pesquisar representantes: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterarAtivo(Long id, boolean ativo) throws PersistenciaException {
        String sql = "UPDATE representante SET ativo = ? WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar situação do representante: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean possuiVinculos(Long id) throws PersistenciaException {
        String sql = "SELECT EXISTS(SELECT 1 FROM pedido WHERE representante_id = ?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar vínculos do representante: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Representante> buscarPorCpf(String cpf) throws PersistenciaException {
        String digitos = ValidadorDocumento.somenteDigitos(cpf);
        if (digitos.isEmpty()) {
            return Optional.empty();
        }
        String sql = SELECT_BASE + "WHERE r.cpf = ?";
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
            throw new PersistenciaException("Erro ao buscar representante por CPF: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Representante> listarAtivosPorSetor(Long setorId) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE r.ativo = TRUE AND r.setor_id = ? ORDER BY r.nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, setorId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Representante> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar representantes do setor: " + e.getMessage(), e);
        }
    }

    static Representante mapear(ResultSet rs) throws SQLException {
        Setor setor = SetorJdbcDAO.mapearPrefixado(rs, "set_");
        Representante rep = new Representante();
        rep.setId(rs.getLong("rep_id"));
        rep.setNome(rs.getString("rep_nome"));
        rep.setCpf(rs.getString("rep_cpf"));
        rep.setTelefone(rs.getString("rep_telefone"));
        rep.setEmail(rs.getString("rep_email"));
        rep.setSetor(setor);
        rep.setPercentualComissao(rs.getBigDecimal("rep_percentual_comissao"));
        rep.setDataAdmissao(rs.getObject("rep_data_admissao", LocalDate.class));
        rep.setAtivo(rs.getBoolean("rep_ativo"));
        return rep;
    }
}
