package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.FornecedorController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.service.ValidadorCampos;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.BuscaCepUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.Mascara;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridBagLayout;
import java.awt.Window;

/**
 * Formulário modal para inclusão e alteração de {@link Fornecedor}.
 *
 * @author Equipe CoffeeCandy
 */
public final class DialogFornecedor extends DialogFormularioBase {

    private static final long serialVersionUID = 1L;

    private final transient FornecedorController controller;
    private final transient Fornecedor fornecedor;

    private final JTextField txtRazaoSocial = TemaVisual.criarCampoTexto(28, "Ex.: Café Serra Azul Ltda.");
    private final JTextField txtNomeFantasia = TemaVisual.criarCampoTexto(22, "Ex.: Café Serra Azul");
    private final JTextField txtCnpj = TemaVisual.criarCampoMascarado(Mascara.CNPJ, 18);  // Roteiro Victor/Breno: máscara de CNPJ formata enquanto se digita.
    private final JTextField txtTelefone = TemaVisual.criarCampoMascarado(Mascara.TELEFONE, 14);
    private final JTextField txtEmail = TemaVisual.criarCampoMascarado(Mascara.EMAIL, 22);

    private final JTextField txtLogradouro = TemaVisual.criarCampoTexto(22, "Ex.: Avenida Brasil");
    private final JTextField txtNumero = TemaVisual.criarCampoMascarado(Mascara.NUMERO, 8);
    private final JTextField txtBairro = TemaVisual.criarCampoTexto(16, "Ex.: Centro");
    private final JTextField txtCidade = TemaVisual.criarCampoTexto(18, "Ex.: Cascavel");
    private final JComboBox<String> cmbUf = new JComboBox<>(ValidadorCampos.UFS_BRASIL);
    private final JTextField txtCep = TemaVisual.criarCampoMascarado(Mascara.CEP, 10);  // Roteiro Victor: CEP do fornecedor usa o mesmo preenchimento automático.

    private final JCheckBox chkAtivo = new JCheckBox("Cadastro ativo");

    public DialogFornecedor(Window pai, FornecedorController controller, Fornecedor existente) {
        super(pai, existente == null ? "Novo Fornecedor" : "Editar Fornecedor");
        this.controller = controller;
        this.fornecedor = existente == null ? criarNovoPadrao() : copiar(existente);

        JPanel form = new JPanel(new GridBagLayout());
        cmbUf.setFont(TemaVisual.FONTE_PADRAO);
        chkAtivo.setOpaque(false);
        chkAtivo.setFont(TemaVisual.FONTE_PADRAO);

        form.add(TemaVisual.criarRotulo("Razão Social *:"), criarGbc(0, 0, 3, 1.0));
        form.add(txtRazaoSocial, criarGbc(0, 1, 3, 1.0));

        form.add(TemaVisual.criarRotulo("Nome Fantasia *:"), criarGbc(0, 2, 2, 0.60));
        form.add(TemaVisual.criarRotulo("CNPJ *:"), criarGbc(2, 2, 1, 0.40));
        form.add(txtNomeFantasia, criarGbc(0, 3, 2, 0.60));
        form.add(txtCnpj, criarGbc(2, 3, 1, 0.40));

        form.add(TemaVisual.criarRotulo("Telefone:"), criarGbc(0, 4, 1, 0.35));
        form.add(TemaVisual.criarRotulo("E-mail Comercial:"), criarGbc(1, 4, 2, 0.65));
        form.add(txtTelefone, criarGbc(0, 5, 1, 0.35));
        form.add(txtEmail, criarGbc(1, 5, 2, 0.65));

        form.add(TemaVisual.criarRotulo("Logradouro:"), criarGbc(0, 6, 2, 0.70));
        form.add(TemaVisual.criarRotulo("Número:"), criarGbc(2, 6, 1, 0.30));
        form.add(txtLogradouro, criarGbc(0, 7, 2, 0.70));
        form.add(txtNumero, criarGbc(2, 7, 1, 0.30));

        form.add(TemaVisual.criarRotulo("Bairro:"), criarGbc(0, 8, 1, 0.35));
        form.add(TemaVisual.criarRotulo("Cidade *:"), criarGbc(1, 8, 1, 0.40));
        form.add(TemaVisual.criarRotulo("UF * / CEP:"), criarGbc(2, 8, 1, 0.25));

        JPanel ufCepPanel = new JPanel(new GridBagLayout());
        ufCepPanel.setOpaque(false);
        ufCepPanel.add(cmbUf, criarGbc(0, 0, 1, 0.35));
        ufCepPanel.add(txtCep, criarGbc(1, 0, 1, 0.65));

        form.add(txtBairro, criarGbc(0, 9, 1, 0.35));
        form.add(txtCidade, criarGbc(1, 9, 1, 0.40));
        form.add(ufCepPanel, criarGbc(2, 9, 1, 0.25));

        form.add(chkAtivo, criarGbc(0, 10, 3, 1.0));

        registrarCampo("razaoSocial", txtRazaoSocial);
        registrarCampo("nomeFantasia", txtNomeFantasia);
        registrarCampo("cnpj", txtCnpj);
        registrarCampo("telefone", txtTelefone);
        registrarCampo("email", txtEmail);
        registrarCampo("logradouro", txtLogradouro);
        registrarCampo("numero", txtNumero);
        registrarCampo("bairro", txtBairro);
        registrarCampo("cidade", txtCidade);
        registrarCampo("uf", cmbUf);
        registrarCampo("cep", txtCep);

        preencherCampos();
        new BuscaCepUI(this, txtCep, cmbUf, txtLogradouro, txtBairro, txtCidade)
                .instalar();
        montarEstrutura("Empresas representadas cujos produtos compõem o catálogo de vendas.", form);
    }

    private void preencherCampos() {
        txtRazaoSocial.setText(fornecedor.getRazaoSocial() == null ? "" : fornecedor.getRazaoSocial());
        txtNomeFantasia.setText(fornecedor.getNomeFantasia() == null ? "" : fornecedor.getNomeFantasia());
        txtCnpj.setText(ValidadorDocumento.formatarCnpj(fornecedor.getCnpj()));
        txtTelefone.setText(fornecedor.getTelefone() == null ? "" : fornecedor.getTelefone());
        txtEmail.setText(fornecedor.getEmail() == null ? "" : fornecedor.getEmail());

        Endereco end = fornecedor.getEndereco();
        txtLogradouro.setText(end.getLogradouro() == null ? "" : end.getLogradouro());
        txtNumero.setText(end.getNumero() == null ? "" : end.getNumero());
        txtBairro.setText(end.getBairro() == null ? "" : end.getBairro());
        txtCidade.setText(end.getCidade() == null ? "" : end.getCidade());
        cmbUf.setSelectedItem(end.getUf() == null ? "PR" : end.getUf());
        txtCep.setText(end.getCep() == null ? "" : end.getCep());

        chkAtivo.setSelected(fornecedor.isAtivo());
    }

    @Override
    protected void persistirFormulario() throws Exception {
        fornecedor.setRazaoSocial(txtRazaoSocial.getText());
        fornecedor.setNomeFantasia(txtNomeFantasia.getText());
        fornecedor.setCnpj(txtCnpj.getText());
        fornecedor.setTelefone(txtTelefone.getText());
        fornecedor.setEmail(txtEmail.getText());
        fornecedor.setEndereco(new Endereco(
                txtLogradouro.getText(),
                txtNumero.getText(),
                txtBairro.getText(),
                txtCidade.getText(),
                (String) cmbUf.getSelectedItem(),
                txtCep.getText()
        ));
        fornecedor.setAtivo(chkAtivo.isSelected());
        controller.salvar(fornecedor);
    }

    private static Fornecedor criarNovoPadrao() {
        Fornecedor f = new Fornecedor();
        f.getEndereco().setUf("PR");
        return f;
    }

    private static Fornecedor copiar(Fornecedor o) {
        Fornecedor c = new Fornecedor();
        c.setId(o.getId());
        c.setRazaoSocial(o.getRazaoSocial());
        c.setNomeFantasia(o.getNomeFantasia());
        c.setCnpj(o.getCnpj());
        c.setTelefone(o.getTelefone());
        c.setEmail(o.getEmail());
        c.setAtivo(o.isAtivo());
        Endereco e = o.getEndereco();
        if (e != null) {
            c.setEndereco(new Endereco(
                    e.getLogradouro(), e.getNumero(), e.getBairro(),
                    e.getCidade(), e.getUf(), e.getCep()
            ));
        }
        return c;
    }
}
