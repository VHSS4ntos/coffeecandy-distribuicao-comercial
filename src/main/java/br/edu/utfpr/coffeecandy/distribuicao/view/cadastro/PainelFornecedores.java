package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.FornecedorController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.FornecedorTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.SwingConstants;

/**
 * Painel de manutenção de {@link Fornecedor}.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelFornecedores extends PainelCadastroBase<Fornecedor> {

    private static final long serialVersionUID = 1L;

    private final transient FornecedorController controller;

    public PainelFornecedores(FornecedorController controller) {
        super("Fornecedores",
                "Indústrias e parceiros comerciais representados pela distribuidora.",
                controller, new FornecedorTableModel());
        this.controller = controller;
        configurarColunas();
    }

    private void configurarColunas() {
        getTabela().getColumnModel().getColumn(0).setMaxWidth(60);
        getTabela().getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        getTabela().getColumnModel().getColumn(1).setPreferredWidth(155);
        getTabela().getColumnModel().getColumn(2).setPreferredWidth(235);
        getTabela().getColumnModel().getColumn(3).setMinWidth(150);
        getTabela().getColumnModel().getColumn(3).setPreferredWidth(155);
        getTabela().getColumnModel().getColumn(4).setPreferredWidth(175);
        getTabela().getColumnModel().getColumn(5).setMinWidth(122);
        getTabela().getColumnModel().getColumn(5).setPreferredWidth(130);
        getTabela().getColumnModel().getColumn(6).setMinWidth(92);
        getTabela().getColumnModel().getColumn(6).setMaxWidth(100);
        getTabela().getColumnModel().getColumn(6).setCellRenderer(TemaVisual.renderizadorStatus());
    }

    @Override
    protected boolean abrirDialogoCadastro(Fornecedor entidade) {
        DialogFornecedor dialog = new DialogFornecedor(obterJanelaPai(), controller, entidade);
        dialog.setVisible(true);
        return dialog.isConfirmado();
    }
}
