package br.edu.utfpr.coffeecandy.distribuicao.view.util;

import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Área de texto que exibe um texto de exemplo (placeholder) enquanto está vazia.
 *
 * @author Equipe CoffeeCandy
 */
public final class AreaTextoComPlaceholder extends JTextArea {

    private static final long serialVersionUID = 1L;

    private static final Color COR_PLACEHOLDER = new Color(148, 163, 184);

    private final String placeholder;

    public AreaTextoComPlaceholder(int linhas, int colunas, String placeholder) {
        super(linhas, colunas);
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
        int y = insets.top + g2.getFontMetrics().getAscent();
        g2.drawString(placeholder, insets.left, y);
        g2.dispose();
    }
}
