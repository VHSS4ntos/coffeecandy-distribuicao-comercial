package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.ClienteController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.service.ValidadorCampos;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.BuscaCepUI;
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
 * Formulário modal para inclusão e alteração de {@link Cliente}.
 *
 * @author Equipe CoffeeCandy
 */
public final class DialogCliente extends DialogFormularioBase {

    private static final long serialVersionUID = 1L;

    private final transient ClienteController controller;
    private final transient Cliente cliente;

    private final JTextField txtCodigo = TemaVisual.criarCampoTexto(12);  // Roteiro Victor: campo Código somente leitura; exibe "(automático)" até o cadastro gerar a chave legível.
    private final JTextField txtNome = TemaVisual.criarCampoTexto(26, "Ex.: Ana Paula Ferreira");  // Roteiro Victor: placeholders "Ex.: ..." orientam o formato e não vão para o banco.
    private final JTextField txtCpf = TemaVisual.criarCampoMascarado(Mascara.CPF, 14);  // Roteiro Victor/Breno: máscaras de CPF, telefone, e-mail, número e CEP.
    private final JTextField txtTelefone = TemaVisual.criarCampoMascarado(Mascara.TELEFONE, 15);
    private final JTextField txtEmail = TemaVisual.criarCampoMascarado(Mascara.EMAIL, 22);
    private final JComboBox<Setor> cmbSetor = new JComboBox<>();
    private final JDateChooser dtCadastro = TemaVisual.criarSeletorData();

    private final JTextField txtLogradouro = TemaVisual.criarCampoTexto(22, "Ex.: Rua das Flores");
    private final JTextField txtNumero = TemaVisual.criarCampoMascarado(Mascara.NUMERO, 8);
    private final JTextField txtBairro = TemaVisual.criarCampoTexto(16, "Ex.: Centro");
    private final JTextField txtCidade = TemaVisual.criarCampoTexto(18, "Ex.: Santa Helena");
    private final JComboBox<String> cmbUf = new JComboBox<>(ValidadorCampos.UFS_BRASIL);
    private final JTextField txtCep = TemaVisual.criarCampoMascarado(Mascara.CEP, 10);  // Roteiro Victor: máscara de CEP; o número do imóvel continua sendo digitado manualmente.

    private final JTextArea txtObservacoes = TemaVisual.criarAreaTexto(
            3, 28, "Informações adicionais sobre o cliente...");
    private final JCheckBox chkAtivo = new JCheckBox("Cadastro ativo");

    public DialogCliente(Window pai, ClienteController controller, Cliente existente) {
        super(pai, existente == null ? "Novo Cliente" : "Editar Cliente");
        this.controller = controller;
        this.cliente = existente == null ? criarNovoPadrao() : copiar(existente);

        JPanel form = new JPanel(new GridBagLayout());
        txtCodigo.setEditable(false);
        txtCodigo.setBackground(TemaVisual.COR_FUNDO);
        cmbSetor.setFont(TemaVisual.FONTE_PADRAO);
        cmbUf.setFont(TemaVisual.FONTE_PADRAO);
        chkAtivo.setOpaque(false);
        chkAtivo.setFont(TemaVisual.FONTE_PADRAO);

        txtObservacoes.setFont(TemaVisual.FONTE_PADRAO);
        txtObservacoes.setLineWrap(true);
        txtObservacoes.setWrapStyleWord(true);
        JScrollPane scrollObs = new JScrollPane(txtObservacoes);
        TemaVisual.estilizarBordaCampo(scrollObs);

        form.add(TemaVisual.criarRotulo("Código:"), criarGbc(0, 0, 1, 0.25));
        form.add(TemaVisual.criarRotulo("Nome Completo *:"), criarGbc(1, 0, 2, 0.75));
        form.add(txtCodigo, criarGbc(0, 1, 1, 0.25));
        form.add(txtNome, criarGbc(1, 1, 2, 0.75));

        form.add(TemaVisual.criarRotulo("CPF *:"), criarGbc(0, 2, 1, 0.35));
        form.add(TemaVisual.criarRotulo("Telefone:"), criarGbc(1, 2, 1, 0.30));
        form.add(TemaVisual.criarRotulo("E-mail:"), criarGbc(2, 2, 1, 0.35));
        form.add(txtCpf, criarGbc(0, 3, 1, 0.35));
        form.add(txtTelefone, criarGbc(1, 3, 1, 0.30));
        form.add(txtEmail, criarGbc(2, 3, 1, 0.35));

        form.add(TemaVisual.criarRotulo("Setor Comercial *:"), criarGbc(0, 4, 2, 0.65));
        form.add(TemaVisual.criarRotulo("Data de Cadastro *:"), criarGbc(2, 4, 1, 0.35));
        form.add(cmbSetor, criarGbc(0, 5, 2, 0.65));
        form.add(dtCadastro, criarGbc(2, 5, 1, 0.35));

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

        form.add(TemaVisual.criarRotulo("Observações:"), criarGbc(0, 10, 3, 1.0));
        form.add(scrollObs, criarGbc(0, 11, 3, 1.0));
        form.add(chkAtivo, criarGbc(0, 12, 3, 1.0));

        registrarCampo("nome", txtNome);
        registrarCampo("cpf", txtCpf);
        registrarCampo("telefone", txtTelefone);
        registrarCampo("email", txtEmail);
        registrarCampo("setor", cmbSetor);
        registrarCampo("dataCadastro", dtCadastro);
        registrarCampo("logradouro", txtLogradouro);
        registrarCampo("numero", txtNumero);
        registrarCampo("bairro", txtBairro);
        registrarCampo("cidade", txtCidade);
        registrarCampo("uf", cmbUf);
        registrarCampo("cep", txtCep);
        registrarCampo("observacoes", txtObservacoes);

        carregarSetores();
        preencherCampos();
        new BuscaCepUI(this, txtCep, cmbUf, txtLogradouro, txtBairro, txtCidade)  // Roteiro Victor: busca automática de CEP preenche rua, bairro, cidade e UF.
                .instalar();
        montarEstrutura("O código único (CLI-000000) é gerado automaticamente na gravação.", form);
    }

    private void carregarSetores() {
        DefaultComboBoxModel<Setor> model = new DefaultComboBoxModel<>();
        try {
            List<Setor> ativos = controller.listarSetoresAtivos();
            for (Setor s : ativos) {
                model.addElement(s);
            }
            if (cliente.getSetor() != null && model.getIndexOf(cliente.getSetor()) < 0) {
                model.addElement(cliente.getSetor());
            }
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
        cmbSetor.setModel(model);
    }

    private void preencherCampos() {
        txtCodigo.setText(cliente.getCodigo() == null ? "(automático)" : cliente.getCodigo());
        txtNome.setText(cliente.getNome() == null ? "" : cliente.getNome());
        txtCpf.setText(ValidadorDocumento.formatarCpf(cliente.getCpf()));
        txtTelefone.setText(cliente.getTelefone() == null ? "" : cliente.getTelefone());
        txtEmail.setText(cliente.getEmail() == null ? "" : cliente.getEmail());
        if (cliente.getSetor() != null) {
            cmbSetor.setSelectedItem(cliente.getSetor());
        }
        dtCadastro.setDate(ConversorData.paraDate(cliente.getDataCadastro()));

        Endereco end = cliente.getEndereco();
        txtLogradouro.setText(end.getLogradouro() == null ? "" : end.getLogradouro());
        txtNumero.setText(end.getNumero() == null ? "" : end.getNumero());
        txtBairro.setText(end.getBairro() == null ? "" : end.getBairro());
        txtCidade.setText(end.getCidade() == null ? "" : end.getCidade());
        cmbUf.setSelectedItem(end.getUf() == null ? "PR" : end.getUf());
        txtCep.setText(end.getCep() == null ? "" : end.getCep());

        txtObservacoes.setText(cliente.getObservacoes() == null ? "" : cliente.getObservacoes());
        chkAtivo.setSelected(cliente.isAtivo());
    }

    @Override
    protected void persistirFormulario() throws Exception {
        cliente.setNome(txtNome.getText());
        cliente.setCpf(txtCpf.getText());
        cliente.setTelefone(txtTelefone.getText());
        cliente.setEmail(txtEmail.getText());
        cliente.setSetor((Setor) cmbSetor.getSelectedItem());
        cliente.setDataCadastro(ConversorData.paraLocalDate(dtCadastro.getDate()));
        cliente.setEndereco(new Endereco(
                txtLogradouro.getText(),
                txtNumero.getText(),
                txtBairro.getText(),
                txtCidade.getText(),
                (String) cmbUf.getSelectedItem(),
                txtCep.getText()
        ));
        cliente.setObservacoes(txtObservacoes.getText());
        cliente.setAtivo(chkAtivo.isSelected());
        controller.salvar(cliente);
    }

    private static Cliente criarNovoPadrao() {
        Cliente c = new Cliente();
        c.setDataCadastro(LocalDate.now());
        c.getEndereco().setUf("PR");
        return c;
    }

    private static Cliente copiar(Cliente o) {
        Cliente c = new Cliente();
        c.setId(o.getId());
        c.setCodigo(o.getCodigo());
        c.setNome(o.getNome());
        c.setCpf(o.getCpf());
        c.setTelefone(o.getTelefone());
        c.setEmail(o.getEmail());
        c.setSetor(o.getSetor());
        c.setDataCadastro(o.getDataCadastro());
        c.setObservacoes(o.getObservacoes());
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
