package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;

/**
 * Modelo de tabela para exibição de {@link Produto}.
 *
 * @author Equipe CoffeeCandy
 */
public class ProdutoTableModel extends EntidadeTableModel<Produto> {

    private static final long serialVersionUID = 1L;

    public ProdutoTableModel() {
        super("Código", "Descrição", "Fornecedor", "Preço Unitário", "Cadastro", "Situação");
    }

    @Override
    protected Object obterValorColuna(Produto p, int coluna) {
        return switch (coluna) {
            case 0 -> p.getCodigo();
            case 1 -> p.getDescricao();
            case 2 -> p.getFornecedor() != null ? p.getFornecedor().getNomeFantasia() : "";
            case 3 -> FormatadorNumero.formatarMoeda(p.getPrecoUnitario());
            case 4 -> ConversorData.formatar(p.getDataCadastro());
            case 5 -> p.isAtivo() ? "Ativo" : "Inativo";
            default -> "";
        };
    }
}
