package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Diálogo modal base para os formulários cadastrais.
 *
 * <p>Mantém um mapa de campos para que {@link MensagensUI} possa posicionar o
 * foco automaticamente quando ocorrer uma {@code ValidacaoException}.</p>
 *
 * @author Equipe CoffeeCandy
 */
@SuppressWarnings("this-escape")
public abstract class DialogFormularioBase extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient Map<String, JComponent> camposRegistrados = new HashMap<>();
    private boolean confirmado;

    protected DialogFormularioBase(Window janelaPai, String titulo) {
        super(janelaPai, titulo, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    protected void montarEstrutura(String subtitulo, JPanel painelCampos) {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(TemaVisual.COR_FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel cabecalho = new JPanel(new BorderLayout(0, 2));
        cabecalho.setOpaque(false);
        JLabel lblTitulo = new JLabel(getTitle());
        lblTitulo.setFont(TemaVisual.FONTE_TITULO);
        lblTitulo.setForeground(TemaVisual.COR_TEXTO);
        cabecalho.add(lblTitulo, BorderLayout.NORTH);

        if (subtitulo != null && !subtitulo.isBlank()) {
            JLabel lblSub = new JLabel(subtitulo);
            lblSub.setFont(TemaVisual.FONTE_SUBTITULO);
            lblSub.setForeground(TemaVisual.COR_TEXTO_SUAVE);
            cabecalho.add(lblSub, BorderLayout.SOUTH);
        }
        raiz.add(cabecalho, BorderLayout.NORTH);

        painelCampos.setBackground(TemaVisual.COR_CARD);
        painelCampos.setBorder(TemaVisual.bordaCard());
        raiz.add(painelCampos, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rodape.setOpaque(false);
        JButton btnCancelar = TemaVisual.criarBotaoSecundario("Cancelar (Esc)");
        btnCancelar.addActionListener(e -> dispose());

        JButton btnSalvar = TemaVisual.criarBotaoPrimario("Salvar");
        btnSalvar.addActionListener(e -> acaoSalvar());
        getRootPane().setDefaultButton(btnSalvar);

        rodape.add(btnCancelar);
        rodape.add(btnSalvar);
        raiz.add(rodape, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(getOwner());
    }

    protected void registrarCampo(String nomeCampo, JComponent componente) {
        camposRegistrados.put(nomeCampo, componente);
    }

    protected Map<String, JComponent> getCamposRegistrados() {
        return camposRegistrados;
    }

    protected static GridBagConstraints criarGbc(int x, int y, int largura, double pesoX) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = largura;
        gbc.weightx = pesoX;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 6, 4, 6);
        return gbc;
    }

    private void acaoSalvar() {
        try {
            persistirFormulario();
            confirmado = true;
            dispose();
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex, camposRegistrados);
        }
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    protected abstract void persistirFormulario() throws Exception;
}
