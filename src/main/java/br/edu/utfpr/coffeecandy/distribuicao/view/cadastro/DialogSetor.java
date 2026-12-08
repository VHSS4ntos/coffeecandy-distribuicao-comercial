package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.SetorController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.GridBagLayout;
import java.awt.Window;

/**
 * Formulário modal para inclusão e alteração de {@link Setor}.
 *
 * @author Equipe CoffeeCandy
 */
public final class DialogSetor extends DialogFormularioBase {

    private static final long serialVersionUID = 1L;

    private final transient SetorController controller;
    private final transient Setor setor;

    private final JTextField txtNome = TemaVisual.criarCampoTexto(28, "Ex.: Oeste do Paraná");  // Roteiro Marco: placeholder orienta o preenchimento sem virar conteúdo.
    private final JTextArea txtDescricao = TemaVisual.criarAreaTexto(
            4, 28, "Ex.: Cascavel, Toledo, Foz do Iguaçu e região.");
    private final JCheckBox chkAtivo = new JCheckBox("Cadastro ativo");

    public DialogSetor(Window pai, SetorController controller, Setor setorExistente) {
        super(pai, setorExistente == null ? "Novo Setor Comercial" : "Editar Setor Comercial");
        this.controller = controller;
        this.setor = setorExistente == null ? new Setor() : copiar(setorExistente);

        JPanel form = new JPanel(new GridBagLayout());
        txtDescricao.setFont(TemaVisual.FONTE_PADRAO);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDescricao);
        TemaVisual.estilizarBordaCampo(scrollDesc);

        chkAtivo.setOpaque(false);
        chkAtivo.setFont(TemaVisual.FONTE_PADRAO);

        form.add(TemaVisual.criarRotulo("Nome do Setor *:"), criarGbc(0, 0, 1, 0));
        form.add(txtNome, criarGbc(0, 1, 1, 1.0));
        form.add(TemaVisual.criarRotulo("Descrição / Municípios Atendidos:"), criarGbc(0, 2, 1, 0));
        form.add(scrollDesc, criarGbc(0, 3, 1, 1.0));
        form.add(chkAtivo, criarGbc(0, 4, 1, 1.0));

        registrarCampo("nome", txtNome);
        registrarCampo("descricao", txtDescricao);

        preencherCampos();
        montarEstrutura("Defina a região ou território de atuação comercial.", form);
    }

    private void preencherCampos() {
        txtNome.setText(setor.getNome() == null ? "" : setor.getNome());
        txtDescricao.setText(setor.getDescricao() == null ? "" : setor.getDescricao());
        chkAtivo.setSelected(setor.isAtivo());
    }

    @Override
    protected void persistirFormulario() throws Exception {
        setor.setNome(txtNome.getText());
        setor.setDescricao(txtDescricao.getText());
        setor.setAtivo(chkAtivo.isSelected());
        controller.salvar(setor);
    }

    private static Setor copiar(Setor origem) {
        Setor copia = new Setor(origem.getNome(), origem.getDescricao());
        copia.setId(origem.getId());
        copia.setAtivo(origem.isAtivo());
        return copia;
    }
}
