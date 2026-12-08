package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.dao.ClienteDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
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
 * Implementação JDBC de {@link ClienteDAO}.
 *
 * @author Equipe CoffeeCandy
 */
public class ClienteJdbcDAO implements ClienteDAO {

    private static final String SELECT_BASE = """
            SELECT c.id AS cli_id, c.codigo AS cli_codigo, c.nome AS cli_nome, c.cpf AS cli_cpf,
                   c.telefone AS cli_telefone, c.email AS cli_email,
                   c.logradouro AS cli_logradouro, c.numero AS cli_numero, c.bairro AS cli_bairro,
                   c.cidade AS cli_cidade, c.uf AS cli_uf, c.cep AS cli_cep,
                   c.data_cadastro AS cli_data_cadastro, c.observacoes AS cli_observacoes, c.ativo AS cli_ativo,
                   s.id AS set_id, s.nome AS set_nome, s.descricao AS set_descricao, s.ativo AS set_ativo
            FROM cliente c
            INNER JOIN setor s ON s.id = c.setor_id
            """;

    @Override
    public void inserir(Cliente cliente) throws PersistenciaException {
        String sqlInsert = """
                INSERT INTO cliente (nome, cpf, telefone, email, logradouro, numero, bairro,
                                     cidade, uf, cep, setor_id, data_cadastro, observacoes, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlCodigo = "UPDATE cliente SET codigo = ? WHERE id = ?";

        try (Connection con = ConexaoBanco.obterConexao()) {
            boolean autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                preencherParametros(ps, cliente);
                ps.executeUpdate();
                long idGerado;
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new PersistenciaException("O banco não retornou o identificador do cliente.");
                    }
                    idGerado = rs.getLong(1);
                }
                cliente.setId(idGerado);
                String codigoGerado = Cliente.gerarCodigo(idGerado);  // Roteiro Victor: código legível CLI-000000 gerado após o id técnico.
                try (PreparedStatement psCod = con.prepareStatement(sqlCodigo)) {
                    psCod.setString(1, codigoGerado);
                    psCod.setLong(2, idGerado);
                    psCod.executeUpdate();
                }
                cliente.setCodigo(codigoGerado);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Erro ao inserir cliente: " + e.getMessage(), e);
            } finally {
                con.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Cliente cliente) throws PersistenciaException {
        String sql = """
                UPDATE cliente
                SET nome = ?, cpf = ?, telefone = ?, email = ?, logradouro = ?, numero = ?, bairro = ?,
                    cidade = ?, uf = ?, cep = ?, setor_id = ?, data_cadastro = ?, observacoes = ?, ativo = ?
                WHERE id = ?
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencherParametros(ps, cliente);
            ps.setLong(15, cliente.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar cliente: " + e.getMessage(), e);
        }
    }

    private void preencherParametros(PreparedStatement ps, Cliente cliente) throws SQLException {
        Endereco end = cliente.getEndereco() == null ? new Endereco() : cliente.getEndereco();
        ps.setString(1, cliente.getNome());
        ps.setString(2, cliente.getCpf());
        ps.setString(3, cliente.getTelefone());
        ps.setString(4, cliente.getEmail());
        ps.setString(5, end.getLogradouro());
        ps.setString(6, end.getNumero());
        ps.setString(7, end.getBairro());
        ps.setString(8, end.getCidade());
        ps.setString(9, end.getUf());
        ps.setString(10, end.getCep());
        ps.setLong(11, cliente.getSetor().getId());
        ps.setObject(12, cliente.getDataCadastro());
        ps.setString(13, cliente.getObservacoes());
        ps.setBoolean(14, cliente.isAtivo());
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE c.id = ?";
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
            throw new PersistenciaException("Erro ao buscar cliente por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        String sql = SELECT_BASE + "ORDER BY c.nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Cliente> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarAtivos() throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE c.ativo = TRUE ORDER BY c.nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Cliente> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes ativos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> pesquisar(String termo) throws PersistenciaException {  // Roteiro Victor: pesquisa com LIKE parametrizado por nome/código/CPF/cidade/setor.
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }
        String filtro = "%" + termo.trim().toLowerCase() + "%";
        String digitos = ValidadorDocumento.somenteDigitos(termo);
        String filtroCpf = digitos.isEmpty() ? filtro : "%" + digitos + "%";
        String sql = SELECT_BASE + """
                WHERE LOWER(c.nome) LIKE ?
                   OR LOWER(COALESCE(c.codigo, '')) LIKE ?
                   OR c.cpf LIKE ?
                   OR LOWER(c.cidade) LIKE ?
                   OR LOWER(s.nome) LIKE ?
                ORDER BY c.nome
                """;
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtroCpf);
            ps.setString(4, filtro);
            ps.setString(5, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                List<Cliente> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao pesquisar clientes: " + e.getMessage(), e);
        }
    }

    @Override
    public void alterarAtivo(Long id, boolean ativo) throws PersistenciaException {
        String sql = "UPDATE cliente SET ativo = ? WHERE id = ?";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao alterar situação do cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean possuiVinculos(Long id) throws PersistenciaException {
        String sql = "SELECT EXISTS(SELECT 1 FROM pedido WHERE cliente_id = ?)";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar vínculos do cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorCpf(String cpf) throws PersistenciaException {
        String digitos = ValidadorDocumento.somenteDigitos(cpf);
        if (digitos.isEmpty()) {
            return Optional.empty();
        }
        String sql = SELECT_BASE + "WHERE c.cpf = ?";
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
            throw new PersistenciaException("Erro ao buscar cliente por CPF: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarAtivosPorSetor(Long setorId) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE c.ativo = TRUE AND c.setor_id = ? ORDER BY c.nome";
        try (Connection con = ConexaoBanco.obterConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, setorId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Cliente> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes do setor: " + e.getMessage(), e);
        }
    }

    static Cliente mapear(ResultSet rs) throws SQLException {
        return mapearPrefixado(rs, "cli_", "set_");
    }

    static Cliente mapearPrefixado(ResultSet rs, String prefCli, String prefSetor) throws SQLException {
        Setor setor = SetorJdbcDAO.mapearPrefixado(rs, prefSetor);
        Endereco endereco = new Endereco(
                rs.getString(prefCli + "logradouro"),
                rs.getString(prefCli + "numero"),
                rs.getString(prefCli + "bairro"),
                rs.getString(prefCli + "cidade"),
                rs.getString(prefCli + "uf"),
                rs.getString(prefCli + "cep")
        );
        Cliente cli = new Cliente();
        cli.setId(rs.getLong(prefCli + "id"));
        cli.setCodigo(rs.getString(prefCli + "codigo"));
        cli.setNome(rs.getString(prefCli + "nome"));
        cli.setCpf(rs.getString(prefCli + "cpf"));
        cli.setTelefone(rs.getString(prefCli + "telefone"));
        cli.setEmail(rs.getString(prefCli + "email"));
        cli.setEndereco(endereco);
        cli.setSetor(setor);
        cli.setDataCadastro(rs.getObject(prefCli + "data_cadastro", LocalDate.class));
        cli.setObservacoes(rs.getString(prefCli + "observacoes"));
        cli.setAtivo(rs.getBoolean(prefCli + "ativo"));
        return cli;
    }
}
