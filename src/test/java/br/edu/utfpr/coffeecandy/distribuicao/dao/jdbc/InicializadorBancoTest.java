package br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Divisão de scripts SQL")
class InicializadorBancoTest {  // Roteiro Victor: cobre literais, aspas escapadas e comentários do parser SQL.

    @Test
    @DisplayName("não divide ponto e vírgula dentro de literal de texto")
    void preservaPontoEVirgulaEmString() {
        List<String> comandos = InicializadorBanco.dividirComandos(
                "INSERT INTO produto (observacoes) VALUES ('Promo; verão');\nSELECT 1;");

        assertEquals(2, comandos.size());
        assertTrue(comandos.get(0).contains("'Promo; verão'"), comandos.get(0));
        assertEquals("SELECT 1", comandos.get(1));
    }

    @Test
    @DisplayName("trata aspas simples escapadas com duplicação")
    void preservaAspasEscapadas() {
        List<String> comandos = InicializadorBanco.dividirComandos(
                "INSERT INTO t VALUES ('it''s; ok', 1); SELECT 2;");

        assertEquals(2, comandos.size());
        assertTrue(comandos.get(0).contains("'it''s; ok'"), comandos.get(0));
    }

    @Test
    @DisplayName("ignora comentários de linha e de bloco com ponto e vírgula")
    void ignoraComentarios() {
        List<String> comandos = InicializadorBanco.dividirComandos("""
                -- comentário; com ponto e vírgula
                /* bloco; também;
                   com várias linhas */
                SELECT 1;
                SELECT 2; -- fim; do script
                """);

        assertEquals(2, comandos.size());
        assertEquals("SELECT 1", comandos.get(0));
        assertEquals("SELECT 2", comandos.get(1));
    }

    @Test
    @DisplayName("respeita ponto e vírgula dentro de identificador entre aspas duplas")
    void preservaIdentificadorComAspas() {
        List<String> comandos = InicializadorBanco.dividirComandos(
                "CREATE TABLE \"t;1\" (id INT); SELECT 1 FROM \"t;1\";");

        assertEquals(2, comandos.size());
        assertTrue(comandos.get(0).contains("\"t;1\""), comandos.get(0));
    }

    @Test
    @DisplayName("ignora trechos vazios e comentário final")
    void ignoraTrechosVazios() {
        List<String> comandos = InicializadorBanco.dividirComandos("; ;\n-- só comentário\n;");

        assertTrue(comandos.isEmpty());
    }
}
