package br.edu.utfpr.coffeecandy.distribuicao.view.util;

import javax.swing.JTextField;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Campo de texto que exibe um texto de exemplo (placeholder) enquanto está vazio.
 *
 * <p>O placeholder é apenas desenhado na tela: ele nunca entra no documento, portanto
 * não é enviado ao domínio nem ao banco de dados. Ao receber o foco, o texto de
 * exemplo desaparece para dar lugar ao cursor.</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class CampoTextoComPlaceholder extends JTextField {  // Roteiro Breno: placeholder é apenas pintado; nunca entra no documento nem no banco.

    private static final long serialVersionUID = 1L;

    private static final Color COR_PLACEHOLDER = new Color(148, 163, 184);

    private final String placeholder;

    public CampoTextoComPlaceholder(int colunas, String placeholder) {
        super(colunas);
        this.placeholder = placeholder;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (placeholder == null || placeholder.isEmpty() || !getText().isEmpty() || isFocusOwner()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(getFont());
        g2.setColor(COR_PLACEHOLDER);
        Insets insets = getInsets();
        FontMetrics fm = g2.getFontMetrics();
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(placeholder, insets.left, y);
        g2.dispose();
    }
}
