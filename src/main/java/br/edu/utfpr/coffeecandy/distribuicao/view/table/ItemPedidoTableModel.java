package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.ItemPedido;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;

/**
 * Modelo de tabela para exibição dos itens ({@link ItemPedido}) de um pedido.
 *
 * @author Equipe CoffeeCandy
 */
public class ItemPedidoTableModel extends EntidadeTableModel<ItemPedido> {

    private static final long serialVersionUID = 1L;

    public ItemPedidoTableModel() {
        super("Código", "Produto", "Fornecedor", "Qtd.", "Preço Unit.",
                "Valor Bruto", "Desc. (%)", "Subtotal");
    }

    @Override
    protected Object obterValorColuna(ItemPedido item, int coluna) {
        return switch (coluna) {
            case 0 -> item.getProduto().getCodigo();
            case 1 -> item.getProduto().getDescricao();
            case 2 -> item.getFornecedor() != null ? item.getFornecedor().getNomeFantasia() : "";
            case 3 -> item.getQuantidade();
            case 4 -> FormatadorNumero.formatarMoeda(item.getPrecoUnitario());
            case 5 -> FormatadorNumero.formatarMoeda(item.calcularValorBruto());
            case 6 -> FormatadorNumero.formatarPercentual(item.getPercentualDesconto());
            case 7 -> FormatadorNumero.formatarMoeda(item.calcularSubtotal());
            default -> "";
        };
    }
}
