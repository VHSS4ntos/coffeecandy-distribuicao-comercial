package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.RepresentanteController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.RepresentanteTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.SwingConstants;

/**
 * Painel de manutenção de {@link Representante}.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelRepresentantes extends PainelCadastroBase<Representante> {

    private static final long serialVersionUID = 1L;

    private final transient RepresentanteController controller;

    public PainelRepresentantes(RepresentanteController controller) {
        super("Representantes Comerciais",
                "Equipe de vendas, setores de atuação e percentuais de comissão.",
                controller, new RepresentanteTableModel());
        this.controller = controller;
        configurarColunas();
    }

    private void configurarColunas() {
        getTabela().getColumnModel().getColumn(0).setMaxWidth(60);
        getTabela().getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        getTabela().getColumnModel().getColumn(1).setPreferredWidth(210);
        getTabela().getColumnModel().getColumn(2).setMinWidth(122);
        getTabela().getColumnModel().getColumn(2).setPreferredWidth(130);
        getTabela().getColumnModel().getColumn(3).setPreferredWidth(165);
        getTabela().getColumnModel().getColumn(4).setMinWidth(90);
        getTabela().getColumnModel().getColumn(4).setMaxWidth(105);
        getTabela().getColumnModel().getColumn(4)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_PRIMARIA));
        getTabela().getColumnModel().getColumn(5).setMinWidth(122);
        getTabela().getColumnModel().getColumn(5).setPreferredWidth(130);
        getTabela().getColumnModel().getColumn(6).setMinWidth(95);
        getTabela().getColumnModel().getColumn(6).setMaxWidth(108);
        getTabela().getColumnModel().getColumn(6)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        getTabela().getColumnModel().getColumn(7).setMinWidth(92);
        getTabela().getColumnModel().getColumn(7).setMaxWidth(100);
        getTabela().getColumnModel().getColumn(7).setCellRenderer(TemaVisual.renderizadorStatus());
    }

    @Override
    protected boolean abrirDialogoCadastro(Representante entidade) {
        DialogRepresentante dialog = new DialogRepresentante(obterJanelaPai(), controller, entidade);
        dialog.setVisible(true);
        return dialog.isConfirmado();
    }
}
