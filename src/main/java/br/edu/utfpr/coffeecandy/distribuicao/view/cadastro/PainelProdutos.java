package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.ProdutoController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.ProdutoTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.SwingConstants;

/**
 * Painel de manutenção de {@link Produto}.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelProdutos extends PainelCadastroBase<Produto> {

    private static final long serialVersionUID = 1L;

    private final transient ProdutoController controller;

    public PainelProdutos(ProdutoController controller) {
        super("Catálogo de Produtos",
                "Produtos comercializados, tabela de preços atual e vínculo com fornecedores.",
                controller, new ProdutoTableModel());
        this.controller = controller;
        configurarColunas();
    }

    private void configurarColunas() {
        getTabela().getColumnModel().getColumn(0).setMinWidth(90);
        getTabela().getColumnModel().getColumn(0).setMaxWidth(105);
        getTabela().getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.CENTER, TemaVisual.COR_PRIMARIA));
        getTabela().getColumnModel().getColumn(1).setPreferredWidth(310);
        getTabela().getColumnModel().getColumn(2).setPreferredWidth(180);
        getTabela().getColumnModel().getColumn(3).setMinWidth(115);
        getTabela().getColumnModel().getColumn(3).setPreferredWidth(130);
        getTabela().getColumnModel().getColumn(3)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_TEXTO));
        getTabela().getColumnModel().getColumn(4).setMinWidth(95);
        getTabela().getColumnModel().getColumn(4).setMaxWidth(110);
        getTabela().getColumnModel().getColumn(4)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        getTabela().getColumnModel().getColumn(5).setMinWidth(92);
        getTabela().getColumnModel().getColumn(5).setMaxWidth(100);
        getTabela().getColumnModel().getColumn(5).setCellRenderer(TemaVisual.renderizadorStatus());
    }

    @Override
    protected boolean abrirDialogoCadastro(Produto entidade) {
        DialogProduto dialog = new DialogProduto(obterJanelaPai(), controller, entidade);
        dialog.setVisible(true);
        return dialog.isConfirmado();
    }
}
