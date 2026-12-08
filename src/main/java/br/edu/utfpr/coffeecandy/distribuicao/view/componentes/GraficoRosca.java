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
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Componente gráfico Java2D que desenha um gráfico de rosca (Donut Chart) com
 * legenda lateral de participação percentual.
 *
 * @author Equipe CoffeeCandy
 */
public final class GraficoRosca extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient List<FatiaRosca> fatias = new ArrayList<>();
    private String tituloCentro = "Total";
    private String valorCentro = "R$ 0,00";

    public GraficoRosca() {
        setOpaque(false);
        setPreferredSize(new Dimension(360, 250));
    }

    public void definirDados(List<FatiaRosca> novasFatias, String tituloCentral, String valorCentral) {
        fatias.clear();
        if (novasFatias != null) {
            fatias.addAll(novasFatias);
        }
        this.tituloCentro = tituloCentral == null ? "" : tituloCentral;
        this.valorCentro = valorCentral == null ? "" : valorCentral;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {  // Roteiro Breno: rosca de participação desenhada em Java2D.
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        BigDecimal soma = fatias.stream()
                .map(FatiaRosca::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (fatias.isEmpty() || soma.signum() <= 0) {
            g2.setFont(TemaVisual.FONTE_SUBTITULO);
            g2.setColor(TemaVisual.COR_TEXTO_SUAVE);
            String msg = "Nenhum faturamento no período selecionado.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, Math.max(10, (w - fm.stringWidth(msg)) / 2), h / 2);
            g2.dispose();
            return;
        }

        // Posiciona a rosca na metade superior e a legenda organizada abaixo (ou ao lado se largo)
        boolean layoutHorizontal = w >= 430;
        int diametro = layoutHorizontal
                ? Math.min(h - 24, Math.min(185, w / 2 - 20))
                : Math.min(165, Math.min(w - 40, h / 2 + 10));
        diametro = Math.max(90, diametro);

        int xRosca = layoutHorizontal ? 12 : (w - diametro) / 2;
        int yRosca = layoutHorizontal ? (h - diametro) / 2 : 8;

        double anguloAtual = 90.0;
        for (int i = 0; i < fatias.size(); i++) {
            FatiaRosca fatia = fatias.get(i);
            double extensao = (i == fatias.size() - 1)
                    ? -(anguloAtual - (-270.0))
                    : -(fatia.valor().doubleValue() / soma.doubleValue()) * 360.0;
            Color cor = TemaVisual.PALETA_GRAFICOS[i % TemaVisual.PALETA_GRAFICOS.length];
            g2.setColor(cor);
            g2.fill(new Arc2D.Double(xRosca, yRosca, diametro, diametro,
                    anguloAtual, extensao, Arc2D.PIE));
            anguloAtual += extensao;
        }

        // Furo central da rosca
        double diamInterno = diametro * 0.62;
        double xInt = xRosca + (diametro - diamInterno) / 2.0;
        double yInt = yRosca + (diametro - diamInterno) / 2.0;
        g2.setColor(TemaVisual.COR_CARD);
        g2.fill(new Ellipse2D.Double(xInt, yInt, diamInterno, diamInterno));

        // Texto no centro da rosca
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(TemaVisual.COR_TEXTO_SUAVE);
        FontMetrics fmTit = g2.getFontMetrics();
        int centroX = xRosca + diametro / 2;
        int centroY = yRosca + diametro / 2;
        g2.drawString(tituloCentro, centroX - fmTit.stringWidth(tituloCentro) / 2, centroY - 4);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(TemaVisual.COR_TEXTO);
        FontMetrics fmVal = g2.getFontMetrics();
        g2.drawString(valorCentro, centroX - fmVal.stringWidth(valorCentro) / 2, centroY + 13);

        // Legenda
        int xLeg = layoutHorizontal ? xRosca + diametro + 22 : 12;
        int yLeg = layoutHorizontal ? Math.max(16, (h - Math.min(fatias.size(), 6) * 28) / 2)
                : yRosca + diametro + 18;
        int larguraLeg = w - xLeg - 8;

        int maxItens = Math.min(fatias.size(), 6);
        for (int i = 0; i < maxItens; i++) {
            FatiaRosca fatia = fatias.get(i);
            Color cor = TemaVisual.PALETA_GRAFICOS[i % TemaVisual.PALETA_GRAFICOS.length];
            BigDecimal pct = fatia.valor().multiply(new BigDecimal("100"))
                    .divide(soma, 2, RoundingMode.HALF_UP);

            g2.setColor(cor);
            g2.fillRoundRect(xLeg, yLeg, 12, 12, 4, 4);

            String txtPct = FormatadorNumero.formatarPercentual(pct);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fmP = g2.getFontMetrics();
            int largPct = fmP.stringWidth(txtPct);

            g2.setColor(TemaVisual.COR_TEXTO_SUAVE);
            g2.drawString(txtPct, xLeg + larguraLeg - largPct, yLeg + 11);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(TemaVisual.COR_TEXTO);
            String nome = truncar(g2.getFontMetrics(), fatia.rotulo(), larguraLeg - largPct - 24);
            g2.drawString(nome, xLeg + 18, yLeg + 11);

            yLeg += 26;
        }
        g2.dispose();
    }

    private static String truncar(FontMetrics fm, String texto, int maxLargura) {
        if (texto == null) {
            return "";
        }
        if (fm.stringWidth(texto) <= maxLargura || maxLargura <= 20) {
            return texto;
        }
        int fim = texto.length();
        while (fim > 1 && fm.stringWidth(texto.substring(0, fim) + "...") > maxLargura) {
            fim--;
        }
        return texto.substring(0, fim) + "...";
    }

    /**
     * Fatia representada no gráfico de rosca.
     */
    public record FatiaRosca(String rotulo, BigDecimal valor) {
    }
}
