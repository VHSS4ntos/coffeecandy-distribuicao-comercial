package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.ProdutoController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.Mascara;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;
import com.toedter.calendar.JDateChooser;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.List;

/**
 * Formulário modal para inclusão e alteração de {@link Produto}.
 *
 * @author Equipe CoffeeCandy
 */
public final class DialogProduto extends DialogFormularioBase {

    private static final long serialVersionUID = 1L;

    private final transient ProdutoController controller;
    private final transient Produto produto;

    private final JTextField txtCodigo = TemaVisual.criarCampoTexto(12, "Ex.: DP-001");
    private final JTextField txtDescricao = TemaVisual.criarCampoTexto(
            26, "Ex.: Café Torrado e Moído 500 g");
    private final JTextField txtPreco = TemaVisual.criarCampoMascarado(Mascara.DECIMAL, 12);  // Roteiro Victor: preço editável com máscara decimal; pedidos antigos mantêm o preço copiado.
    private final JComboBox<Fornecedor> cmbFornecedor = new JComboBox<>();
    private final JDateChooser dtCadastro = TemaVisual.criarSeletorData();
    private final JTextArea txtObservacoes = TemaVisual.criarAreaTexto(
            3, 28, "Detalhes do produto, embalagem, validade...");
    private final JCheckBox chkAtivo = new JCheckBox("Cadastro ativo");

    public DialogProduto(Window pai, ProdutoController controller, Produto existente) {
        super(pai, existente == null ? "Novo Produto" : "Editar Produto");
        this.controller = controller;
        this.produto = existente == null ? criarNovoPadrao() : copiar(existente);

        JPanel form = new JPanel(new GridBagLayout());
        cmbFornecedor.setFont(TemaVisual.FONTE_PADRAO);
        chkAtivo.setOpaque(false);
        chkAtivo.setFont(TemaVisual.FONTE_PADRAO);

        txtObservacoes.setFont(TemaVisual.FONTE_PADRAO);
        txtObservacoes.setLineWrap(true);
        txtObservacoes.setWrapStyleWord(true);
        JScrollPane scrollObs = new JScrollPane(txtObservacoes);
        TemaVisual.estilizarBordaCampo(scrollObs);

        form.add(TemaVisual.criarRotulo("Código *:"), criarGbc(0, 0, 1, 0.30));
        form.add(TemaVisual.criarRotulo("Descrição do Produto *:"), criarGbc(1, 0, 1, 0.70));
        form.add(txtCodigo, criarGbc(0, 1, 1, 0.30));
        form.add(txtDescricao, criarGbc(1, 1, 1, 0.70));

        form.add(TemaVisual.criarRotulo("Fornecedor *:"), criarGbc(0, 2, 2, 1.0));
        form.add(cmbFornecedor, criarGbc(0, 3, 2, 1.0));

        form.add(TemaVisual.criarRotulo("Preço Unitário (R$) *:"), criarGbc(0, 4, 1, 0.45));
        form.add(TemaVisual.criarRotulo("Data de Cadastro *:"), criarGbc(1, 4, 1, 0.55));
        form.add(txtPreco, criarGbc(0, 5, 1, 0.45));
        form.add(dtCadastro, criarGbc(1, 5, 1, 0.55));

        form.add(TemaVisual.criarRotulo("Observações:"), criarGbc(0, 6, 2, 1.0));
        form.add(scrollObs, criarGbc(0, 7, 2, 1.0));
        form.add(chkAtivo, criarGbc(0, 8, 2, 1.0));

        registrarCampo("codigo", txtCodigo);
        registrarCampo("descricao", txtDescricao);
        registrarCampo("fornecedor", cmbFornecedor);
        registrarCampo("precoUnitario", txtPreco);
        registrarCampo("dataCadastro", dtCadastro);
        registrarCampo("observacoes", txtObservacoes);

        carregarFornecedores();
        preencherCampos();
        montarEstrutura("Alterações futuras de preço não modificam pedidos já lançados.", form);
    }

    private void carregarFornecedores() {
        DefaultComboBoxModel<Fornecedor> model = new DefaultComboBoxModel<>();
        try {
            List<Fornecedor> ativos = controller.listarFornecedoresAtivos();
            for (Fornecedor f : ativos) {
                model.addElement(f);
            }
            if (produto.getFornecedor() != null && model.getIndexOf(produto.getFornecedor()) < 0) {
                model.addElement(produto.getFornecedor());
            }
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
        cmbFornecedor.setModel(model);
    }

    private void preencherCampos() {
        txtCodigo.setText(produto.getCodigo() == null ? "" : produto.getCodigo());
        txtDescricao.setText(produto.getDescricao() == null ? "" : produto.getDescricao());
        txtPreco.setText(FormatadorNumero.formatarDecimal(produto.getPrecoUnitario()));
        if (produto.getFornecedor() != null) {
            cmbFornecedor.setSelectedItem(produto.getFornecedor());
        }
        dtCadastro.setDate(ConversorData.paraDate(produto.getDataCadastro()));
        txtObservacoes.setText(produto.getObservacoes() == null ? "" : produto.getObservacoes());
        chkAtivo.setSelected(produto.isAtivo());
    }

    @Override
    protected void persistirFormulario() throws Exception {
        produto.setCodigo(txtCodigo.getText());
        produto.setDescricao(txtDescricao.getText());
        produto.setPrecoUnitario(
                FormatadorNumero.converter(txtPreco.getText(), "precoUnitario", true));
        produto.setFornecedor((Fornecedor) cmbFornecedor.getSelectedItem());
        produto.setDataCadastro(ConversorData.paraLocalDate(dtCadastro.getDate()));
        produto.setObservacoes(txtObservacoes.getText());
        produto.setAtivo(chkAtivo.isSelected());
        controller.salvar(produto);
    }

    private static Produto criarNovoPadrao() {
        Produto p = new Produto();
        p.setDataCadastro(LocalDate.now());
        return p;
    }

    private static Produto copiar(Produto o) {
        Produto c = new Produto();
        c.setId(o.getId());
        c.setCodigo(o.getCodigo());
        c.setDescricao(o.getDescricao());
        c.setPrecoUnitario(o.getPrecoUnitario());
        c.setFornecedor(o.getFornecedor());
        c.setDataCadastro(o.getDataCadastro());
        c.setObservacoes(o.getObservacoes());
        c.setAtivo(o.isAtivo());
        return c;
    }
}
