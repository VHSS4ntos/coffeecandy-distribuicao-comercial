package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.SetorController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.SetorTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.SwingConstants;

/**
 * Painel de manutenção de {@link Setor}.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelSetores extends PainelCadastroBase<Setor> {

    private static final long serialVersionUID = 1L;

    private final transient SetorController controller;

    public PainelSetores(SetorController controller) {
        super("Setores Comerciais",
                "Regiões geográficas atendidas pelos representantes e vinculadas aos clientes.",
                controller, new SetorTableModel());
        this.controller = controller;
        configurarColunas();
    }

    private void configurarColunas() {
        getTabela().getColumnModel().getColumn(0).setMaxWidth(70);
        getTabela().getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        getTabela().getColumnModel().getColumn(1).setPreferredWidth(200);
        getTabela().getColumnModel().getColumn(2).setPreferredWidth(420);
        getTabela().getColumnModel().getColumn(3).setMaxWidth(110);
        getTabela().getColumnModel().getColumn(3).setCellRenderer(TemaVisual.renderizadorStatus());
    }

    @Override
    protected boolean abrirDialogoCadastro(Setor entidade) {
        DialogSetor dialog = new DialogSetor(obterJanelaPai(), controller, entidade);
        dialog.setVisible(true);
        return dialog.isConfirmado();
    }
}
