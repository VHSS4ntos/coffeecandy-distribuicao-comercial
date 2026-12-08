package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica centralizada de conexões JDBC com o banco de dados H2 embarcado.
 *
 * <p>Por padrão, grava os dados no arquivo {@code ./dados/distribuicao.mv.db},
 * mantendo o isolamento da API {@code java.sql} dentro do pacote {@code dao.jdbc}.</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class ConexaoBanco {

    private static final String URL_PADRAO = "jdbc:h2:./dados/distribuicao";  // Roteiro Victor: H2 embarcado em ./dados/distribuicao, sem servidor externo.
    private static final String USUARIO_PADRAO = "sa";
    private static final String SENHA_PADRAO = "";

    private static String urlAtual = URL_PADRAO;

    private ConexaoBanco() {
    }

    /**
     * Abre e retorna uma nova conexão com o banco de dados H2.
     *
     * @return conexão aberta
     * @throws PersistenciaException se não for possível conectar ao banco
     */
    public static Connection obterConexao() throws PersistenciaException {  // Roteiro Victor: abertura das conexões JDBC com o H2.
        try {
            return DriverManager.getConnection(urlAtual, USUARIO_PADRAO, SENHA_PADRAO);
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível conectar ao banco de dados: " + e.getMessage(), e);
        }
    }

    /**
     * Altera a URL JDBC utilizada (útil para testes em memória).
     *
     * @param novaUrl URL JDBC do H2
     */
    public static void configurarUrl(String novaUrl) {
        if (novaUrl != null && !novaUrl.isBlank()) {
            urlAtual = novaUrl;
        }
    }

    /**
     * Restaura a URL padrão em arquivo.
     */
    public static void restaurarUrlPadrao() {
        urlAtual = URL_PADRAO;
    }
}
