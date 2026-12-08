package br.edu.utfpr.coffeecandy.distribuicao.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Regras do representante")
class RepresentanteTest {

    @Test
    @DisplayName("calcula comissão percentual com arredondamento HALF_UP")
    void calculaComissao() {
        Representante representante = new Representante();
        representante.setPercentualComissao(new BigDecimal("4.50"));

        assertEquals(new BigDecimal("5.56"), representante.calcularComissao(new BigDecimal("123.45")));
    }

    @Test
    @DisplayName("comissão é zero quando valor ou percentual é nulo")
    void comissaoZeroQuandoDadosAusentes() {
        Representante representante = new Representante();
        representante.setPercentualComissao(new BigDecimal("5"));

        assertEquals(new BigDecimal("0.00"), representante.calcularComissao(null));

        representante.setPercentualComissao(null);

        assertEquals(new BigDecimal("0.00"), representante.calcularComissao(new BigDecimal("100")));
    }

    @Test
    @DisplayName("atende apenas clientes do mesmo setor")
    void atendeApenasMesmoSetor() {
        Setor oeste = new Setor("Oeste", "Região Oeste");
        Setor norte = new Setor("Norte", "Região Norte");

        Cliente clienteOeste = new Cliente();
        clienteOeste.setSetor(oeste);

        Cliente clienteNorte = new Cliente();
        clienteNorte.setSetor(norte);

        Representante representante = new Representante();
        representante.setSetor(oeste);

        assertTrue(representante.atendeCliente(clienteOeste));
        assertFalse(representante.atendeCliente(clienteNorte));
        assertFalse(representante.atendeCliente(null));
        assertFalse(new Representante().atendeCliente(clienteOeste));
    }
}
