package br.edu.utfpr.coffeecandy.distribuicao.view;

import br.edu.utfpr.coffeecandy.distribuicao.controller.RelatorioController;
import br.edu.utfpr.coffeecandy.distribuicao.controller.RelatorioController.ResumoSistema;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.view.componentes.GraficoBarrasHorizontal;
import br.edu.utfpr.coffeecandy.distribuicao.view.componentes.GraficoBarrasHorizontal.ItemBarra;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.EntidadeTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Painel inicial (Dashboard Executivo) com KPIs em destaque, gráfico de barras
 * de faturamento por fornecedor e tabela de últimos pedidos movimentados.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelInicio extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient RelatorioController relatorioController;

    private final JLabel lblFaturamentoAcumulado = new JLabel("R$ 0,00");
    private final JLabel lblSubFaturamento = new JLabel("0 pedidos faturados");

    private final JLabel lblComissoesAcumuladas = new JLabel("R$ 0,00");
    private final JLabel lblSubComissoes = new JLabel("0 representantes ativos");

    private final JLabel lblValorAberto = new JLabel("R$ 0,00");
    private final JLabel lblSubPedidosAbertos = new JLabel("0 pedidos em aberto");

    private final JLabel lblBaseAtiva = new JLabel("0 clientes");
    private final JLabel lblSubBaseAtiva = new JLabel("0 produtos • 0 fornecedores");

    private final GraficoBarrasHorizontal graficoFornecedores = new GraficoBarrasHorizontal();
    private final PedidosRecentesTableModel recentesModel = new PedidosRecentesTableModel();

    public PainelInicio(RelatorioController relatorioController,
                        Runnable acaoNovoPedido,
                        Runnable acaoIrPedidos,
                        Runnable acaoIrRelatorio) {
        super(new BorderLayout(0, 16));
        this.relatorioController = relatorioController;

        setBackground(TemaVisual.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Cabeçalho responsivo (sem sobreposição)
        JPanel atalhos = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        atalhos.setOpaque(false);
        JButton btnNovoPedido = TemaVisual.criarBotaoPrimario("+ Novo Pedido");
        btnNovoPedido.addActionListener(e -> acaoNovoPedido.run());
        JButton btnVerPedidos = TemaVisual.criarBotaoSecundario("Pedidos");
        btnVerPedidos.addActionListener(e -> acaoIrPedidos.run());
        JButton btnRelatorio = TemaVisual.criarBotaoSecundario("Faturamento");
        btnRelatorio.addActionListener(e -> acaoIrRelatorio.run());
        atalhos.add(btnNovoPedido);
        atalhos.add(btnVerPedidos);
        atalhos.add(btnRelatorio);

        JPanel cabecalho = TemaVisual.criarCabecalhoTela(
                "Visão Geral Comercial",
                "Indicadores consolidados de faturamento, comissões, carteira em aberto e desempenho por fornecedor.",
                atalhos
        );

        // 2. Linha de 4 KPIs com faixa colorida
        JPanel gradeKpis = new JPanel(new GridLayout(1, 4, 14, 0));
        gradeKpis.setOpaque(false);
        gradeKpis.add(criarCardKpi("Faturamento Acumulado", lblFaturamentoAcumulado,  // Roteiro Marco: quatro KPIs calculados a partir do banco, sem valores fixos na tela.
                lblSubFaturamento, TemaVisual.COR_SUCESSO));
        gradeKpis.add(criarCardKpi("Comissões Geradas", lblComissoesAcumuladas,
                lblSubComissoes, TemaVisual.COR_PRIMARIA));
        gradeKpis.add(criarCardKpi("Carteira em Aberto", lblValorAberto,
                lblSubPedidosAbertos, TemaVisual.COR_AVISO));
        gradeKpis.add(criarCardKpi("Base Comercial Ativa", lblBaseAtiva,
                lblSubBaseAtiva, TemaVisual.COR_AZUL));

        JPanel blocoSuperior = new JPanel(new BorderLayout(0, 16));
        blocoSuperior.setOpaque(false);
        blocoSuperior.add(cabecalho, BorderLayout.NORTH);
        blocoSuperior.add(gradeKpis, BorderLayout.SOUTH);
        add(blocoSuperior, BorderLayout.NORTH);

        // 3. Área visual central dividida em 2 colunas: Gráfico + Últimos Pedidos
        JPanel areaVisual = new JPanel(new GridLayout(1, 2, 16, 0));
        areaVisual.setOpaque(false);

        JPanel cardGrafico = TemaVisual.criarPainelCard();
        cardGrafico.setLayout(new BorderLayout(0, 12));
        JPanel cabGrafico = new JPanel(new BorderLayout(0, 2));
        cabGrafico.setOpaque(false);
        JLabel lblTitGraf = new JLabel("Faturamento por Fornecedor Representado");
        lblTitGraf.setFont(TemaVisual.FONTE_SECAO);
        lblTitGraf.setForeground(TemaVisual.COR_TEXTO);
        JLabel lblSubGraf = new JLabel("Participação acumulada das indústrias nos pedidos faturados");
        lblSubGraf.setFont(TemaVisual.FONTE_SUBTITULO);
        lblSubGraf.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        cabGrafico.add(lblTitGraf, BorderLayout.NORTH);
        cabGrafico.add(lblSubGraf, BorderLayout.SOUTH);
        cardGrafico.add(cabGrafico, BorderLayout.NORTH);
        cardGrafico.add(graficoFornecedores, BorderLayout.CENTER);

        JPanel cardRecentes = TemaVisual.criarPainelCard();
        cardRecentes.setLayout(new BorderLayout(0, 12));
        JPanel cabRecentes = new JPanel(new BorderLayout(0, 2));
        cabRecentes.setOpaque(false);
        JLabel lblTitRec = new JLabel("Últimos Pedidos Lançados");
        lblTitRec.setFont(TemaVisual.FONTE_SECAO);
        lblTitRec.setForeground(TemaVisual.COR_TEXTO);
        JLabel lblSubRec = new JLabel("Movimentações mais recentes registradas pela equipe de vendas");
        lblSubRec.setFont(TemaVisual.FONTE_SUBTITULO);
        lblSubRec.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        cabRecentes.add(lblTitRec, BorderLayout.NORTH);
        cabRecentes.add(lblSubRec, BorderLayout.SOUTH);
        cardRecentes.add(cabRecentes, BorderLayout.NORTH);

        JTable tabelaRecentes = new JTable(recentesModel);
        TemaVisual.estilizarTabela(tabelaRecentes);
        tabelaRecentes.getColumnModel().getColumn(0).setMaxWidth(55);
        tabelaRecentes.getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        tabelaRecentes.getColumnModel().getColumn(1).setMinWidth(90);
        tabelaRecentes.getColumnModel().getColumn(1).setMaxWidth(100);
        tabelaRecentes.getColumnModel().getColumn(1)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        tabelaRecentes.getColumnModel().getColumn(2).setPreferredWidth(210);
        tabelaRecentes.getColumnModel().getColumn(3).setMinWidth(100);
        tabelaRecentes.getColumnModel().getColumn(3).setMaxWidth(118);
        tabelaRecentes.getColumnModel().getColumn(3)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_TEXTO));
        tabelaRecentes.getColumnModel().getColumn(4).setMinWidth(95);
        tabelaRecentes.getColumnModel().getColumn(4).setMaxWidth(105);
        tabelaRecentes.getColumnModel().getColumn(4).setCellRenderer(TemaVisual.renderizadorStatus());

        JScrollPane scrollRecentes = new JScrollPane(tabelaRecentes);
        scrollRecentes.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA));
        scrollRecentes.getViewport().setBackground(TemaVisual.COR_CARD);
        cardRecentes.add(scrollRecentes, BorderLayout.CENTER);

        areaVisual.add(cardGrafico);
        areaVisual.add(cardRecentes);
        add(areaVisual, BorderLayout.CENTER);

        // 4. Rodapé compacto com resumo das regras do domínio
        JPanel rodapeInfo = TemaVisual.criarPainelCard();
        rodapeInfo.setLayout(new BorderLayout());
        rodapeInfo.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel lblRegras = new JLabel(
                "Regras ativas: atendimento exclusivo por setor comercial • pedidos multimarcas com preço congelado no item • "
                        + "inativação automática para preservar histórico fiscal.");
        lblRegras.setFont(TemaVisual.FONTE_SUBTITULO);
        lblRegras.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        rodapeInfo.add(lblRegras, BorderLayout.CENTER);
        add(rodapeInfo, BorderLayout.SOUTH);
    }

    private JPanel criarCardKpi(String titulo, JLabel lblValorPrincipal, JLabel lblDetalhe, Color corDestaque) {
        JPanel card = TemaVisual.criarPainelCardDestaque(corDestaque);
        card.setLayout(new BorderLayout(0, 6));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(TemaVisual.FONTE_ROTULO);
        lblTitulo.setForeground(TemaVisual.COR_TEXTO_SUAVE);

        lblValorPrincipal.setFont(TemaVisual.FONTE_CARD_VALOR);
        lblValorPrincipal.setForeground(corDestaque);

        lblDetalhe.setFont(TemaVisual.FONTE_SUBTITULO);
        lblDetalhe.setForeground(TemaVisual.COR_TEXTO_SUAVE);

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValorPrincipal, BorderLayout.CENTER);
        card.add(lblDetalhe, BorderLayout.SOUTH);
        return card;
    }

    public void atualizarIndicadores() {
        try {
            ResumoSistema r = relatorioController.carregarResumoSistema();
            lblFaturamentoAcumulado.setText(FormatadorNumero.formatarMoeda(r.faturamentoAcumulado()));
            lblSubFaturamento.setText(r.pedidosFaturados() + " pedidos faturados no histórico");

            lblComissoesAcumuladas.setText(FormatadorNumero.formatarMoeda(r.comissoesAcumuladas()));
            lblSubComissoes.setText(r.representantesAtivos() + " representantes ativos");

            lblValorAberto.setText(FormatadorNumero.formatarMoeda(r.valorEmAberto()));
            lblSubPedidosAbertos.setText(r.pedidosAbertos() + " pedido(s) em aberto");

            lblBaseAtiva.setText(r.clientesAtivos() + " clientes");
            lblSubBaseAtiva.setText(r.produtosAtivos() + " produtos • " + r.fornecedoresAtivos() + " fornecedores");

            List<ItemBarra> barras = r.faturamentoPorFornecedor().stream()
                    .map(l -> new ItemBarra(l.getDescricao(), l.getValorFaturado()))
                    .collect(Collectors.toList());
            graficoFornecedores.definirDados(barras, "Nenhum pedido faturado até o momento.");
            recentesModel.setDados(r.pedidosRecentes());
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
    }

    private static final class PedidosRecentesTableModel extends EntidadeTableModel<Pedido> {
        private static final long serialVersionUID = 1L;

        PedidosRecentesTableModel() {
            super("Nº", "Data", "Cliente", "Total", "Status");
        }

        @Override
        protected Object obterValorColuna(Pedido p, int coluna) {
            return switch (coluna) {
                case 0 -> p.getId();
                case 1 -> ConversorData.formatar(p.getDataPedido());
                case 2 -> p.getCliente() != null ? p.getCliente().getNome() : "";
                case 3 -> FormatadorNumero.formatarMoeda(p.calcularTotal());
                case 4 -> p.getStatus();
                default -> "";
            };
        }
    }
}
