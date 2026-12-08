package br.edu.utfpr.coffeecandy.distribuicao.view.pedido;

import br.edu.utfpr.coffeecandy.distribuicao.controller.PedidoController;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.model.ItemPedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.ItemPedidoTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.Mascara;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;
import com.toedter.calendar.JDateChooser;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Diálogo modal completo para lançamento, edição e consulta detalhada de {@link Pedido}.
 *
 * @author Equipe CoffeeCandy
 */
public final class DialogPedido extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient PedidoController controller;
    private final transient Pedido pedido;
    private final boolean editavel;
    private final transient Map<String, JComponent> campos = new HashMap<>();
    private boolean confirmado;

    private final JComboBox<Representante> cmbRepresentante = new JComboBox<>();
    private final JLabel lblInfoSetor = new JLabel("-");
    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JDateChooser dtPedido = TemaVisual.criarSeletorData();
    private final JTextField txtObservacoes = TemaVisual.criarCampoTexto(
            32, "Ex.: entregar até sexta-feira");

    private final JComboBox<Fornecedor> cmbFiltroFornecedor = new JComboBox<>();
    private final JComboBox<Produto> cmbProduto = new JComboBox<>();
    private final JSpinner spnQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
    private final JTextField txtDesconto = TemaVisual.criarCampoMascarado(Mascara.DECIMAL, 6);

    private final ItemPedidoTableModel itemTableModel = new ItemPedidoTableModel();
    private final JTable tabelaItens = new JTable(itemTableModel);

    private final JLabel lblTotalBruto = new JLabel("R$ 0,00");
    private final JLabel lblTotalDescontos = new JLabel("R$ 0,00");
    private final JLabel lblTotalLiquido = new JLabel("R$ 0,00");
    private final JLabel lblComissao = new JLabel("R$ 0,00");
    private final JLabel lblFornecedores = new JLabel("Nenhum item incluído");

    public DialogPedido(Window pai, PedidoController controller, Pedido existente) {
        super(pai, definirTitulo(existente), ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.pedido = existente == null ? new Pedido() : copiarPedido(existente);
        this.editavel = this.pedido.isAlteravel();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        montarInterface();
        carregarDadosIniciais();
        atualizarResumoPedido();

        setSize(960, 680);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(pai);
    }

    private static String definirTitulo(Pedido p) {
        if (p == null || p.isNova()) {
            return "Novo Pedido de Venda";
        }
        return p.isAlteravel()
                ? "Editar Pedido nº " + p.getId()
                : "Visualizar Pedido nº " + p.getId() + " (" + p.getStatus().getDescricao() + ")";
    }

    private void montarInterface() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(TemaVisual.COR_FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // 1. Cabeçalho do pedido
        JPanel cardCabecalho = TemaVisual.criarPainelCard();
        cardCabecalho.setLayout(new GridBagLayout());

        cmbRepresentante.setFont(TemaVisual.FONTE_PADRAO);
        cmbCliente.setFont(TemaVisual.FONTE_PADRAO);
        lblInfoSetor.setFont(TemaVisual.FONTE_PADRAO);
        lblInfoSetor.setForeground(TemaVisual.COR_PRIMARIA);

        cmbRepresentante.addActionListener(e -> aoSelecionarRepresentante());

        cardCabecalho.add(TemaVisual.criarRotulo("Representante Comercial *:"), gbc(0, 0, 1, 0.38));
        cardCabecalho.add(TemaVisual.criarRotulo("Setor / Comissão:"), gbc(1, 0, 1, 0.32));
        cardCabecalho.add(TemaVisual.criarRotulo("Data de Emissão *:"), gbc(2, 0, 1, 0.30));

        cardCabecalho.add(cmbRepresentante, gbc(0, 1, 1, 0.38));
        cardCabecalho.add(lblInfoSetor, gbc(1, 1, 1, 0.32));
        cardCabecalho.add(dtPedido, gbc(2, 1, 1, 0.30));

        cardCabecalho.add(TemaVisual.criarRotulo("Cliente (mesmo setor do representante) *:"), gbc(0, 2, 2, 0.65));
        cardCabecalho.add(TemaVisual.criarRotulo("Observações:"), gbc(2, 2, 1, 0.35));

        cardCabecalho.add(cmbCliente, gbc(0, 3, 2, 0.65));
        cardCabecalho.add(txtObservacoes, gbc(2, 3, 1, 0.35));

        campos.put("representante", cmbRepresentante);
        campos.put("cliente", cmbCliente);
        campos.put("dataPedido", dtPedido);
        campos.put("observacoes", txtObservacoes);

        // 2. Painel de inclusão de itens + tabela
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);

        if (editavel) {
            centro.add(criarBarraInclusaoItem(), BorderLayout.NORTH);
        }

        TemaVisual.estilizarTabela(tabelaItens);
        tabelaItens.getColumnModel().getColumn(0).setMinWidth(80);
        tabelaItens.getColumnModel().getColumn(0).setMaxWidth(95);
        tabelaItens.getColumnModel().getColumn(0)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.CENTER, TemaVisual.COR_PRIMARIA));
        tabelaItens.getColumnModel().getColumn(1).setPreferredWidth(270);
        tabelaItens.getColumnModel().getColumn(2).setPreferredWidth(145);
        tabelaItens.getColumnModel().getColumn(3).setMinWidth(58);
        tabelaItens.getColumnModel().getColumn(3).setMaxWidth(70);
        tabelaItens.getColumnModel().getColumn(3)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.CENTER));
        tabelaItens.getColumnModel().getColumn(4).setPreferredWidth(105);
        tabelaItens.getColumnModel().getColumn(4)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.RIGHT));
        tabelaItens.getColumnModel().getColumn(5).setPreferredWidth(105);
        tabelaItens.getColumnModel().getColumn(5)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.RIGHT));
        tabelaItens.getColumnModel().getColumn(6).setPreferredWidth(85);
        tabelaItens.getColumnModel().getColumn(6)
                .setCellRenderer(TemaVisual.renderizadorAlinhado(SwingConstants.RIGHT));
        tabelaItens.getColumnModel().getColumn(7).setPreferredWidth(115);
        tabelaItens.getColumnModel().getColumn(7)
                .setCellRenderer(TemaVisual.renderizadorNegrito(SwingConstants.RIGHT, TemaVisual.COR_TEXTO));

        JScrollPane scrollItens = new JScrollPane(tabelaItens);
        scrollItens.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA));
        scrollItens.getViewport().setBackground(TemaVisual.COR_CARD);
        centro.add(scrollItens, BorderLayout.CENTER);

        // 3. Rodapé com resumo financeiro + botões
        JPanel sul = new JPanel(new BorderLayout(0, 10));
        sul.setOpaque(false);

        JPanel cardTotais = TemaVisual.criarPainelCard();
        cardTotais.setLayout(new BorderLayout(0, 8));

        JPanel gradeTotais = new JPanel(new GridLayout(1, 4, 14, 0));
        gradeTotais.setOpaque(false);
        gradeTotais.add(blocoTotal("Valor Bruto", lblTotalBruto, TemaVisual.COR_TEXTO));
        gradeTotais.add(blocoTotal("Total Descontos", lblTotalDescontos, TemaVisual.COR_PERIGO));
        gradeTotais.add(blocoTotal("Total Líquido do Pedido", lblTotalLiquido, TemaVisual.COR_SUCESSO));
        gradeTotais.add(blocoTotal("Comissão Estimada", lblComissao, TemaVisual.COR_PRIMARIA));

        lblFornecedores.setFont(TemaVisual.FONTE_SUBTITULO);
        lblFornecedores.setForeground(TemaVisual.COR_TEXTO_SUAVE);

        cardTotais.add(gradeTotais, BorderLayout.CENTER);
        cardTotais.add(lblFornecedores, BorderLayout.SOUTH);
        sul.add(cardTotais, BorderLayout.NORTH);

        JPanel botoesRodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoesRodape.setOpaque(false);
        JButton btnFechar = TemaVisual.criarBotaoSecundario(editavel ? "Cancelar (Esc)" : "Fechar (Esc)");
        btnFechar.addActionListener(e -> dispose());
        botoesRodape.add(btnFechar);

        if (editavel) {
            JButton btnSalvar = TemaVisual.criarBotaoPrimario("Salvar Pedido");
            btnSalvar.addActionListener(e -> acaoSalvarPedido());
            botoesRodape.add(btnSalvar);
        }
        sul.add(botoesRodape, BorderLayout.SOUTH);

        cmbRepresentante.setEnabled(editavel);
        cmbCliente.setEnabled(editavel);
        dtPedido.setEnabled(editavel);
        txtObservacoes.setEditable(editavel);

        raiz.add(cardCabecalho, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(sul, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel criarBarraInclusaoItem() {
        JPanel barra = TemaVisual.criarPainelCard();
        barra.setLayout(new GridBagLayout());

        cmbFiltroFornecedor.setFont(TemaVisual.FONTE_PADRAO);
        cmbFiltroFornecedor.setRenderer(new RenderizadorOpcaoNula<>("Todos os fornecedores"));
        cmbFiltroFornecedor.addActionListener(e -> carregarProdutosCombo());

        cmbProduto.setFont(TemaVisual.FONTE_PADRAO);
        cmbProduto.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Produto p) {
                    setText(p.getCodigo() + " - " + p.getDescricao()
                            + " (" + FormatadorNumero.formatarMoeda(p.getPrecoUnitario()) + ")");
                }
                return this;
            }
        });

        spnQuantidade.setFont(TemaVisual.FONTE_PADRAO);
        spnQuantidade.setPreferredSize(new Dimension(80, 30));
        txtDesconto.setText("0,00");

        JButton btnAdicionar = TemaVisual.criarBotaoSucesso("+ Adicionar Item");
        btnAdicionar.addActionListener(e -> acaoAdicionarItem());

        JButton btnRemover = TemaVisual.criarBotaoPerigo("Remover Selecionado");
        btnRemover.addActionListener(e -> acaoRemoverItem());

        barra.add(TemaVisual.criarRotulo("Fornecedor:"), gbc(0, 0, 1, 0.22));
        barra.add(TemaVisual.criarRotulo("Produto *:"), gbc(1, 0, 1, 0.43));
        barra.add(TemaVisual.criarRotulo("Qtd. *:"), gbc(2, 0, 1, 0.10));
        barra.add(TemaVisual.criarRotulo("Desc. (%):"), gbc(3, 0, 1, 0.10));
        barra.add(new JLabel(""), gbc(4, 0, 2, 0.15));

        barra.add(cmbFiltroFornecedor, gbc(0, 1, 1, 0.22));
        barra.add(cmbProduto, gbc(1, 1, 1, 0.43));
        barra.add(spnQuantidade, gbc(2, 1, 1, 0.10));
        barra.add(txtDesconto, gbc(3, 1, 1, 0.10));
        barra.add(btnAdicionar, gbc(4, 1, 1, 0.08));
        barra.add(btnRemover, gbc(5, 1, 1, 0.07));

        campos.put("produto", cmbProduto);
        campos.put("quantidade", spnQuantidade);
        campos.put("desconto", txtDesconto);

        return barra;
    }

    private JPanel blocoTotal(String titulo, JLabel lblValor, java.awt.Color corValor) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel rot = new JLabel(titulo);
        rot.setFont(TemaVisual.FONTE_SUBTITULO);
        rot.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        lblValor.setFont(TemaVisual.FONTE_SECAO);
        lblValor.setForeground(corValor);
        p.add(rot, BorderLayout.NORTH);
        p.add(lblValor, BorderLayout.SOUTH);
        return p;
    }

    private void carregarDadosIniciais() {
        try {
            DefaultComboBoxModel<Representante> repModel = new DefaultComboBoxModel<>();
            for (Representante r : controller.listarRepresentantesAtivos()) {
                repModel.addElement(r);
            }
            if (pedido.getRepresentante() != null && repModel.getIndexOf(pedido.getRepresentante()) < 0) {
                repModel.addElement(pedido.getRepresentante());
            }
            cmbRepresentante.setModel(repModel);

            if (pedido.getRepresentante() != null) {
                cmbRepresentante.setSelectedItem(pedido.getRepresentante());
            }
            aoSelecionarRepresentante();

            if (pedido.getCliente() != null) {
                DefaultComboBoxModel<Cliente> cliModel = (DefaultComboBoxModel<Cliente>) cmbCliente.getModel();
                if (cliModel.getIndexOf(pedido.getCliente()) < 0) {
                    cliModel.addElement(pedido.getCliente());
                }
                cmbCliente.setSelectedItem(pedido.getCliente());
            }

            dtPedido.setDate(ConversorData.paraDate(pedido.getDataPedido()));
            txtObservacoes.setText(pedido.getObservacoes() == null ? "" : pedido.getObservacoes());

            if (editavel) {
                DefaultComboBoxModel<Fornecedor> fornModel = new DefaultComboBoxModel<>();
                fornModel.addElement(null);
                for (Fornecedor f : controller.listarFornecedoresAtivos()) {
                    fornModel.addElement(f);
                }
                cmbFiltroFornecedor.setModel(fornModel);
                carregarProdutosCombo();
            }

            itemTableModel.setDados(pedido.getItens());
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
    }

    private void aoSelecionarRepresentante() {
        Representante rep = (Representante) cmbRepresentante.getSelectedItem();
        DefaultComboBoxModel<Cliente> cliModel = new DefaultComboBoxModel<>();
        if (rep != null && rep.getSetor() != null) {
            lblInfoSetor.setText(rep.getSetor().getNome() + "  •  Comissão: "
                    + FormatadorNumero.formatarPercentual(rep.getPercentualComissao()));
            try {
                for (Cliente c : controller.listarClientesAtivosPorSetor(rep.getSetor().getId())) {
                    cliModel.addElement(c);
                }
            } catch (Exception ex) {
                MensagensUI.tratarErro(this, ex);
            }
        } else {
            lblInfoSetor.setText("-");
        }
        cmbCliente.setModel(cliModel);
        pedido.setRepresentante(rep);
        atualizarResumoPedido();
    }

    private void carregarProdutosCombo() {
        DefaultComboBoxModel<Produto> prodModel = new DefaultComboBoxModel<>();
        try {
            Fornecedor forn = (Fornecedor) cmbFiltroFornecedor.getSelectedItem();
            List<Produto> produtos = forn == null
                    ? controller.listarProdutosAtivos()
                    : controller.listarProdutosAtivosPorFornecedor(forn.getId());
            for (Produto p : produtos) {
                prodModel.addElement(p);
            }
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
        cmbProduto.setModel(prodModel);
    }

    private void acaoAdicionarItem() {
        try {
            Produto produto = (Produto) cmbProduto.getSelectedItem();
            int quantidade = (Integer) spnQuantidade.getValue();
            BigDecimal desconto = FormatadorNumero.converter(txtDesconto.getText(), "desconto", false);
            pedido.adicionarItem(produto, quantidade, desconto);

            itemTableModel.setDados(pedido.getItens());
            spnQuantidade.setValue(1);
            txtDesconto.setText("0,00");
            atualizarResumoPedido();
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex, campos);
        }
    }

    private void acaoRemoverItem() {
        int linhaVisivel = tabelaItens.getSelectedRow();
        if (linhaVisivel < 0) {
            MensagensUI.aviso(this, "Selecione um item da tabela para remover.");
            return;
        }
        try {
            ItemPedido item = itemTableModel.getItemEm(tabelaItens.convertRowIndexToModel(linhaVisivel));
            pedido.removerItem(item);
            itemTableModel.setDados(pedido.getItens());
            atualizarResumoPedido();
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
    }

    private void atualizarResumoPedido() {
        lblTotalBruto.setText(FormatadorNumero.formatarMoeda(pedido.calcularTotalBruto()));
        lblTotalDescontos.setText(FormatadorNumero.formatarMoeda(pedido.calcularTotalDescontos()));
        lblTotalLiquido.setText(FormatadorNumero.formatarMoeda(pedido.calcularTotal()));
        lblComissao.setText(FormatadorNumero.formatarMoeda(pedido.calcularComissao()));

        if (pedido.getItens().isEmpty()) {
            lblFornecedores.setText("Nenhum item incluído no pedido.");
        } else {
            String nomes = pedido.getFornecedores().stream()
                    .map(Fornecedor::getNomeFantasia)
                    .collect(Collectors.joining(", "));
            lblFornecedores.setText("Fornecedores representados neste pedido: " + nomes);
        }
    }

    private void acaoSalvarPedido() {
        try {
            pedido.setRepresentante((Representante) cmbRepresentante.getSelectedItem());
            pedido.setCliente((Cliente) cmbCliente.getSelectedItem());
            pedido.setDataPedido(ConversorData.paraLocalDate(dtPedido.getDate()));
            pedido.setObservacoes(txtObservacoes.getText());

            controller.salvar(pedido);  // Roteiro Breno: breakpoint DialogPedido:438 — controller.salvar(pedido).
            confirmado = true;
            dispose();
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex, campos);
        }
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    private static Pedido copiarPedido(Pedido o) {
        List<ItemPedido> copiaItens = new ArrayList<>();
        for (ItemPedido it : o.getItens()) {
            copiaItens.add(new ItemPedido(
                    it.getId(), it.getProduto(), it.getQuantidade(),
                    it.getPrecoUnitario(), it.getPercentualDesconto()
            ));
        }
        return new Pedido(
                o.getId(), o.getCliente(), o.getRepresentante(),
                o.getDataPedido(), o.getDataFaturamento(),
                o.getStatus(), o.getObservacoes(), o.getPercentualComissao(), copiaItens
        );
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

    static final class RenderizadorOpcaoNula<E> extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;
        private final String rotuloNulo;

        RenderizadorOpcaoNula(String rotuloNulo) {
            this.rotuloNulo = rotuloNulo;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value == null ? rotuloNulo : value,
                    index, isSelected, cellHasFocus);
            return this;
        }
    }
}
