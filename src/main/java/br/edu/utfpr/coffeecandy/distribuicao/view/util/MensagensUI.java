package br.edu.utfpr.coffeecandy.distribuicao.view.util;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.text.JTextComponent;
import java.awt.Component;
import java.util.Map;

/**
 * Centraliza a exibição de caixas de diálogo e o tratamento amigável de exceções
 * nas telas do sistema.
 *
 * @author Equipe CoffeeCandy
 */
public final class MensagensUI {

    private MensagensUI() {
    }

    public static void informacao(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void erro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component pai, String pergunta, String titulo) {
        int resposta = JOptionPane.showConfirmDialog(
                pai, pergunta, titulo, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }

    /**
     * Trata exceções lançadas pelos controladores, exibindo a mensagem adequada e
     * focando automaticamente o campo inválido quando houver {@link ValidacaoException}.
     *
     * @param pai    componente pai do diálogo
     * @param erro   exceção capturada
     * @param campos mapa opcional de nome de campo para componente do formulário
     */
    public static void tratarErro(Component pai, Exception erro, Map<String, JComponent> campos) {
        if (erro instanceof ValidacaoException ve) {
            aviso(pai, ve.getMessage());
            if (ve.getCampo() != null && campos != null) {
                JComponent alvo = campos.get(ve.getCampo());
                if (alvo != null) {
                    alvo.requestFocusInWindow();  // Roteiro Breno: foco automático no campo apontado pela ValidacaoException.
                    if (alvo instanceof JTextComponent texto) {
                        texto.selectAll();
                    }
                }
            }
        } else if (erro instanceof NegocioException ne) {
            aviso(pai, ne.getMessage());
        } else if (erro instanceof PersistenciaException pe) {
            erro(pai, pe.getMessage());
        } else {
            erro(pai, "Ocorreu um erro inesperado: " + erro.getMessage());
        }
    }

    public static void tratarErro(Component pai, Exception erro) {
        tratarErro(pai, erro, null);
    }
}
