package br.edu.utfpr.coffeecandy.distribuicao;

import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.InicializadorBanco;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.view.TelaPrincipal;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.Locale;

/**
 * Ponto de entrada do Sistema de Distribuição e Representação Comercial.
 *
 * <p>Configura o idioma padrão ({@code pt-BR}), aplica o Look and Feel nativo do
 * sistema operacional combinado ao tema customizado, inicializa o banco H2
 * embarcado e abre a janela principal na <i>Event Dispatch Thread</i>.</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class Main {

    private Main() {
    }

    /**
     * Inicia a aplicação desktop.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        configurarLookAndFeel();

        try {
            InicializadorBanco.inicializar();
        } catch (PersistenciaException e) {
            System.err.println("Erro crítico ao inicializar o banco de dados: " + e.getMessage());
            MensagensUI.erro(null,
                    "Não foi possível inicializar o banco de dados do sistema:\n" + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> {
            TelaPrincipal tela = new TelaPrincipal();
            tela.setVisible(true);
        });
    }

    public static void configurarLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Mantém o tema padrão caso o Look and Feel nativo não esteja disponível.
        }
    }
}
