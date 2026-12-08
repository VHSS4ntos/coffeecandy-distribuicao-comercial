package br.edu.utfpr.coffeecandy.distribuicao.view.pedido;

import br.edu.utfpr.coffeecandy.distribuicao.controller.PedidoController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.FiltroPedido;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.ItemPedidoTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.PedidoTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;
import com.toedter.calendar.JDateChooser;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Painel de consulta multicritério, lançamento, faturamento e cancelamento de {@link Pedido}.
 *
 * @author Equipe CoffeeCandy
 */
public final class PainelPedidos extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient PedidoController controller;

    private final JDateChooser dtInicial = TemaVisual.criarSeletorData();
    private final JDateChooser dtFinal = TemaVisual.criarSeletorData();
    private final JComboBox<StatusPedido> cmbStatus = new JComboBox<>();
    private final JComboBox<Setor> cmbSetor = new JComboBox<>();
    private final JComboBox<Representante> cmbRepresentante = new JComboBox<>();
    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<Fornecedor> cmbFornecedor = new JComboBox<>();

    private final PedidoTableModel pedidoTableModel = new PedidoTableModel();
    private final JTable tabelaPedidos = new JTable(pedidoTableModel);

    private final ItemPedidoTableModel itemPreviewModel = new ItemPedidoTableModel();
    private final JTable tabelaItensPreview = new JTable(itemPreviewModel);
    private final JLabel lblResumoDetalhe = new JLabel("Selecione um pedido acima para visualizar seus itens.");
    private final JLabel lblRodapePedidos = new JLabel("0 pedidos");

    public PainelPedidos(PedidoController controller) {
        super(new BorderLayout(0, 14));
        this.controller = controller;
        setBackground(TemaVisual.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(criarPainelSuperior(), BorderLayout.NORTH);
        add(criarPainelCentral(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
    }

    private JPanel criarPainelSuperior() {
        JPanel norte = new JPanel(new BorderLayout(0, 14));
        norte.setOpaque(false);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);

        JButton btnNovo = TemaVisual.criarBotaoPrimario("+ Novo Pedido");
        btnNovo.addActionListener(e -> abrirNovoPedido());

        JButton btnAbrir = TemaVisual.criarBotaoSecundario("Abrir / Editar");
        btnAbrir.addActionListener(e -> acaoAbrirOuEditar());

        JButton btnFaturar = TemaVisual.criarBotaoSucesso("Faturar");  // Roteiro Breno: ação Faturar grava o snapshot da comissão.
        btnFaturar.addActionListener(e -> acaoFaturar());

        JButton btnCancelar = TemaVisual.criarBotaoAviso("Cancelar Pedido");
        btnCancelar.addActionListener(e -> acaoCancelar());

        JButton btnExcluir = TemaVisual.criarBotaoPerigo("Excluir");
        btnExcluir.addActionListener(e -> acaoExcluir());

        acoes.add(btnNovo);
        acoes.add(btnAbrir);
        acoes.add(btnFaturar);
        acoes.add(btnCancelar);
        acoes.add(btnExcluir);

        norte.add(TemaVisual.criarCabecalhoTela(
                "Pedidos de Venda",
                "Lançamento multimarca por representante, faturamento e consulta multicritério.",
                acoes
        ), BorderLayout.NORTH);

        // Card de filtros
        JPanel cardFiltro = TemaVisual.criarPainelCard();
        cardFiltro.setLayout(new GridBagLayout());

        configurarComboComTodos(cmbStatus, "Todos os status");
        configurarComboComTodos(cmbSetor, "Todos os setores");
        configurarComboComTodos(cmbRepresentante, "Todos os representantes");
        configurarComboComTodos(cmbCliente, "Todos os clientes");
        configurarComboComTodos(cmbFornecedor, "Todos os fornecedores");

        cardFiltro.add(TemaVisual.criarRotulo("Emissão De:"), gbc(0, 0, 1, 0.15));
        cardFiltro.add(TemaVisual.criarRotulo("Até:"), gbc(1, 0, 1, 0.15));
        cardFiltro.add(TemaVisual.criarRotulo("Status:"), gbc(2, 0, 1, 0.18));
        cardFiltro.add(TemaVisual.criarRotulo("Setor:"), gbc(3, 0, 1, 0.25));
        cardFiltro.add(TemaVisual.criarRotulo("Fornecedor (nos itens):"), gbc(4, 0, 1, 0.27));

        cardFiltro.add(dtInicial, gbc(0, 1, 1, 0.15));
        cardFiltro.add(dtFinal, gbc(1, 1, 1, 0.15));
        cardFiltro.add(cmbStatus, gbc(2, 1, 1, 0.18));
        cardFiltro.add(cmbSetor, gbc(3, 1, 1, 0.25));
        cardFiltro.add(cmbFornecedor, gbc(4, 1, 1, 0.27));

        cardFiltro.add(TemaVisual.criarRotulo("Representante:"), gbc(0, 2, 2, 0.34));
        cardFiltro.add(TemaVisual.criarRotulo("Cliente:"), gbc(2, 2, 2, 0.40));
        cardFiltro.add(new JLabel(""), gbc(4, 2, 1, 0.26));

        cardFiltro.add(cmbRepresentante, gbc(0, 3, 2, 0.34));
        cardFiltro.add(cmbCliente, gbc(2, 3, 2, 0.40));

        JPanel botoesFiltro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoesFiltro.setOpaque(false);
        JButton btnFiltrar = TemaVisual.criarBotaoSecundario("Aplicar Filtros");
        btnFiltrar.addActionListener(e -> consultarPedidos());
        JButton btnLimpar = TemaVisual.criarBotaoSecundario("Limpar");
        btnLimpar.addActionListener(e -> limparFiltros());
        botoesFiltro.add(btnFiltrar);
        botoesFiltro.add(btnLimpar);
        cardFiltro.add(botoesFiltro, gbc(4, 3, 1, 0.26));

        norte.add(cardFiltro, BorderLayout.SOUTH);
        return norte;
    }

    private JSplitPane criarPainelCentral() {
        TemaVisual.estilizarTabela(tabelaPedidos);
        tabelaPedidos.getColumnModel().getColumn(0).setMinWidth(48);
        tabelaPedidos.getColumnModel().getColumn(0).setMaxWidth(58);
        tabelaPedidos.getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.CENTER, TemaVisual.COR_PRIMARIA));

        tabelaPedidos.getColumnModel().getColumn(1).setMinWidth(92);
        tabelaPedidos.getColumnModel().getColumn(1).setPreferredWidth(96);
        tabelaPedidos.getColumnModel().getColumn(1)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));

        tabelaPedidos.getColumnModel().getColumn(2).setMinWidth(96);
        tabelaPedidos.getColumnModel().getColumn(2).setPreferredWidth(102);
        tabelaPedidos.getColumnModel().getColumn(2)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));

        tabelaPedidos.getColumnModel().getColumn(3).setPreferredWidth(175);
        tabelaPedidos.getColumnModel().getColumn(4).setPreferredWidth(145);
        tabelaPedidos.getColumnModel().getColumn(5).setPreferredWidth(165);

        tabelaPedidos.getColumnModel().getColumn(6).setMinWidth(52);
        tabelaPedidos.getColumnModel().getColumn(6).setMaxWidth(62);
        tabelaPedidos.getColumnModel().getColumn(6)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));

        tabelaPedidos.getColumnModel().getColumn(7).setMinWidth(108);
        tabelaPedidos.getColumnModel().getColumn(7).setPreferredWidth(116);
        tabelaPedidos.getColumnModel().getColumn(7)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_TEXTO));

        tabelaPedidos.getColumnModel().getColumn(8).setMinWidth(94);
        tabelaPedidos.getColumnModel().getColumn(8).setPreferredWidth(102);
        tabelaPedidos.getColumnModel().getColumn(8)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.RIGHT));

        tabelaPedidos.getColumnModel().getColumn(9).setMinWidth(98);
        tabelaPedidos.getColumnModel().getColumn(9).setMaxWidth(108);
        tabelaPedidos.getColumnModel().getColumn(9).setCellRenderer(TemaVisual.renderizadorStatus());

        tabelaPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarDetalheSelecionado();
            }
        });
        tabelaPedidos.addMouseListener(new MouseAdapter() {  // Roteiro Breno: mestre-detalhe — selecionar pedido atualiza a tabela de itens.
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabelaPedidos.getSelectedRow() >= 0) {
                    acaoAbrirOuEditar();
                }
            }
        });

        JScrollPane scrollPedidos = new JScrollPane(tabelaPedidos);
        scrollPedidos.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA));
        scrollPedidos.getViewport().setBackground(TemaVisual.COR_CARD);

        // Painel inferior com prévia dos itens do pedido selecionado
        JPanel painelItens = TemaVisual.criarPainelCard();
        painelItens.setLayout(new BorderLayout(0, 8));
        lblResumoDetalhe.setFont(TemaVisual.FONTE_ROTULO);
        lblResumoDetalhe.setForeground(TemaVisual.COR_TEXTO);
        painelItens.add(lblResumoDetalhe, BorderLayout.NORTH);

        TemaVisual.estilizarTabela(tabelaItensPreview);
        tabelaItensPreview.getColumnModel().getColumn(0).setMinWidth(80);
        tabelaItensPreview.getColumnModel().getColumn(0).setMaxWidth(95);
        tabelaItensPreview.getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.CENTER, TemaVisual.COR_PRIMARIA));
        tabelaItensPreview.getColumnModel().getColumn(1).setPreferredWidth(290);
        tabelaItensPreview.getColumnModel().getColumn(2).setPreferredWidth(155);
        tabelaItensPreview.getColumnModel().getColumn(3).setMinWidth(58);
        tabelaItensPreview.getColumnModel().getColumn(3).setMaxWidth(70);
        tabelaItensPreview.getColumnModel().getColumn(3)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        tabelaItensPreview.getColumnModel().getColumn(4).setPreferredWidth(105);
        tabelaItensPreview.getColumnModel().getColumn(4)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.RIGHT));
        tabelaItensPreview.getColumnModel().getColumn(5).setPreferredWidth(110);
        tabelaItensPreview.getColumnModel().getColumn(5)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.RIGHT));
        tabelaItensPreview.getColumnModel().getColumn(6).setPreferredWidth(90);
        tabelaItensPreview.getColumnModel().getColumn(6)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.RIGHT));
        tabelaItensPreview.getColumnModel().getColumn(7).setPreferredWidth(115);
        tabelaItensPreview.getColumnModel().getColumn(7)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_TEXTO));

        JScrollPane scrollItens = new JScrollPane(tabelaItensPreview);
        scrollItens.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA));
        scrollItens.getViewport().setBackground(TemaVisual.COR_CARD);
        painelItens.add(scrollItens, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollPedidos, painelItens);
        split.setResizeWeight(0.58);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        return split;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        lblRodapePedidos.setFont(TemaVisual.FONTE_SUBTITULO);
        lblRodapePedidos.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        JLabel dica = new JLabel("Duplo clique em um pedido para abrir seus detalhes ou editar.");
        dica.setFont(TemaVisual.FONTE_SUBTITULO);
        dica.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        rodape.add(lblRodapePedidos, BorderLayout.WEST);
        rodape.add(dica, BorderLayout.EAST);
        return rodape;
    }

    private <E> void configurarComboComTodos(JComboBox<E> combo, String textoNulo) {
        combo.setFont(TemaVisual.FONTE_PADRAO);
        combo.setRenderer(new DialogPedido.RenderizadorOpcaoNula<>(textoNulo));
    }

    public void atualizarTela() {
        recarregarOpcoesFiltros();
        consultarPedidos();
    }

    private void recarregarOpcoesFiltros() {
        try {
            StatusPedido stSel = (StatusPedido) cmbStatus.getSelectedItem();
            DefaultComboBoxModel<StatusPedido> stModel = new DefaultComboBoxModel<>();
            stModel.addElement(null);
            for (StatusPedido st : StatusPedido.values()) {
                stModel.addElement(st);
            }
            cmbStatus.setModel(stModel);
            cmbStatus.setSelectedItem(stSel);

            preencherComboFiltro(cmbSetor, controller.listarTodosSetores());
            preencherComboFiltro(cmbRepresentante, controller.listarTodosRepresentantes());
            preencherComboFiltro(cmbCliente, controller.listarTodosClientes());
            preencherComboFiltro(cmbFornecedor, controller.listarTodosFornecedores());
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
    }

    private <E> void preencherComboFiltro(JComboBox<E> combo, List<E> itens) {
        Object selecionado = combo.getSelectedItem();
        DefaultComboBoxModel<E> model = new DefaultComboBoxModel<>();
        model.addElement(null);
        for (E item : itens) {
            model.addElement(item);
        }
        combo.setModel(model);
        if (selecionado != null) {
            combo.setSelectedItem(selecionado);
        }
    }

    private void limparFiltros() {
        dtInicial.setDate(null);
        dtFinal.setDate(null);
        cmbStatus.setSelectedItem(null);
        cmbSetor.setSelectedItem(null);
        cmbRepresentante.setSelectedItem(null);
        cmbCliente.setSelectedItem(null);
        cmbFornecedor.setSelectedItem(null);
        consultarPedidos();
    }

    public void consultarPedidos() {
        try {
            FiltroPedido filtro = new FiltroPedido();
            filtro.setDataInicial(ConversorData.paraLocalDate(dtInicial.getDate()));
            filtro.setDataFinal(ConversorData.paraLocalDate(dtFinal.getDate()));
            filtro.setStatus((StatusPedido) cmbStatus.getSelectedItem());
            filtro.setSetor((Setor) cmbSetor.getSelectedItem());
            filtro.setRepresentante((Representante) cmbRepresentante.getSelectedItem());
            filtro.setCliente((Cliente) cmbCliente.getSelectedItem());
            filtro.setFornecedor((Fornecedor) cmbFornecedor.getSelectedItem());

            List<Pedido> pedidos = controller.consultar(filtro);
            pedidoTableModel.setDados(pedidos);

            BigDecimal soma = pedidos.stream()
                    .map(Pedido::calcularTotal)
                    .reduce(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
            lblRodapePedidos.setText(pedidos.size() + " pedido(s) listado(s)  •  Soma na listagem: "
                    + FormatadorNumero.formatarMoeda(soma));

            if (!pedidos.isEmpty()) {
                tabelaPedidos.setRowSelectionInterval(0, 0);
            } else {
                atualizarDetalheSelecionado();
            }
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
    }

    private void atualizarDetalheSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha < 0) {
            itemPreviewModel.setDados(List.of());
            lblResumoDetalhe.setText("Selecione um pedido acima para visualizar seus itens.");
            return;
        }
        Pedido p = pedidoTableModel.getItemEm(tabelaPedidos.convertRowIndexToModel(linha));
        itemPreviewModel.setDados(p.getItens());
        String forn = p.getFornecedores().stream()
                .map(Fornecedor::getNomeFantasia)
                .collect(Collectors.joining(", "));
        String obs = (p.getObservacoes() == null || p.getObservacoes().isBlank())
                ? "" : "  |  Obs.: " + p.getObservacoes();
        lblResumoDetalhe.setText("Itens do Pedido nº " + p.getId()
                + "  •  Fornecedores: " + (forn.isEmpty() ? "-" : forn) + obs);
    }

    private Pedido obterPedidoSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha < 0) {
            MensagensUI.aviso(this, "Selecione um pedido na tabela.");
            return null;
        }
        return pedidoTableModel.getItemEm(tabelaPedidos.convertRowIndexToModel(linha));
    }

    public void abrirNovoPedido() {
        Window pai = SwingUtilities.getWindowAncestor(this);
        DialogPedido dialog = new DialogPedido(pai, controller, null);
        dialog.setVisible(true);
        if (dialog.isConfirmado()) {
            atualizarTela();  // Roteiro Breno: breakpoint PainelPedidos:391 — atualizarTela() após salvar.
        }
    }

    private void acaoAbrirOuEditar() {
        Pedido p = obterPedidoSelecionado();
        if (p == null) {
            return;
        }
        Window pai = SwingUtilities.getWindowAncestor(this);
        DialogPedido dialog = new DialogPedido(pai, controller, p);
        dialog.setVisible(true);
        if (dialog.isConfirmado()) {
            consultarPedidos();
        }
    }

    private void acaoFaturar() {
        Pedido p = obterPedidoSelecionado();
        if (p == null) {
            return;
        }
        if (!p.isAlteravel()) {
            MensagensUI.aviso(this, "Somente pedidos com status Aberto podem ser faturados.");
            return;
        }

        JDateChooser seletorFaturamento = TemaVisual.criarSeletorData();
        seletorFaturamento.setDate(ConversorData.paraDate(LocalDate.now()));

        JPanel painel = new JPanel(new GridBagLayout());
        painel.add(new JLabel("Pedido nº " + p.getId() + " - Cliente: " + p.getCliente().getNome()),
                gbc(0, 0, 1, 1.0));
        painel.add(new JLabel("Valor Total: " + FormatadorNumero.formatarMoeda(p.calcularTotal())
                + "  (Comissão: " + FormatadorNumero.formatarMoeda(p.calcularComissao()) + ")"),
                gbc(0, 1, 1, 1.0));
        painel.add(TemaVisual.criarRotulo("Data do Faturamento:"), gbc(0, 2, 1, 1.0));
        painel.add(seletorFaturamento, gbc(0, 3, 1, 1.0));

        int opcao = JOptionPane.showConfirmDialog(
                this, painel, "Faturar Pedido nº " + p.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (opcao == JOptionPane.OK_OPTION) {
            try {
                LocalDate dataFat = ConversorData.paraLocalDate(seletorFaturamento.getDate());
                controller.faturar(p.getId(), dataFat);
                MensagensUI.informacao(this, "Pedido nº " + p.getId() + " faturado com sucesso!");
                consultarPedidos();
            } catch (Exception ex) {
                MensagensUI.tratarErro(this, ex);
            }
        }
    }

    private void acaoCancelar() {
        Pedido p = obterPedidoSelecionado();
        if (p == null) {
            return;
        }
        if (!p.isAlteravel()) {
            MensagensUI.aviso(this, "Somente pedidos em aberto podem ser cancelados.");
            return;
        }
        if (MensagensUI.confirmar(this,
                "Confirma o cancelamento do Pedido nº " + p.getId()
                        + " do cliente \"" + p.getCliente().getNome() + "\"?",
                "Cancelar Pedido")) {
            try {
                controller.cancelar(p.getId());
                consultarPedidos();
            } catch (Exception ex) {
                MensagensUI.tratarErro(this, ex);
            }
        }
    }

    private void acaoExcluir() {
        Pedido p = obterPedidoSelecionado();
        if (p == null) {
            return;
        }
        if (MensagensUI.confirmar(this,
                "Confirma a exclusão definitiva do Pedido nº " + p.getId() + "?",
                "Excluir Pedido")) {
            try {
                controller.excluir(p.getId());
                consultarPedidos();
            } catch (Exception ex) {
                MensagensUI.tratarErro(this, ex);
            }
        }
    }

    private static GridBagConstraints gbc(int x, int y, int w, double pesoX) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = w;
        c.weightx = pesoX;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 6, 3, 6);
        return c;
    }
}
