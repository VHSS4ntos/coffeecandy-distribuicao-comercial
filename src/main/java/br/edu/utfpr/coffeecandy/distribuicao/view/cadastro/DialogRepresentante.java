package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.RepresentanteController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.Mascara;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;
import com.toedter.calendar.JDateChooser;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.List;

/**
 * Formulário modal para inclusão e alteração de {@link Representante}.
 *
 * @author Equipe CoffeeCandy
 */
public final class DialogRepresentante extends DialogFormularioBase {

    private static final long serialVersionUID = 1L;

    private final transient RepresentanteController controller;
    private final transient Representante representante;

    private final JTextField txtNome = TemaVisual.criarCampoTexto(26, "Ex.: Marco Antonio da Silva");
    private final JTextField txtCpf = TemaVisual.criarCampoMascarado(Mascara.CPF, 15);
    private final JTextField txtTelefone = TemaVisual.criarCampoMascarado(Mascara.TELEFONE, 15);
    private final JTextField txtEmail = TemaVisual.criarCampoMascarado(Mascara.EMAIL, 24);
    private final JComboBox<Setor> cmbSetor = new JComboBox<>();
    private final JTextField txtComissao = TemaVisual.criarCampoMascarado(Mascara.DECIMAL, 10);
    private final JDateChooser dtAdmissao = TemaVisual.criarSeletorData();
    private final JCheckBox chkAtivo = new JCheckBox("Cadastro ativo");

    public DialogRepresentante(Window pai, RepresentanteController controller,
                               Representante existente) {
        super(pai, existente == null ? "Novo Representante Comercial" : "Editar Representante Comercial");
        this.controller = controller;
        this.representante = existente == null ? criarNovoPadrao() : copiar(existente);

        JPanel form = new JPanel(new GridBagLayout());
        cmbSetor.setFont(TemaVisual.FONTE_PADRAO);
        chkAtivo.setOpaque(false);
        chkAtivo.setFont(TemaVisual.FONTE_PADRAO);

        form.add(TemaVisual.criarRotulo("Nome Completo *:"), criarGbc(0, 0, 2, 1.0));
        form.add(txtNome, criarGbc(0, 1, 2, 1.0));

        form.add(TemaVisual.criarRotulo("CPF *:"), criarGbc(0, 2, 1, 0.5));
        form.add(TemaVisual.criarRotulo("Telefone:"), criarGbc(1, 2, 1, 0.5));
        form.add(txtCpf, criarGbc(0, 3, 1, 0.5));
        form.add(txtTelefone, criarGbc(1, 3, 1, 0.5));

        form.add(TemaVisual.criarRotulo("E-mail:"), criarGbc(0, 4, 2, 1.0));
        form.add(txtEmail, criarGbc(0, 5, 2, 1.0));

        form.add(TemaVisual.criarRotulo("Setor de Atuação *:"), criarGbc(0, 6, 2, 1.0));
        form.add(cmbSetor, criarGbc(0, 7, 2, 1.0));

        form.add(TemaVisual.criarRotulo("Comissão (%) *:"), criarGbc(0, 8, 1, 0.5));
        form.add(TemaVisual.criarRotulo("Data de Admissão *:"), criarGbc(1, 8, 1, 0.5));
        form.add(txtComissao, criarGbc(0, 9, 1, 0.5));
        form.add(dtAdmissao, criarGbc(1, 9, 1, 0.5));

        form.add(chkAtivo, criarGbc(0, 10, 2, 1.0));

        registrarCampo("nome", txtNome);
        registrarCampo("cpf", txtCpf);
        registrarCampo("telefone", txtTelefone);
        registrarCampo("email", txtEmail);
        registrarCampo("setor", cmbSetor);
        registrarCampo("percentualComissao", txtComissao);
        registrarCampo("dataAdmissao", dtAdmissao);

        carregarSetores();
        preencherCampos();
        montarEstrutura("Representantes atendem clientes do seu setor e recebem comissão sobre faturamentos.", form);
    }

    private void carregarSetores() {
        DefaultComboBoxModel<Setor> model = new DefaultComboBoxModel<>();
        try {
            List<Setor> ativos = controller.listarSetoresAtivos();
            for (Setor s : ativos) {
                model.addElement(s);
            }
            if (representante.getSetor() != null && model.getIndexOf(representante.getSetor()) < 0) {
                model.addElement(representante.getSetor());
            }
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
        cmbSetor.setModel(model);
    }

    private void preencherCampos() {
        txtNome.setText(representante.getNome() == null ? "" : representante.getNome());
        txtCpf.setText(ValidadorDocumento.formatarCpf(representante.getCpf()));
        txtTelefone.setText(representante.getTelefone() == null ? "" : representante.getTelefone());
        txtEmail.setText(representante.getEmail() == null ? "" : representante.getEmail());
        if (representante.getSetor() != null) {
            cmbSetor.setSelectedItem(representante.getSetor());
        }
        txtComissao.setText(FormatadorNumero.formatarDecimal(representante.getPercentualComissao()));
        dtAdmissao.setDate(ConversorData.paraDate(representante.getDataAdmissao()));
        chkAtivo.setSelected(representante.isAtivo());
    }

    @Override
    protected void persistirFormulario() throws Exception {
        representante.setNome(txtNome.getText());
        representante.setCpf(txtCpf.getText());
        representante.setTelefone(txtTelefone.getText());
        representante.setEmail(txtEmail.getText());
        representante.setSetor((Setor) cmbSetor.getSelectedItem());
        representante.setPercentualComissao(
                FormatadorNumero.converter(txtComissao.getText(), "percentualComissao", true));
        representante.setDataAdmissao(ConversorData.paraLocalDate(dtAdmissao.getDate()));
        representante.setAtivo(chkAtivo.isSelected());
        controller.salvar(representante);
    }

    private static Representante criarNovoPadrao() {
        Representante r = new Representante();
        r.setDataAdmissao(LocalDate.now());
        return r;
    }

    private static Representante copiar(Representante o) {
        Representante c = new Representante();
        c.setId(o.getId());
        c.setNome(o.getNome());
        c.setCpf(o.getCpf());
        c.setTelefone(o.getTelefone());
        c.setEmail(o.getEmail());
        c.setSetor(o.getSetor());
        c.setPercentualComissao(o.getPercentualComissao());
        c.setDataAdmissao(o.getDataAdmissao());
        c.setAtivo(o.isAtivo());
        return c;
    }
}
