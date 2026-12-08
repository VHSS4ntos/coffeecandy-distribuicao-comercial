package br.edu.utfpr.coffeecandy.distribuicao.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Cálculos do item de pedido")
class ItemPedidoTest {

    private Produto produto;

    @BeforeEach
    void prepararProduto() {
        produto = new Produto();
        produto.setCodigo("P-001");
        produto.setDescricao("Produto de teste");
        produto.setPrecoUnitario(new BigDecimal("19.90"));
    }

    @Test
    @DisplayName("calcula valor bruto e subtotal sem desconto")
    void calculaSemDesconto() {
        ItemPedido item = new ItemPedido(null, produto, 2, new BigDecimal("19.90"), BigDecimal.ZERO);

        assertEquals(new BigDecimal("39.80"), item.calcularValorBruto());
        assertEquals(new BigDecimal("39.80"), item.calcularSubtotal());
        assertEquals(new BigDecimal("0.00"), item.calcularValorDesconto());
    }

    @Test
    @DisplayName("aplica desconto percentual ao subtotal")
    void calculaComDesconto() {
        ItemPedido item = new ItemPedido(null, produto, 3, new BigDecimal("10.00"), new BigDecimal("10"));

        assertEquals(new BigDecimal("30.00"), item.calcularValorBruto());
        assertEquals(new BigDecimal("27.00"), item.calcularSubtotal());
        assertEquals(new BigDecimal("3.00"), item.calcularValorDesconto());
    }

    @Test
    @DisplayName("arredonda o subtotal com HALF_UP para 2 casas")
    void arredondaSubtotal() {
        ItemPedido item = new ItemPedido(null, produto, 1, new BigDecimal("0.05"), new BigDecimal("50"));

        assertEquals(new BigDecimal("0.03"), item.calcularSubtotal());
        assertEquals(new BigDecimal("0.02"), item.calcularValorDesconto());
    }

    @Test
    @DisplayName("trata desconto nulo como zero")
    void descontoNuloViraZero() {
        ItemPedido item = new ItemPedido(null, produto, 1, new BigDecimal("10.00"), null);

        assertEquals(new BigDecimal("0.00"), item.getPercentualDesconto());
        assertEquals(new BigDecimal("10.00"), item.calcularSubtotal());
    }

    @Test
    @DisplayName("copia o preço do produto no momento da criação")
    void copiaPrecoDoProduto() {
        ItemPedido item = new ItemPedido(null, produto, 1, produto.getPrecoUnitario(), BigDecimal.ZERO);

        produto.setPrecoUnitario(new BigDecimal("99.99"));

        assertEquals(new BigDecimal("19.90"), item.getPrecoUnitario());
        assertEquals(new BigDecimal("19.90"), item.calcularSubtotal());
    }

    @Test
    @DisplayName("arredonda o preço unitário informado para 2 casas")
    void normalizaPrecoUnitario() {
        ItemPedido item = new ItemPedido(null, produto, 1, new BigDecimal("10.555"), BigDecimal.ZERO);

        assertEquals(new BigDecimal("10.56"), item.getPrecoUnitario());
    }
}
