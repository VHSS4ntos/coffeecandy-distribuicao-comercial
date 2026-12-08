package br.edu.utfpr.coffeecandy.distribuicao.view.componentes;

import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente gráfico Java2D que desenha um gráfico de barras horizontais
 * proporcionais com valores em reais e percentuais de participação.
 *
 * @author Equipe CoffeeCandy
 */
public final class GraficoBarrasHorizontal extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient List<ItemBarra> itens = new ArrayList<>();
    private String mensagemVazia = "Sem dados para exibir no período.";

    public GraficoBarrasHorizontal() {
        setOpaque(false);
        setPreferredSize(new Dimension(380, 220));
    }

    public void definirDados(List<ItemBarra> novosItens, String textoQuandoVazio) {
        itens.clear();
        if (novosItens != null) {
            itens.addAll(novosItens);
        }
        if (textoQuandoVazio != null) {
            this.mensagemVazia = textoQuandoVazio;
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {  // Roteiro Breno/Marco: gráfico Java2D desenhado sem biblioteca externa.
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (itens.isEmpty()) {
            g2.setFont(TemaVisual.FONTE_SUBTITULO);
            g2.setColor(TemaVisual.COR_TEXTO_SUAVE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(mensagemVazia,
                    Math.max(10, (w - fm.stringWidth(mensagemVazia)) / 2), h / 2);
            g2.dispose();
            return;
        }

        BigDecimal maior = itens.stream()
                .map(ItemBarra::valor)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ONE);
        if (maior.signum() <= 0) {
            maior = BigDecimal.ONE;
        }

        BigDecimal somaTotal = itens.stream()
                .map(ItemBarra::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int limite = Math.min(itens.size(), 6);
        int alturaBloco = Math.min(48, Math.max(34, (h - 8) / limite));
        int y = 6;

        Font fonteRotulo = new Font("Segoe UI", Font.BOLD, 12);
        Font fonteValor = new Font("Segoe UI", Font.PLAIN, 12);

        for (int i = 0; i < limite; i++) {
            ItemBarra item = itens.get(i);
            Color cor = TemaVisual.PALETA_GRAFICOS[i % TemaVisual.PALETA_GRAFICOS.length];

            BigDecimal pct = somaTotal.signum() == 0
                    ? BigDecimal.ZERO
                    : item.valor().multiply(new BigDecimal("100"))
                            .divide(somaTotal, 1, RoundingMode.HALF_UP);
            String textoDireita = FormatadorNumero.formatarMoeda(item.valor())
                    + "  (" + pct.toPlainString().replace('.', ',') + "%)";

            // Linha superior: nome à esquerda e valor à direita
            g2.setFont(fonteRotulo);
            g2.setColor(TemaVisual.COR_TEXTO);
            g2.drawString(truncar(g2.getFontMetrics(), item.rotulo(), w - 175), 4, y + 14);

            g2.setFont(fonteValor);
            g2.setColor(TemaVisual.COR_TEXTO_SUAVE);
            FontMetrics fmVal = g2.getFontMetrics();
            g2.drawString(textoDireita, w - fmVal.stringWidth(textoDireita) - 4, y + 14);

            // Barra de fundo + barra preenchida
            int yBarra = y + 20;
            int larguraTotalBarra = Math.max(40, w - 8);
            int alturaBarra = 10;

            g2.setColor(new Color(241, 245, 249));
            g2.fillRoundRect(4, yBarra, larguraTotalBarra, alturaBarra, 8, 8);

            double proporcao = item.valor().doubleValue() / maior.doubleValue();
            int larguraPreenchida = Math.max(6, (int) Math.round(larguraTotalBarra * proporcao));
            g2.setColor(cor);
            g2.fillRoundRect(4, yBarra, larguraPreenchida, alturaBarra, 8, 8);

            y += alturaBloco;
        }
        g2.dispose();
    }

    private static String truncar(FontMetrics fm, String texto, int larguraMax) {
        if (texto == null) {
            return "";
        }
        if (fm.stringWidth(texto) <= larguraMax) {
            return texto;
        }
        String reticencias = "...";
        int max = Math.max(10, larguraMax - fm.stringWidth(reticencias));
        int fim = texto.length();
        while (fim > 1 && fm.stringWidth(texto.substring(0, fim)) > max) {
            fim--;
        }
        return texto.substring(0, fim) + reticencias;
    }

    /**
     * Item individual exibido no gráfico de barras.
     */
    public record ItemBarra(String rotulo, BigDecimal valor) {
    }
}
