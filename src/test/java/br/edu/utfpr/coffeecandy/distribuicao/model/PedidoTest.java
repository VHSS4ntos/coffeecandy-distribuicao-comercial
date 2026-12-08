package br.edu.utfpr.coffeecandy.distribuicao.model;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Regras do pedido")
class PedidoTest {

    private Produto produtoA;
    private Produto produtoB;
    private Representante representante;

    @BeforeEach
    void prepararDados() {
        produtoA = produto("A-001", "Produto A", "10.00");
        produtoB = produto("B-001", "Produto B", "20.00");

        representante = new Representante();
        representante.setNome("Representante de teste");
        representante.setCpf("90709836481");
        representante.setPercentualComissao(new BigDecimal("5.00"));
    }

    private static Produto produto(String codigo, String descricao, String preco) {
        Produto produto = new Produto();
        produto.setCodigo(codigo);
        produto.setDescricao(descricao);
        produto.setPrecoUnitario(new BigDecimal(preco));
        return produto;
    }

    @Test
    @DisplayName("soma itens, descontos e total")
    void calculaTotais() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.setRepresentante(representante);
        pedido.adicionarItem(produtoA, 2, BigDecimal.ZERO);
        pedido.adicionarItem(produtoB, 1, new BigDecimal("10"));

        assertEquals(new BigDecimal("40.00"), pedido.calcularTotalBruto());
        assertEquals(new BigDecimal("2.00"), pedido.calcularTotalDescontos());
        assertEquals(new BigDecimal("38.00"), pedido.calcularTotal());
        assertEquals(new BigDecimal("1.90"), pedido.calcularComissao());
    }

    @Test
    @DisplayName("repetir o mesmo produto soma a quantidade")
    void somaQuantidadeDoMesmoProduto() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.adicionarItem(produtoA, 2, BigDecimal.ZERO);
        pedido.adicionarItem(produtoA, 3, BigDecimal.ZERO);

        assertEquals(1, pedido.getItens().size());
        assertEquals(5, pedido.getItens().get(0).getQuantidade());
        assertEquals(new BigDecimal("50.00"), pedido.calcularTotal());
    }

    @Test
    @DisplayName("rejeita quantidade menor ou igual a zero")
    void rejeitaQuantidadeInvalida() {
        Pedido pedido = new Pedido();

        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> pedido.adicionarItem(produtoA, 0, BigDecimal.ZERO));
        assertEquals("quantidade", erro.getCampo());
    }

    @Test
    @DisplayName("rejeita desconto negativo ou maior que 99,99%")
    void rejeitaDescontoInvalido() {
        Pedido pedido = new Pedido();

        assertEquals("desconto", assertThrows(ValidacaoException.class,
                () -> pedido.adicionarItem(produtoA, 1, new BigDecimal("-0.01"))).getCampo());
        assertEquals("desconto", assertThrows(ValidacaoException.class,
                () -> pedido.adicionarItem(produtoA, 1, new BigDecimal("100"))).getCampo());
    }

    @Test
    @DisplayName("rejeita produto inativo ou sem preço")
    void rejeitaProdutoInativoOuSemPreco() {
        Pedido pedido = new Pedido();
        Produto inativo = produto("C-001", "Inativo", "5.00");
        inativo.setAtivo(false);
        Produto semPreco = produto("D-001", "Sem preço", "5.00");
        semPreco.setPrecoUnitario(null);

        assertThrows(NegocioException.class, () -> pedido.adicionarItem(inativo, 1, BigDecimal.ZERO));
        assertThrows(NegocioException.class, () -> pedido.adicionarItem(semPreco, 1, BigDecimal.ZERO));
    }

    @Test
    @DisplayName("não permite faturar pedido sem itens")
    void naoFaturaPedidoVazio() {
        Pedido pedido = new Pedido();
        pedido.setRepresentante(representante);

        assertThrows(NegocioException.class, () -> pedido.faturar(LocalDate.now()));
    }

    @Test
    @DisplayName("valida a data de faturamento")
    void validaDataDeFaturamento() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.setDataPedido(LocalDate.now());
        pedido.adicionarItem(produtoA, 1, BigDecimal.ZERO);
        pedido.setRepresentante(representante);

        assertThrows(ValidacaoException.class, () -> pedido.faturar(null));
        assertThrows(ValidacaoException.class,
                () -> pedido.faturar(LocalDate.now().minusDays(1)));
        assertThrows(ValidacaoException.class,
                () -> pedido.faturar(LocalDate.now().plusDays(1)));
    }

    @Test
    @DisplayName("congela o percentual de comissão no faturamento")
    void congelaPercentualNoFaturamento() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.setRepresentante(representante);
        pedido.adicionarItem(produtoA, 10, BigDecimal.ZERO);

        assertNull(pedido.getPercentualComissao());

        pedido.faturar(LocalDate.now());

        assertEquals(StatusPedido.FATURADO, pedido.getStatus());
        assertEquals(new BigDecimal("5.00"), pedido.getPercentualComissao());
        assertEquals(new BigDecimal("5.00"), pedido.calcularComissao());

        representante.setPercentualComissao(new BigDecimal("50.00"));

        assertEquals(new BigDecimal("5.00"), pedido.calcularComissao(),
                "comissão histórica não pode mudar após alterar o cadastro");
    }

    @Test
    @DisplayName("usa o percentual reconstruído do banco nos pedidos faturados")
    void usaPercentualReconstruido() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.setRepresentante(representante);
        pedido.adicionarItem(produtoA, 10, BigDecimal.ZERO);

        Pedido reconstruido = new Pedido(1L, null, representante, LocalDate.now(), LocalDate.now(),
                StatusPedido.FATURADO, null, new BigDecimal("7.00"), pedido.getItens());

        assertEquals(new BigDecimal("7.00"), reconstruido.calcularComissao());
    }

    @Test
    @DisplayName("cancela pedido aberto e bloqueia alterações posteriores")
    void cancelaEBloqueiaAlteracoes() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.adicionarItem(produtoA, 1, BigDecimal.ZERO);

        pedido.cancelar();

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        assertThrows(NegocioException.class, () -> pedido.adicionarItem(produtoB, 1, BigDecimal.ZERO));
        assertThrows(NegocioException.class, () -> pedido.faturar(LocalDate.now()));
        assertThrows(NegocioException.class, () -> pedido.cancelar());
    }

    @Test
    @DisplayName("não fatura pedido já faturado")
    void naoFaturaDuasVezes() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.setRepresentante(representante);
        pedido.adicionarItem(produtoA, 1, BigDecimal.ZERO);
        pedido.faturar(LocalDate.now());

        assertThrows(NegocioException.class, () -> pedido.faturar(LocalDate.now()));
    }

    @Test
    @DisplayName("lista de itens é somente leitura")
    void listaDeItensSomenteLeitura() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.adicionarItem(produtoA, 1, BigDecimal.ZERO);

        List<ItemPedido> itens = pedido.getItens();

        assertThrows(UnsupportedOperationException.class,
                () -> itens.add(new ItemPedido(null, produtoB, 1, BigDecimal.TEN, BigDecimal.ZERO)));
    }

    @Test
    @DisplayName("comissão é zero sem representante")
    void comissaoZeroSemRepresentante() throws NegocioException {
        Pedido pedido = new Pedido();
        pedido.adicionarItem(produtoA, 1, BigDecimal.ZERO);

        assertEquals(new BigDecimal("0.00"), pedido.calcularComissao());
    }
}
