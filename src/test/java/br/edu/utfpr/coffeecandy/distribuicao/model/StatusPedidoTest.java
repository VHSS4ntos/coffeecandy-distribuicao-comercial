package br.edu.utfpr.coffeecandy.distribuicao.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Transições de status do pedido")
class StatusPedidoTest {

    @Test
    @DisplayName("ABERTO pode ir para FATURADO ou CANCELADO")
    void abertoPodeFaturarOuCancelar() {
        assertTrue(StatusPedido.ABERTO.podeMudarPara(StatusPedido.FATURADO));
        assertTrue(StatusPedido.ABERTO.podeMudarPara(StatusPedido.CANCELADO));
        assertFalse(StatusPedido.ABERTO.podeMudarPara(StatusPedido.ABERTO));
    }

    @ParameterizedTest
    @EnumSource(StatusPedido.class)
    @DisplayName("FATURADO é final e não muda para nenhum status")
    void faturadoEhFinal(StatusPedido destino) {
        assertFalse(StatusPedido.FATURADO.podeMudarPara(destino));
    }

    @ParameterizedTest
    @EnumSource(StatusPedido.class)
    @DisplayName("CANCELADO é final e não muda para nenhum status")
    void canceladoEhFinal(StatusPedido destino) {
        assertFalse(StatusPedido.CANCELADO.podeMudarPara(destino));
    }

    @Test
    @DisplayName("somente ABERTO permite alteração")
    void somenteAbertoEhAlteravel() {
        assertTrue(StatusPedido.ABERTO.permiteAlteracao());
        assertFalse(StatusPedido.FATURADO.permiteAlteracao());
        assertFalse(StatusPedido.CANCELADO.permiteAlteracao());
    }
}
