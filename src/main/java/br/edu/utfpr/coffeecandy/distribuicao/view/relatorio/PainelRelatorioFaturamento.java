package br.edu.utfpr.coffeecandy.distribuicao.view.relatorio;

import br.edu.utfpr.coffeecandy.distribuicao.controller.RelatorioController;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.LinhaFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.TipoAgrupamento;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.view.componentes.GraficoRosca;
import br.edu.utfpr.coffeecandy.distribuicao.view.componentes.GraficoRosca.FatiaRosca;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.FaturamentoTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;
import com.toedter.calendar.JDateChooser;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Painel do Relatório de Faturamento com KPIs, tabela detalhada e gráfico
 * interativo de rosca (Donut Chart) para análise visual de participação.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelRelatorioFaturamento extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient RelatorioController controller;
    private final transient Map<String, JComponent> campos = new HashMap<>();

    private final JDateChooser dtInicial = TemaVisual.criarSeletorData();
    private final JDateChooser dtFinal = TemaVisual.criarSeletorData();
    private final JComboBox<TipoAgrupamento> cmbAgrupamento = new JComboBox<>(TipoAgrupamento.values());

    private final FaturamentoTableModel tableModel = new FaturamentoTableModel();
    private final JTable tabela = new JTable(tableModel);
    private final GraficoRosca graficoRosca = new GraficoRosca();
    private final JLabel lblSubtituloGrafico = new JLabel("Distribuição percentual no período");

    private final JLabel lblValorTotal = new JLabel("R$ 0,00");
    private final JLabel lblQtdLinhas = new JLabel("0");
    private final JLabel lblTituloCardExtra = new JLabel("Destaque do Período");
    private final JLabel lblValorCardExtra = new JLabel("-");

    public PainelRelatorioFaturamento(RelatorioController controller) {
        super(new BorderLayout(0, 14));
        this.controller = controller;

        setBackground(TemaVisual.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        LocalDate hoje = LocalDate.now();
        LocalDate inicioPadrao = hoje.getYear() <= 2026
                ? LocalDate.of(2026, 1, 1)
                : hoje.minusMonths(12);
        dtInicial.setDate(ConversorData.paraDate(inicioPadrao));
        dtFinal.setDate(ConversorData.paraDate(hoje));

        campos.put("dataInicial", dtInicial);
        campos.put("dataFinal", dtFinal);
        campos.put("agrupamento", cmbAgrupamento);

        add(criarPainelSuperior(), BorderLayout.NORTH);
        add(criarPainelCentral(), BorderLayout.CENTER);
    }

    private JPanel criarPainelSuperior() {
        JPanel norte = new JPanel(new BorderLayout(0, 14));
        norte.setOpaque(false);

        JPanel atalhosPeriodo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        atalhosPeriodo.setOpaque(false);

        JButton btn90Dias = TemaVisual.criarBotaoSecundario("Últimos 90 dias");
        btn90Dias.addActionListener(e -> definirPeriodoRapido(LocalDate.now().minusDays(90), LocalDate.now()));

        JButton btnAnoAtual = TemaVisual.criarBotaoSecundario("Ano Atual");
        btnAnoAtual.addActionListener(e -> definirPeriodoRapido(
                LocalDate.now().withDayOfYear(1), LocalDate.now()));

        JButton btnTodoHistorico = TemaVisual.criarBotaoSecundario("Todo o Histórico");
        btnTodoHistorico.addActionListener(e -> definirPeriodoRapido(
                LocalDate.of(2020, 1, 1), LocalDate.now()));

        atalhosPeriodo.add(btn90Dias);
        atalhosPeriodo.add(btnAnoAtual);
        atalhosPeriodo.add(btnTodoHistorico);

        norte.add(TemaVisual.criarCabecalhoTela(
                "Relatório Gerencial de Faturamento",
                "Consolida exclusivamente pedidos faturados pela data de faturamento, com participação e comissões.",
                atalhosPeriodo
        ), BorderLayout.NORTH);

        // Card de filtros estruturado em GridBagLayout (sem quebra/corte)
        JPanel barraFiltro = TemaVisual.criarPainelCard();
        barraFiltro.setLayout(new GridBagLayout());

        cmbAgrupamento.setFont(TemaVisual.FONTE_PADRAO);
        cmbAgrupamento.addActionListener(e -> gerarRelatorio());

        JButton btnConsultar = TemaVisual.criarBotaoPrimario("Gerar Relatório");
        btnConsultar.addActionListener(e -> gerarRelatorio());

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(2, 6, 2, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        barraFiltro.add(TemaVisual.criarRotulo("Faturado de:"), c);
        c.gridx = 1;
        barraFiltro.add(dtInicial, c);
        c.gridx = 2;
        barraFiltro.add(TemaVisual.criarRotulo("até:"), c);
        c.gridx = 3;
        barraFiltro.add(dtFinal, c);
        c.gridx = 4;
        c.insets = new Insets(2, 16, 2, 6);
        barraFiltro.add(TemaVisual.criarRotulo("Agrupar por:"), c);
        c.gridx = 5;
        c.insets = new Insets(2, 6, 2, 6);
        barraFiltro.add(cmbAgrupamento, c);
        c.gridx = 6;
        c.weightx = 1.0;
        c.anchor = GridBagConstraints.EAST;
        barraFiltro.add(btnConsultar, c);

        // Cards de KPI do relatório
        JPanel gradeCards = new JPanel(new GridLayout(1, 3, 14, 0));
        gradeCards.setOpaque(false);
        gradeCards.add(criarCardIndicador(new JLabel("Faturamento Total no Período"),
                lblValorTotal, TemaVisual.COR_SUCESSO));
        gradeCards.add(criarCardIndicador(new JLabel("Grupos com Faturamento"),
                lblQtdLinhas, TemaVisual.COR_AZUL));
        gradeCards.add(criarCardIndicador(lblTituloCardExtra,
                lblValorCardExtra, TemaVisual.COR_PRIMARIA));

        JPanel blocoMeio = new JPanel(new BorderLayout(0, 14));
        blocoMeio.setOpaque(false);
        blocoMeio.add(barraFiltro, BorderLayout.NORTH);
        blocoMeio.add(gradeCards, BorderLayout.SOUTH);

        norte.add(blocoMeio, BorderLayout.SOUTH);
        return norte;
    }

    private JPanel criarCardIndicador(JLabel lblTitulo, JLabel lblValor, Color corDestaque) {
        JPanel card = TemaVisual.criarPainelCardDestaque(corDestaque);
        card.setLayout(new BorderLayout(0, 6));
        lblTitulo.setFont(TemaVisual.FONTE_ROTULO);
        lblTitulo.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        lblValor.setFont(TemaVisual.FONTE_CARD_VALOR);
        lblValor.setForeground(corDestaque);
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    private JPanel criarPainelCentral() {
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        // Esquerda: Tabela detalhada (60%)
        TemaVisual.estilizarTabela(tabela);
        aplicarFormatacaoColunas();

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA));
        scroll.getViewport().setBackground(TemaVisual.COR_CARD);

        GridBagConstraints gbcTab = new GridBagConstraints();
        gbcTab.gridx = 0;
        gbcTab.gridy = 0;
        gbcTab.weightx = 0.62;
        gbcTab.weighty = 1.0;
        gbcTab.fill = GridBagConstraints.BOTH;
        gbcTab.insets = new Insets(0, 0, 0, 14);
        centro.add(scroll, gbcTab);

        // Direita: Card com Gráfico de Rosca (38%)
        JPanel cardGrafico = TemaVisual.criarPainelCard();
        cardGrafico.setLayout(new BorderLayout(0, 10));
        JPanel cabGraf = new JPanel(new BorderLayout(0, 2));
        cabGraf.setOpaque(false);
        JLabel lblTitGraf = new JLabel("Composição Visual da Receita");
        lblTitGraf.setFont(TemaVisual.FONTE_SECAO);
        lblTitGraf.setForeground(TemaVisual.COR_TEXTO);
        lblSubtituloGrafico.setFont(TemaVisual.FONTE_SUBTITULO);
        lblSubtituloGrafico.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        cabGraf.add(lblTitGraf, BorderLayout.NORTH);
        cabGraf.add(lblSubtituloGrafico, BorderLayout.SOUTH);
        cardGrafico.add(cabGraf, BorderLayout.NORTH);
        cardGrafico.add(graficoRosca, BorderLayout.CENTER);

        GridBagConstraints gbcGraf = new GridBagConstraints();
        gbcGraf.gridx = 1;
        gbcGraf.gridy = 0;
        gbcGraf.weightx = 0.38;
        gbcGraf.weighty = 1.0;
        gbcGraf.fill = GridBagConstraints.BOTH;
        centro.add(cardGrafico, gbcGraf);

        return centro;
    }

    private void aplicarFormatacaoColunas() {
        tabela.getColumnModel().getColumn(0).setPreferredWidth(205);
        tabela.getColumnModel().getColumn(1).setMinWidth(125);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(135);
        tabela.getColumnModel().getColumn(1)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        tabela.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabela.getColumnModel().getColumn(2)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_TEXTO));
        tabela.getColumnModel().getColumn(3).setPreferredWidth(165);
        tabela.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorBarraParticipacao());

        if (tabela.getColumnCount() > 4) {
            tabela.getColumnModel().getColumn(4).setPreferredWidth(130);
            tabela.getColumnModel().getColumn(4)
                    .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_PRIMARIA));
        }
    }

    private void definirPeriodoRapido(LocalDate inicio, LocalDate fim) {
        dtInicial.setDate(ConversorData.paraDate(inicio));
        dtFinal.setDate(ConversorData.paraDate(fim));
        gerarRelatorio();
    }

    public void gerarRelatorio() {
        try {
            LocalDate inicio = ConversorData.paraLocalDate(dtInicial.getDate());
            LocalDate fim = ConversorData.paraLocalDate(dtFinal.getDate());
            TipoAgrupamento agrupamento = (TipoAgrupamento) cmbAgrupamento.getSelectedItem();

            List<LinhaFaturamento> linhas = controller.consultarFaturamento(inicio, fim, agrupamento);
            BigDecimal totalGeral = controller.calcularTotalGeral(linhas);

            tableModel.atualizarDados(linhas, agrupamento, totalGeral);
            aplicarFormatacaoColunas();

            lblValorTotal.setText(FormatadorNumero.formatarMoeda(totalGeral));
            lblQtdLinhas.setText(String.valueOf(linhas.size()));

            if (agrupamento == TipoAgrupamento.REPRESENTANTE) {
                lblTituloCardExtra.setText("Total de Comissões Devidas");
                lblValorCardExtra.setText(FormatadorNumero.formatarMoeda(
                        controller.calcularTotalComissoes(linhas)));
            } else {
                lblTituloCardExtra.setText("Líder no Período");
                lblValorCardExtra.setText(linhas.isEmpty() ? "Sem dados" : linhas.get(0).getDescricao());
            }

            lblSubtituloGrafico.setText("Participação " + agrupamento.getDescricao().toLowerCase());
            List<FatiaRosca> fatias = linhas.stream()
                    .map(l -> new FatiaRosca(l.getDescricao(), l.getValorFaturado()))
                    .collect(Collectors.toList());
            graficoRosca.definirDados(fatias, "Faturado", FormatadorNumero.formatarMoeda(totalGeral));
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex, campos);
        }
    }

    /**
     * Renderizador plano em Java2D para a barra horizontal de participação percentual.
     */
    private static final class RenderizadorBarraParticipacao extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private BigDecimal percentual = BigDecimal.ZERO;
        private Color corBarra = TemaVisual.COR_PRIMARIA;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
            this.percentual = value instanceof BigDecimal bd ? bd : BigDecimal.ZERO;
            this.corBarra = TemaVisual.PALETA_GRAFICOS[row % TemaVisual.PALETA_GRAFICOS.length];
            setBackground(isSelected ? TemaVisual.COR_SELECAO_TABELA
                    : (row % 2 == 0 ? TemaVisual.COR_LINHA_PAR : TemaVisual.COR_LINHA_IMPAR));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            String texto = FormatadorNumero.formatarPercentual(percentual);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int larguraTexto = 52;

            int xBarra = 10;
            int larguraTotal = Math.max(24, getWidth() - larguraTexto - 22);
            int alturaBarra = 10;
            int yBarra = (getHeight() - alturaBarra) / 2;

            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(xBarra, yBarra, larguraTotal, alturaBarra, 8, 8);

            double frac = Math.max(0.0, Math.min(1.0, percentual.doubleValue() / 100.0));
            int largPreenchida = (int) Math.round(larguraTotal * frac);
            if (largPreenchida > 0) {
                g2.setColor(corBarra);
                g2.fillRoundRect(xBarra, yBarra, Math.max(6, largPreenchida), alturaBarra, 8, 8);
            }

            g2.setColor(TemaVisual.COR_TEXTO);
            int tx = getWidth() - fm.stringWidth(texto) - 10;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(texto, tx, ty);
            g2.dispose();
        }
    }
}
