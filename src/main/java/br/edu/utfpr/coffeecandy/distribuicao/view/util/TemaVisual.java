package br.edu.utfpr.coffeecandy.distribuicao.view.util;

import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;
import com.toedter.calendar.JDateChooser;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Paleta de cores, tipografia e componentes customizados em Java2D (botões planos
 * arredondados, cards com faixa de destaque, tabelas modernas e badges de status).
 *
 * @author Equipe CoffeeCandy
 */
public final class TemaVisual {

    public static final Color COR_SIDEBAR = new Color(30, 22, 20);
    public static final Color COR_SIDEBAR_SELECIONADO = new Color(180, 95, 42);
    public static final Color COR_SIDEBAR_HOVER = new Color(48, 36, 32);

    public static final Color COR_FUNDO = new Color(241, 245, 249);
    public static final Color COR_CARD = Color.WHITE;
    public static final Color COR_BORDA = new Color(226, 232, 240);
    public static final Color COR_BORDA_CAMPO = new Color(203, 213, 225);

    public static final Color COR_PRIMARIA = new Color(168, 85, 34);
    public static final Color COR_SECUNDARIA = new Color(71, 85, 105);
    public static final Color COR_SUCESSO = new Color(21, 128, 61);
    public static final Color COR_PERIGO = new Color(185, 28, 28);
    public static final Color COR_AVISO = new Color(180, 83, 9);
    public static final Color COR_AZUL = new Color(37, 99, 235);

    public static final Color COR_TEXTO = new Color(15, 23, 42);
    public static final Color COR_TEXTO_SUAVE = new Color(100, 116, 139);
    public static final Color COR_CABECALHO_TABELA = new Color(248, 250, 252);
    public static final Color COR_LINHA_PAR = Color.WHITE;
    public static final Color COR_LINHA_IMPAR = new Color(248, 250, 252);
    public static final Color COR_SELECAO_TABELA = new Color(255, 237, 213);

    public static final Color[] PALETA_GRAFICOS = {
            new Color(180, 95, 42),
            new Color(37, 99, 235),
            new Color(21, 128, 61),
            new Color(147, 51, 234),
            new Color(217, 119, 6),
            new Color(14, 116, 144)
    };

    private static final String FAMILIA_FONTE = "Segoe UI";

    public static final Font FONTE_TITULO = new Font(FAMILIA_FONTE, Font.BOLD, 21);
    public static final Font FONTE_SUBTITULO = new Font(FAMILIA_FONTE, Font.PLAIN, 13);
    public static final Font FONTE_SECAO = new Font(FAMILIA_FONTE, Font.BOLD, 14);
    public static final Font FONTE_ROTULO = new Font(FAMILIA_FONTE, Font.BOLD, 12);
    public static final Font FONTE_CABECALHO_TABELA = new Font(FAMILIA_FONTE, Font.BOLD, 12);
    public static final Font FONTE_PADRAO = new Font(FAMILIA_FONTE, Font.PLAIN, 13);
    public static final Font FONTE_BOTAO = new Font(FAMILIA_FONTE, Font.BOLD, 12);
    public static final Font FONTE_CARD_VALOR = new Font(FAMILIA_FONTE, Font.BOLD, 23);

    private TemaVisual() {
    }

    public static JButton criarBotaoPrimario(String texto) {
        return new BotaoModerno(texto, COR_PRIMARIA, Color.WHITE, null);
    }

    public static JButton criarBotaoSucesso(String texto) {
        return new BotaoModerno(texto, COR_SUCESSO, Color.WHITE, null);
    }

    public static JButton criarBotaoPerigo(String texto) {
        return new BotaoModerno(texto, COR_PERIGO, Color.WHITE, null);
    }

    public static JButton criarBotaoAviso(String texto) {
        return new BotaoModerno(texto, COR_AVISO, Color.WHITE, null);
    }

    public static JButton criarBotaoSecundario(String texto) {
        return new BotaoModerno(texto, Color.WHITE, COR_TEXTO, COR_BORDA_CAMPO);
    }

    public static JLabel criarRotulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONTE_ROTULO);
        lbl.setForeground(COR_TEXTO);
        return lbl;
    }

    public static JTextField criarCampoTexto(int colunas) {
        return criarCampoTexto(colunas, null);
    }

    /**
     * Cria um campo de texto com um texto de exemplo exibido enquanto estiver vazio.
     *
     * @param colunas     largura preferida em colunas
     * @param placeholder texto de exemplo (não faz parte do valor do campo)
     * @return campo configurado com a identidade visual do sistema
     */
    public static JTextField criarCampoTexto(int colunas, String placeholder) {
        JTextField txt = new CampoTextoComPlaceholder(colunas, placeholder);
        txt.setFont(FONTE_PADRAO);
        txt.setForeground(COR_TEXTO);
        estilizarBordaCampo(txt);
        return txt;
    }

    /**
     * Cria um campo de texto já com a máscara e o placeholder correspondentes.
     *
     * @param mascara máscara de entrada (CPF, CNPJ, telefone, CEP, e-mail etc.)
     * @param colunas largura preferida em colunas
     * @return campo mascarado e estilizado
     */
    public static JTextField criarCampoMascarado(Mascara mascara, int colunas) {  // Roteiro Breno: fábrica combina máscara + placeholder + estilo.
        JTextField txt = criarCampoTexto(colunas, mascara.getPlaceholder());
        mascara.aplicar(txt);
        return txt;
    }

    /**
     * Cria uma área de texto com placeholder.
     *
     * @param linhas      número de linhas visíveis
     * @param colunas     número de colunas visíveis
     * @param placeholder texto de exemplo
     * @return área de texto estilizada
     */
    public static javax.swing.JTextArea criarAreaTexto(int linhas, int colunas, String placeholder) {
        javax.swing.JTextArea area = new AreaTextoComPlaceholder(linhas, colunas, placeholder);
        area.setFont(FONTE_PADRAO);
        area.setForeground(COR_TEXTO);
        return area;
    }

    public static void estilizarBordaCampo(JComponent comp) {
        comp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA_CAMPO),
                BorderFactory.createEmptyBorder(6, 9, 6, 9)
        ));
    }

    public static JDateChooser criarSeletorData() {
        JDateChooser chooser = new JDateChooser();
        chooser.setDateFormatString("dd/MM/yyyy");
        chooser.setFont(FONTE_PADRAO);
        chooser.setPreferredSize(new Dimension(142, 32));
        chooser.setMinimumSize(new Dimension(130, 32));
        return chooser;
    }

    public static JPanel criarPainelCard() {
        return new PainelCardArredondado(null);
    }

    public static JPanel criarPainelCardDestaque(Color corFaixaLateral) {
        return new PainelCardArredondado(corFaixaLateral);
    }

    public static Border bordaCard() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        );
    }

    /**
     * Cria um cabeçalho de tela responsivo em {@link GridBagLayout} que impede
     * sobreposição entre o título/subtítulo e os botões de ação.
     */
    public static JPanel criarCabecalhoTela(String titulo, String subtitulo, JPanel barraAcoes) {
        JPanel cabecalho = new JPanel(new GridBagLayout());
        cabecalho.setOpaque(false);

        JPanel textos = new JPanel(new BorderLayout(0, 3));
        textos.setOpaque(false);
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FONTE_TITULO);
        lblTitulo.setForeground(COR_TEXTO);
        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(FONTE_SUBTITULO);
        lblSub.setForeground(COR_TEXTO_SUAVE);
        textos.add(lblTitulo, BorderLayout.NORTH);
        textos.add(lblSub, BorderLayout.SOUTH);

        GridBagConstraints gbcTexto = new GridBagConstraints();
        gbcTexto.gridx = 0;
        gbcTexto.gridy = 0;
        gbcTexto.weightx = 1.0;
        gbcTexto.fill = GridBagConstraints.HORIZONTAL;
        gbcTexto.anchor = GridBagConstraints.WEST;
        gbcTexto.insets = new Insets(0, 0, 0, 12);
        cabecalho.add(textos, gbcTexto);

        if (barraAcoes != null) {
            GridBagConstraints gbcBotoes = new GridBagConstraints();
            gbcBotoes.gridx = 1;
            gbcBotoes.gridy = 0;
            gbcBotoes.weightx = 0;
            gbcBotoes.anchor = GridBagConstraints.EAST;
            cabecalho.add(barraAcoes, gbcBotoes);
        }
        return cabecalho;
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(FONTE_PADRAO);
        tabela.setRowHeight(34);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(new Color(241, 245, 249));
        tabela.setSelectionBackground(COR_SELECAO_TABELA);
        tabela.setSelectionForeground(COR_TEXTO);
        tabela.setFillsViewportHeight(true);
        tabela.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setPreferredSize(new Dimension(cabecalho.getPreferredSize().width, 36));
        cabecalho.setReorderingAllowed(false);
        cabecalho.setDefaultRenderer(new RenderizadorCabecalhoTabela());

        tabela.setDefaultRenderer(Object.class, new RenderizadorPadrao(SwingConstants.LEFT));
    }

    public static DefaultTableCellRenderer renderizadorAlinhado(int alinhamento) {
        return new RenderizadorPadrao(alinhamento);
    }

    public static DefaultTableCellRenderer renderizadorNegrito(int alinhamento, Color corTexto) {
        return new RenderizadorPadrao(alinhamento, FONTE_ROTULO, corTexto);
    }

    public static DefaultTableCellRenderer renderizadorStatus() {
        return new RenderizadorBadgeStatus();
    }

    private static Color ajustarBrilho(Color c, int delta) {
        int r = Math.max(0, Math.min(255, c.getRed() + delta));
        int g = Math.max(0, Math.min(255, c.getGreen() + delta));
        int b = Math.max(0, Math.min(255, c.getBlue() + delta));
        return new Color(r, g, b);
    }

    /**
     * Botão plano arredondado desenhado via Java2D para manter cores nítidas e
     * legíveis em qualquer Look and Feel.
     */
    private static final class BotaoModerno extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color corBase;
        private final Color corTexto;
        private final Color corBorda;
        private boolean mouseSobre;
        private boolean pressionado;

        BotaoModerno(String texto, Color corBase, Color corTexto, Color corBorda) {
            super(texto);
            this.corBase = corBase;
            this.corTexto = corTexto;
            this.corBorda = corBorda;

            setUI(new BasicButtonUI());
            setFont(FONTE_BOTAO);
            setForeground(corTexto);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    mouseSobre = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mouseSobre = false;
                    pressionado = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressionado = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressionado = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fundo = corBase;
            if (!isEnabled()) {
                fundo = new Color(226, 232, 240);
            } else if (pressionado) {
                fundo = ajustarBrilho(corBase, corBorda == null ? -26 : -16);
            } else if (mouseSobre) {
                fundo = ajustarBrilho(corBase, corBorda == null ? -14 : -8);
            }

            int w = getWidth();
            int h = getHeight();
            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);

            if (corBorda != null) {
                g2.setColor(mouseSobre ? ajustarBrilho(corBorda, -25) : corBorda);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            }

            g2.setFont(getFont());
            g2.setColor(isEnabled() ? corTexto : COR_TEXTO_SUAVE);
            FontMetrics fm = g2.getFontMetrics();
            int xTexto = (w - fm.stringWidth(getText())) / 2;
            int yTexto = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), xTexto, yTexto);
            g2.dispose();
        }
    }

    /**
     * Painel estilo Card com cantos arredondados e faixa lateral opcional de destaque.
     */
    private static final class PainelCardArredondado extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color corFaixa;

        PainelCardArredondado(Color corFaixa) {
            this.corFaixa = corFaixa;
            setOpaque(false);
            int margemEsq = corFaixa == null ? 16 : 20;
            setBorder(BorderFactory.createEmptyBorder(14, margemEsq, 14, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g2.setColor(COR_CARD);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);

            if (corFaixa != null) {
                g2.setColor(corFaixa);
                g2.fillRoundRect(0, 0, 6, h - 1, 12, 12);
                g2.fillRect(3, 0, 3, h - 1);
            }

            g2.setColor(COR_BORDA);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class RenderizadorCabecalhoTabela extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(FONTE_CABECALHO_TABELA);
            setBackground(COR_CABECALHO_TABELA);
            setForeground(new Color(71, 85, 105));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, COR_BORDA),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
            ));
            return this;
        }
    }

    private static final class RenderizadorPadrao extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final int alinhamento;
        private final Font fonteCustom;
        private final Color corTextoCustom;

        RenderizadorPadrao(int alinhamento) {
            this(alinhamento, null, null);
        }

        RenderizadorPadrao(int alinhamento, Font fonteCustom, Color corTextoCustom) {
            this.alinhamento = alinhamento;
            this.fonteCustom = fonteCustom;
            this.corTextoCustom = corTextoCustom;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(alinhamento);
            setFont(fonteCustom != null ? fonteCustom : FONTE_PADRAO);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (isSelected) {
                setBackground(COR_SELECAO_TABELA);
                setForeground(corTextoCustom != null ? corTextoCustom : COR_TEXTO);
            } else {
                setBackground(row % 2 == 0 ? COR_LINHA_PAR : COR_LINHA_IMPAR);
                setForeground(corTextoCustom != null ? corTextoCustom : COR_TEXTO);
            }
            String texto = value == null ? "" : value.toString();
            setToolTipText(texto.length() > 18 ? texto : null);
            return this;
        }
    }

    /**
     * Renderiza o status como uma pílula (badge) arredondada e colorida.
     */
    private static final class RenderizadorBadgeStatus extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        private Color corFundoBadge = new Color(241, 245, 249);
        private Color corTextoBadge = COR_TEXTO;
        private String rotuloBadge = "";

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
            setBackground(isSelected ? COR_SELECAO_TABELA
                    : (row % 2 == 0 ? COR_LINHA_PAR : COR_LINHA_IMPAR));

            if (value instanceof StatusPedido status) {
                rotuloBadge = status.getDescricao();
                switch (status) {
                    case ABERTO -> {
                        corFundoBadge = new Color(254, 243, 199);
                        corTextoBadge = new Color(146, 64, 14);
                    }
                    case FATURADO -> {
                        corFundoBadge = new Color(220, 252, 231);
                        corTextoBadge = new Color(22, 101, 52);
                    }
                    case CANCELADO -> {
                        corFundoBadge = new Color(254, 226, 226);
                        corTextoBadge = new Color(153, 27, 27);
                    }
                }
            } else if ("Ativo".equals(value)) {
                rotuloBadge = "Ativo";
                corFundoBadge = new Color(220, 252, 231);
                corTextoBadge = new Color(22, 101, 52);
            } else if ("Inativo".equals(value)) {
                rotuloBadge = "Inativo";
                corFundoBadge = new Color(254, 226, 226);
                corTextoBadge = new Color(153, 27, 27);
            } else {
                rotuloBadge = value == null ? "" : value.toString();
                corFundoBadge = new Color(241, 245, 249);
                corTextoBadge = COR_TEXTO;
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (rotuloBadge.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(new Font(FAMILIA_FONTE, Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();

            int larguraPilula = fm.stringWidth(rotuloBadge) + 20;
            int alturaPilula = 22;
            int x = (getWidth() - larguraPilula) / 2;
            int y = (getHeight() - alturaPilula) / 2;

            g2.setColor(corFundoBadge);
            g2.fillRoundRect(x, y, larguraPilula, alturaPilula, 12, 12);

            g2.setColor(corTextoBadge);
            int tx = x + (larguraPilula - fm.stringWidth(rotuloBadge)) / 2;
            int ty = y + (alturaPilula - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(rotuloBadge, tx, ty);
            g2.dispose();
        }
    }
}
