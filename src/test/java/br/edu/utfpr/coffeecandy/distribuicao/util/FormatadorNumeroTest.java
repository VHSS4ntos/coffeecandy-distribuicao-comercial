package br.edu.utfpr.coffeecandy.distribuicao.util;

import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Conversão de números no padrão brasileiro")
class FormatadorNumeroTest {

    @ParameterizedTest
    @CsvSource({
            "'1.234,56', 1234.56",
            "'1234,56', 1234.56",
            "'0,50', 0.50",
            "'5,5', 5.50",
            "'1234.56', 1234.56",
            "'0.50', 0.50",
            "'1.234', 1234.00",
            "'1.234.567', 1234567.00",
            "'R$ 1.234,56', 1234.56",
            "'5%', 5.00",
            "'1234', 1234.00"
    })
    @DisplayName("interpreta os formatos aceitos sem ambiguidade")
    void interpretaFormatos(String texto, String esperado) throws Exception {
        BigDecimal valor = FormatadorNumero.converter(texto, "valor", true);

        assertEquals(0, new BigDecimal(esperado).compareTo(valor), texto + " -> " + valor);
    }

    @Test
    @DisplayName("\"1.234\" é mil duzentos e trinta e quatro, não 1,23")
    void pontoDeMilharNaoViraDecimal() throws Exception {
        assertEquals(new BigDecimal("1234.00"), FormatadorNumero.converter("1.234", "valor", true));
    }

    @Test
    @DisplayName("arredonda para 2 casas com HALF_UP")
    void arredonda() throws Exception {
        assertEquals(new BigDecimal("5.56"), FormatadorNumero.converter("5,555", "valor", true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1,2,3", "1.2.3", "12,34.56", "1,", ",50", ".", "-", "1 234"})
    @DisplayName("rejeita entradas malformadas")
    void rejeitaEntradasInvalidas(String texto) {
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> FormatadorNumero.converter(texto, "precoUnitario", true));

        assertEquals("precoUnitario", erro.getCampo());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("campo opcional vazio retorna nulo")
    void opcionalVazioRetornaNulo(String texto) throws Exception {
        assertNull(FormatadorNumero.converter(texto, "desconto", false));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("campo obrigatório vazio gera erro")
    void obrigatorioVazioGeraErro(String texto) {
        assertEquals("precoUnitario",
                assertThrows(ValidacaoException.class,
                        () -> FormatadorNumero.converter(texto, "precoUnitario", true)).getCampo());
    }
}
