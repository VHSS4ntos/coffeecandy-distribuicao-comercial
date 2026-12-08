package br.edu.utfpr.coffeecandy.distribuicao.view.util;

import br.edu.utfpr.coffeecandy.distribuicao.controller.CepController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.concurrent.ExecutionException;

/**
 * Preenchimento automático de endereço a partir do CEP.
 *
 * <p>Ao sair do campo de CEP (ou pressionar Enter), consulta o ViaCEP em segundo
 * plano e preenche logradouro, bairro, cidade e UF. O número do imóvel nunca é
 * alterado: ele continua sendo digitado manualmente.</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class BuscaCepUI {

    private static final String DICA_PADRAO =
            "Digite o CEP. Ao sair do campo ou pressionar Enter, o endereço é preenchido automaticamente.";

    private final Component pai;
    private final JTextField campoCep;
    private final JComboBox<String> campoUf;
    private final JTextField campoLogradouro;
    private final JTextField campoBairro;
    private final JTextField campoCidade;

    private final CepController controller;

    private String ultimoCepConsultado;

    /**
     * Cria o auxiliar de busca de CEP.
     *
     * @param pai             janela usada como pai das mensagens
     * @param campoCep        campo onde o CEP é digitado
     * @param campoUf         combo da UF que será atualizado
     * @param campoLogradouro campo do logradouro
     * @param campoBairro     campo do bairro
     * @param campoCidade     campo da cidade
     */
    public BuscaCepUI(Component pai, JTextField campoCep, JComboBox<String> campoUf,
                      JTextField campoLogradouro, JTextField campoBairro,
                      JTextField campoCidade) {
        this(pai, campoCep, campoUf, campoLogradouro, campoBairro, campoCidade,
                new CepController());
    }

    /**
     * Cria o auxiliar com um controlador injetado (útil para testes).
     */
    BuscaCepUI(Component pai, JTextField campoCep, JComboBox<String> campoUf,
               JTextField campoLogradouro, JTextField campoBairro,
               JTextField campoCidade, CepController controller) {
        this.pai = pai;
        this.campoCep = campoCep;
        this.campoUf = campoUf;
        this.campoLogradouro = campoLogradouro;
        this.campoBairro = campoBairro;
        this.campoCidade = campoCidade;
        this.controller = controller;
    }

    /**
     * Instala os ouvintes no campo de CEP.
     */
    public void instalar() {
        campoCep.setToolTipText(DICA_PADRAO);
        campoCep.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                buscar(false);
            }
        });
        campoCep.addActionListener(e -> buscar(true));
        campoCep.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aoAlterarCep();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aoAlterarCep();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aoAlterarCep();
            }
        });
    }

    private void aoAlterarCep() {
        String cep = ValidadorDocumento.somenteDigitos(campoCep.getText());
        if (cep.length() == 8) {
            if (!cep.equals(ultimoCepConsultado)) {
                buscar(false);
            }
            return;
        }
        ultimoCepConsultado = null;
        campoCep.setToolTipText(DICA_PADRAO);
    }

    private void buscar(boolean avisarErro) {  // Roteiro Victor/Breno: SwingWorker consulta o ViaCEP; se falhar, avisa e permite preencher manualmente sem alterar o número.
        String cep = ValidadorDocumento.somenteDigitos(campoCep.getText());
        if (cep.length() != 8 || cep.equals(ultimoCepConsultado)) {  // Roteiro Victor: o ViaCEP só é consultado quando o CEP tem 8 dígitos.
            return;
        }
        ultimoCepConsultado = cep;
        campoCep.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        campoCep.setToolTipText("Consultando CEP...");

        new SwingWorker<Endereco, Void>() {
            @Override
            protected Endereco doInBackground() throws Exception {
                return controller.buscar(cep);
            }

            @Override
            protected void done() {
                campoCep.setCursor(Cursor.getDefaultCursor());
                String cepAtual = ValidadorDocumento.somenteDigitos(campoCep.getText());
                if (!cep.equals(cepAtual)) {
                    return;
                }
                try {
                    preencher(get());
                    campoCep.setToolTipText("Endereço preenchido automaticamente pelo ViaCEP.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ultimoCepConsultado = null;
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    String mensagem = causa.getMessage() == null
                            ? "Não foi possível consultar o CEP. Preencha o endereço manualmente."
                            : causa.getMessage();
                    campoCep.setToolTipText(mensagem);
                    if (avisarErro) {
                        MensagensUI.aviso(pai, mensagem);
                    }
                }
            }
        }.execute();
    }

    private void preencher(Endereco endereco) {
        if (endereco == null) {
            return;
        }
        campoLogradouro.setText(texto(endereco.getLogradouro()));
        campoBairro.setText(texto(endereco.getBairro()));
        campoCidade.setText(texto(endereco.getCidade()));
        if (endereco.getUf() != null && !endereco.getUf().isBlank()) {
            campoUf.setSelectedItem(endereco.getUf().toUpperCase());
        }
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
