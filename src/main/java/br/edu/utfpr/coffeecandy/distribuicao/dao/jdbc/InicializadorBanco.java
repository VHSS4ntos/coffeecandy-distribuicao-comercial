package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por criar a estrutura de tabelas na inicialização do sistema e
 * carregar os dados de exemplo quando o banco estiver vazio.
 *
 * @author Equipe CoffeeCandy
 */
public final class InicializadorBanco {

    private static final String CAMINHO_SCHEMA = "/db/schema.sql";
    private static final String CAMINHO_DADOS_EXEMPLO = "/db/dados-exemplo.sql";

    private InicializadorBanco() {
    }

    /**
     * Executa o script de criação das tabelas e, caso não haja setores
     * cadastrados, popula o banco com os dados de exemplo.
     *
     * @throws PersistenciaException em caso de falha na leitura ou execução dos scripts
     */
    public static void inicializar() throws PersistenciaException {  // Roteiro Victor: schema.sql transacional e carga condicional de dados-exemplo.sql.
        try (Connection conexao = ConexaoBanco.obterConexao()) {
            boolean autoCommitOriginal = conexao.getAutoCommit();
            conexao.setAutoCommit(false);
            try {
                executarScript(conexao, CAMINHO_SCHEMA);
                if (bancoEstaVazio(conexao)) {
                    executarScript(conexao, CAMINHO_DADOS_EXEMPLO);
                }
                conexao.commit();
            } catch (SQLException | PersistenciaException e) {
                conexao.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Falha ao inicializar o banco de dados: " + e.getMessage(), e);
            } finally {
                conexao.setAutoCommit(autoCommitOriginal);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gerenciar conexão na inicialização do banco: " + e.getMessage(), e);
        }
    }

    private static boolean bancoEstaVazio(Connection conexao) throws SQLException {
        try (Statement st = conexao.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM setor")) {
            return rs.next() && rs.getLong(1) == 0L;
        }
    }

    private static void executarScript(Connection conexao, String caminhoRecurso)
            throws PersistenciaException, SQLException {
        List<String> comandos = carregarComandosSql(caminhoRecurso);
        try (Statement st = conexao.createStatement()) {
            for (String sql : comandos) {
                st.execute(sql);
            }
        }
    }

    private static List<String> carregarComandosSql(String caminhoRecurso) throws PersistenciaException {
        InputStream entrada = InicializadorBanco.class.getResourceAsStream(caminhoRecurso);
        if (entrada == null) {
            throw new PersistenciaException("Script SQL não encontrado nos recursos: " + caminhoRecurso);
        }

        String script;
        try (InputStream fluxo = entrada) {
            script = new String(fluxo.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao ler o script SQL " + caminhoRecurso + ": " + e.getMessage(), e);
        }
        return dividirComandos(script);
    }

    /**
     * Divide um script SQL em comandos, respeitando literais de texto, aspas
     * duplas e comentários. Um ponto e vírgula dentro de um literal (por
     * exemplo {@code 'Promo; verão'}) não encerra o comando.
     *
     * @param script conteúdo completo do script
     * @return comandos na ordem em que aparecem, sem trechos vazios
     */
    static List<String> dividirComandos(String script) {  // Roteiro Victor: parser caractere a caractere (literais, aspas e comentários), não split(";").
        List<String> comandos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean emString = false;
        boolean emIdentificador = false;
        boolean emComentarioLinha = false;
        boolean emComentarioBloco = false;

        String conteudo = script.startsWith("\uFEFF") ? script.substring(1) : script;

        for (int i = 0; i < conteudo.length(); i++) {
            char c = conteudo.charAt(i);
            char proximo = i + 1 < conteudo.length() ? conteudo.charAt(i + 1) : '\0';

            if (emComentarioLinha) {
                if (c == '\n') {
                    emComentarioLinha = false;
                }
                continue;
            }
            if (emComentarioBloco) {
                if (c == '*' && proximo == '/') {
                    emComentarioBloco = false;
                    i++;
                }
                continue;
            }
            if (emString) {
                atual.append(c);
                if (c == '\'') {
                    if (proximo == '\'') {
                        atual.append(proximo);
                        i++;
                    } else {
                        emString = false;
                    }
                }
                continue;
            }
            if (emIdentificador) {
                atual.append(c);
                if (c == '"') {
                    if (proximo == '"') {
                        atual.append(proximo);
                        i++;
                    } else {
                        emIdentificador = false;
                    }
                }
                continue;
            }

            if (c == '-' && proximo == '-') {
                emComentarioLinha = true;
                i++;
            } else if (c == '/' && proximo == '*') {
                emComentarioBloco = true;
                i++;
            } else if (c == '\'') {
                emString = true;
                atual.append(c);
            } else if (c == '"') {
                emIdentificador = true;
                atual.append(c);
            } else if (c == ';') {
                adicionarComando(comandos, atual);
            } else {
                atual.append(c);
            }
        }
        adicionarComando(comandos, atual);
        return comandos;
    }

    private static void adicionarComando(List<String> comandos, StringBuilder acumulador) {
        String comando = acumulador.toString().trim();
        if (!comando.isEmpty()) {
            comandos.add(comando);
        }
        acumulador.setLength(0);
    }
}
