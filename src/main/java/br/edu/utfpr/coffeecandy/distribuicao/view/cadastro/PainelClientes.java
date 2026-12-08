package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.ClienteController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.ClienteTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.SwingConstants;

/**
 * Painel de manutenção de {@link Cliente}.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelClientes extends PainelCadastroBase<Cliente> {

    private static final long serialVersionUID = 1L;

    private final transient ClienteController controller;

    public PainelClientes(ClienteController controller) {
        super("Clientes",
                "Carteira de clientes compradores organizados por setor comercial.",
                controller, new ClienteTableModel());
        this.controller = controller;
        configurarColunas();
    }

    private void configurarColunas() {
        getTabela().getColumnModel().getColumn(0).setMinWidth(95);
        getTabela().getColumnModel().getColumn(0).setMaxWidth(108);
        getTabela().getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.CENTER, TemaVisual.COR_PRIMARIA));
        getTabela().getColumnModel().getColumn(1).setPreferredWidth(195);
        getTabela().getColumnModel().getColumn(2).setMinWidth(122);
        getTabela().getColumnModel().getColumn(2).setPreferredWidth(128);
        getTabela().getColumnModel().getColumn(3).setPreferredWidth(155);
        getTabela().getColumnModel().getColumn(4).setPreferredWidth(155);
        getTabela().getColumnModel().getColumn(5).setMinWidth(122);
        getTabela().getColumnModel().getColumn(5).setPreferredWidth(128);
        getTabela().getColumnModel().getColumn(6).setMinWidth(92);
        getTabela().getColumnModel().getColumn(6).setMaxWidth(104);
        getTabela().getColumnModel().getColumn(6)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        getTabela().getColumnModel().getColumn(7).setMinWidth(92);
        getTabela().getColumnModel().getColumn(7).setMaxWidth(100);
        getTabela().getColumnModel().getColumn(7).setCellRenderer(TemaVisual.renderizadorStatus());
    }

    @Override
    protected boolean abrirDialogoCadastro(Cliente entidade) {
        DialogCliente dialog = new DialogCliente(obterJanelaPai(), controller, entidade);
        dialog.setVisible(true);
        return dialog.isConfirmado();
    }
}
