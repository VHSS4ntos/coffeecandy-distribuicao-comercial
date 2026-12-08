package br.edu.utfpr.coffeecandy.distribuicao.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Validador de CPF/CNPJ")
class ValidadorDocumentoTest {

    @ParameterizedTest
    @ValueSource(strings = {"90709836481", "907.098.364-81", "87526238158", "37168330535"})
    @DisplayName("aceita CPFs com dígitos verificadores corretos")
    void aceitaCpfValido(String cpf) {
        assertTrue(ValidadorDocumento.isCpfValido(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "11111111111",
            "00000000000",
            "12345678900",
            "90709836482",
            "9070983648",
            "907098364811"
    })
    @DisplayName("rejeita CPFs inválidos, repetidos ou com tamanho errado")
    void rejeitaCpfInvalido(String cpf) {
        assertFalse(ValidadorDocumento.isCpfValido(cpf));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("rejeita CPF nulo ou vazio")
    void rejeitaCpfNuloOuVazio(String cpf) {
        assertFalse(ValidadorDocumento.isCpfValido(cpf));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "04879698000118",
            "04.879.698/0001-18",
            "65754405000160",
            "16882907000161",
            "45932069000191"
    })
    @DisplayName("aceita CNPJs com dígitos verificadores corretos")
    void aceitaCnpjValido(String cnpj) {
        assertTrue(ValidadorDocumento.isCnpjValido(cnpj));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000000000",
            "11111111111111",
            "04879698000119",
            "0487969800011",
            "048796980001181"
    })
    @DisplayName("rejeita CNPJs inválidos, repetidos ou com tamanho errado")
    void rejeitaCnpjInvalido(String cnpj) {
        assertFalse(ValidadorDocumento.isCnpjValido(cnpj));
    }

    @Test
    @DisplayName("remove toda a pontuação")
    void somenteDigitos() {
        assertEquals("90709836481", ValidadorDocumento.somenteDigitos("907.098.364-81"));
        assertEquals("04879698000118", ValidadorDocumento.somenteDigitos("04.879.698/0001-18"));
        assertEquals("", ValidadorDocumento.somenteDigitos(null));
    }

    @Test
    @DisplayName("formata CPF e CNPJ")
    void formataDocumentos() {
        assertEquals("907.098.364-81", ValidadorDocumento.formatarCpf("90709836481"));
        assertEquals("04.879.698/0001-18", ValidadorDocumento.formatarCnpj("04879698000118"));
    }

    @Test
    @DisplayName("devolve o valor original quando o tamanho não permite formatar")
    void naoFormataTamanhoInvalido() {
        assertEquals("123", ValidadorDocumento.formatarCpf("123"));
        assertEquals("123", ValidadorDocumento.formatarCnpj("123"));
        assertEquals("", ValidadorDocumento.formatarCpf(null));
        assertEquals("", ValidadorDocumento.formatarCnpj(null));
    }
}
