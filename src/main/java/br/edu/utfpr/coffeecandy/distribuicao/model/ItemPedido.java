package br.edu.utfpr.coffeecandy.distribuicao.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Item de um {@link Pedido}: um produto com quantidade, preço e desconto.
 *
 * <p>O preço unitário é <b>copiado do produto</b> no momento em que o item é
 * criado. Assim, se o preço do produto mudar depois, os pedidos antigos não
 * são afetados.</p>
 *
 * <p>Fórmula do subtotal: {@code quantidade × precoUnitario × (1 − desconto/100)},
 * arredondado para 2 casas decimais (HALF_UP).</p>
 *
 * @author Equipe CoffeeCandy
 */
public class ItemPedido {

    /** Escala (casas decimais) dos valores monetários. */
    public static final int ESCALA_MOEDA = 2;
    private static final BigDecimal CEM = new BigDecimal("100");

    private Long id;
    private final Produto produto;
    private int quantidade;
    private final BigDecimal precoUnitario;  // Roteiro Marco/Victor: preço copiado no item preserva o valor praticado na venda.
    private final BigDecimal percentualDesconto;

    /**
     * Cria um novo item, copiando o preço atual do produto.
     * Deve ser chamado por {@link Pedido#adicionarItem(Produto, int, BigDecimal)},
     * que faz as validações.
     *
     * @param produto            produto vendido
     * @param quantidade         quantidade vendida
     * @param percentualDesconto desconto em percentual (0 a 99,99)
     */
    ItemPedido(Produto produto, int quantidade, BigDecimal percentualDesconto) {
        this(null, produto, quantidade, produto.getPrecoUnitario(), percentualDesconto);
    }

    /**
     * Reconstrói um item já existente, com os valores gravados no banco de dados.
     * Usado pela camada DAO.
     *
     * @param id                 identificador do item
     * @param produto            produto vendido
     * @param quantidade         quantidade vendida
     * @param precoUnitario      preço praticado no momento da venda
     * @param percentualDesconto desconto concedido
     */
    public ItemPedido(Long id, Produto produto, int quantidade, BigDecimal precoUnitario,
                      BigDecimal percentualDesconto) {
        this.id = id;
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario.setScale(ESCALA_MOEDA, RoundingMode.HALF_UP);  // Roteiro Marco: BigDecimal com escala 2 e HALF_UP evita erro de centavo.
        this.percentualDesconto = percentualDesconto == null
                ? BigDecimal.ZERO.setScale(ESCALA_MOEDA)
                : percentualDesconto.setScale(ESCALA_MOEDA, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produto getProduto() {
        return produto;
    }

    /**
     * Retorna o fornecedor do item, obtido a partir do produto.
     *
     * @return fornecedor do produto
     */
    public Fornecedor getFornecedor() {
        return produto.getFornecedor();
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public BigDecimal getPercentualDesconto() {
        return percentualDesconto;
    }

    /**
     * Soma uma quantidade à já existente. Usado quando o mesmo produto é
     * adicionado novamente ao pedido.
     *
     * @param quantidadeAdicional quantidade a acrescentar (positiva)
     */
    void somarQuantidade(int quantidadeAdicional) {
        this.quantidade += quantidadeAdicional;
    }

    /**
     * Calcula o valor bruto do item (sem desconto).
     *
     * @return quantidade × preço unitário
     */
    public BigDecimal calcularValorBruto() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade))
                .setScale(ESCALA_MOEDA, RoundingMode.HALF_UP);
    }

    /**
     * Calcula o subtotal do item, já com o desconto aplicado.
     *
     * @return subtotal arredondado para 2 casas decimais
     */
    public BigDecimal calcularSubtotal() {
        BigDecimal fator = CEM.subtract(percentualDesconto);
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade))
                .multiply(fator)
                .divide(CEM, ESCALA_MOEDA, RoundingMode.HALF_UP);
    }

    /**
     * Calcula o valor do desconto concedido no item.
     *
     * @return valor bruto menos o subtotal
     */
    public BigDecimal calcularValorDesconto() {
        return calcularValorBruto().subtract(calcularSubtotal());
    }
}
