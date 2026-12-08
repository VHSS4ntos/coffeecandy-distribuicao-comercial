package br.edu.utfpr.coffeecandy.distribuicao.view;

import br.edu.utfpr.coffeecandy.distribuicao.controller.ClienteController;
import br.edu.utfpr.coffeecandy.distribuicao.controller.FornecedorController;
import br.edu.utfpr.coffeecandy.distribuicao.controller.PedidoController;
import br.edu.utfpr.coffeecandy.distribuicao.controller.ProdutoController;
import br.edu.utfpr.coffeecandy.distribuicao.controller.RelatorioController;
import br.edu.utfpr.coffeecandy.distribuicao.controller.RepresentanteController;
import br.edu.utfpr.coffeecandy.distribuicao.controller.SetorController;
import br.edu.utfpr.coffeecandy.distribuicao.view.cadastro.PainelClientes;
import br.edu.utfpr.coffeecandy.distribuicao.view.cadastro.PainelFornecedores;
import br.edu.utfpr.coffeecandy.distribuicao.view.cadastro.PainelProdutos;
import br.edu.utfpr.coffeecandy.distribuicao.view.cadastro.PainelRepresentantes;
import br.edu.utfpr.coffeecandy.distribuicao.view.cadastro.PainelSetores;
import br.edu.utfpr.coffeecandy.distribuicao.view.pedido.PainelPedidos;
import br.edu.utfpr.coffeecandy.distribuicao.view.relatorio.PainelRelatorioFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Janela principal do Sistema de Distribuição e Representação Comercial.
 *
 * <p>Organiza a navegação por barra lateral moderna customizada em Java2D e barra
 * de menus superior, alternando os módulos em um {@link CardLayout}.</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class TelaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String ABA_INICIO = "INICIO";
    private static final String ABA_PEDIDOS = "PEDIDOS";
    private static final String ABA_FATURAMENTO = "FATURAMENTO";
    private static final String ABA_CLIENTES = "CLIENTES";
    private static final String ABA_REPRESENTANTES = "REPRESENTANTES";
    private static final String ABA_PRODUTOS = "PRODUTOS";
    private static final String ABA_FORNECEDORES = "FORNECEDORES";
    private static final String ABA_SETORES = "SETORES";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel painelConteudo = new JPanel(cardLayout);
    private final transient Map<String, BotaoMenuLateral> botoesNavegacao = new LinkedHashMap<>();
    private final transient Map<String, Runnable> acoesAtualizacao = new LinkedHashMap<>();
    private String abaAtual = ABA_INICIO;

    private final PainelInicio painelInicio;
    private final PainelPedidos painelPedidos;
    private final PainelRelatorioFaturamento painelRelatorio;
    private final PainelClientes painelClientes;
    private final PainelRepresentantes painelRepresentantes;
    private final PainelProdutos painelProdutos;
    private final PainelFornecedores painelFornecedores;
    private final PainelSetores painelSetores;

    public TelaPrincipal() {
        super("CoffeeCandy — Sistema de Distribuição e Representação Comercial");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setSize(1360, 820);
        setLocationRelativeTo(null);

        SetorController setorController = new SetorController();
        RepresentanteController representanteController = new RepresentanteController();
        ClienteController clienteController = new ClienteController();
        FornecedorController fornecedorController = new FornecedorController();
        ProdutoController produtoController = new ProdutoController();
        PedidoController pedidoController = new PedidoController();
        RelatorioController relatorioController = new RelatorioController();

        painelSetores = new PainelSetores(setorController);
        painelRepresentantes = new PainelRepresentantes(representanteController);
        painelClientes = new PainelClientes(clienteController);
        painelFornecedores = new PainelFornecedores(fornecedorController);
        painelProdutos = new PainelProdutos(produtoController);
        painelPedidos = new PainelPedidos(pedidoController);
        painelRelatorio = new PainelRelatorioFaturamento(relatorioController);
        painelInicio = new PainelInicio(
                relatorioController,
                () -> {
                    navegarPara(ABA_PEDIDOS);
                    painelPedidos.abrirNovoPedido();
                },
                () -> navegarPara(ABA_PEDIDOS),
                () -> navegarPara(ABA_FATURAMENTO)
        );

        registrarModulo(ABA_INICIO, painelInicio, painelInicio::atualizarIndicadores);
        registrarModulo(ABA_PEDIDOS, painelPedidos, painelPedidos::atualizarTela);
        registrarModulo(ABA_FATURAMENTO, painelRelatorio, painelRelatorio::gerarRelatorio);
        registrarModulo(ABA_CLIENTES, painelClientes, painelClientes::recarregarTabela);
        registrarModulo(ABA_REPRESENTANTES, painelRepresentantes, painelRepresentantes::recarregarTabela);
        registrarModulo(ABA_PRODUTOS, painelProdutos, painelProdutos::recarregarTabela);
        registrarModulo(ABA_FORNECEDORES, painelFornecedores, painelFornecedores::recarregarTabela);
        registrarModulo(ABA_SETORES, painelSetores, painelSetores::recarregarTabela);

        setJMenuBar(criarBarraMenus());

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(criarBarraLateral(), BorderLayout.WEST);
        raiz.add(painelConteudo, BorderLayout.CENTER);
        setContentPane(raiz);

        navegarPara(ABA_INICIO);
    }

    private void registrarModulo(String chave, JPanel painel, Runnable aoEntrar) {
        painelConteudo.add(painel, chave);
        acoesAtualizacao.put(chave, aoEntrar);
    }

    private JPanel criarBarraLateral() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(TemaVisual.COR_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

        // Cabeçalho com monograma CC + Marca
        JPanel blocoMarca = new JPanel(new BorderLayout(12, 0));
        blocoMarca.setOpaque(false);
        blocoMarca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        blocoMarca.setAlignmentX(LEFT_ALIGNMENT);

        JPanel iconeMarca = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(TemaVisual.COR_SIDEBAR_SELECIONADO);
                g2.fillRoundRect(0, 2, 40, 40, 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String sigla = "CC";
                g2.drawString(sigla, (40 - fm.stringWidth(sigla)) / 2,
                        2 + (40 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        iconeMarca.setOpaque(false);
        iconeMarca.setPreferredSize(new Dimension(40, 44));

        JPanel textosMarca = new JPanel(new BorderLayout(0, 1));
        textosMarca.setOpaque(false);
        JLabel lblMarca = new JLabel("CoffeeCandy");
        lblMarca.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblMarca.setForeground(Color.WHITE);
        JLabel lblSubMarca = new JLabel("Gestão Comercial");
        lblSubMarca.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubMarca.setForeground(new Color(196, 181, 173));
        textosMarca.add(lblMarca, BorderLayout.NORTH);
        textosMarca.add(lblSubMarca, BorderLayout.SOUTH);

        blocoMarca.add(iconeMarca, BorderLayout.WEST);
        blocoMarca.add(textosMarca, BorderLayout.CENTER);
        sidebar.add(blocoMarca);
        sidebar.add(Box.createVerticalStrut(22));

        sidebar.add(criarRotuloSecaoMenu("PAINEL"));
        sidebar.add(criarBotaoMenu(ABA_INICIO, "Visão Geral"));
        sidebar.add(Box.createVerticalStrut(14));

        sidebar.add(criarRotuloSecaoMenu("OPERAÇÕES COMERCIAIS"));
        sidebar.add(criarBotaoMenu(ABA_PEDIDOS, "Pedidos de Venda"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(criarBotaoMenu(ABA_FATURAMENTO, "Relatório de Faturamento"));
        sidebar.add(Box.createVerticalStrut(14));

        sidebar.add(criarRotuloSecaoMenu("CADASTROS BASE"));
        sidebar.add(criarBotaoMenu(ABA_CLIENTES, "Clientes"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(criarBotaoMenu(ABA_REPRESENTANTES, "Representantes"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(criarBotaoMenu(ABA_PRODUTOS, "Catálogo de Produtos"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(criarBotaoMenu(ABA_FORNECEDORES, "Fornecedores"));
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(criarBotaoMenu(ABA_SETORES, "Setores Comerciais"));

        sidebar.add(Box.createVerticalGlue());

        JLabel lblRodape = new JLabel("UTFPR Santa Helena • POO");
        lblRodape.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRodape.setForeground(new Color(148, 133, 126));
        lblRodape.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        lblRodape.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblRodape);

        return sidebar;
    }

    private JLabel criarRotuloSecaoMenu(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(156, 138, 128));
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private BotaoMenuLateral criarBotaoMenu(String chave, String texto) {
        BotaoMenuLateral btn = new BotaoMenuLateral(texto);
        btn.addActionListener(e -> navegarPara(chave));
        botoesNavegacao.put(chave, btn);
        return btn;
    }

    private JMenuBar criarBarraMenus() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuCadastros = new JMenu("Cadastros");
        menuCadastros.add(criarItemMenu("Clientes", ABA_CLIENTES));
        menuCadastros.add(criarItemMenu("Representantes", ABA_REPRESENTANTES));
        menuCadastros.add(criarItemMenu("Produtos", ABA_PRODUTOS));
        menuCadastros.add(criarItemMenu("Fornecedores", ABA_FORNECEDORES));
        menuCadastros.add(criarItemMenu("Setores Comerciais", ABA_SETORES));

        JMenu menuComercial = new JMenu("Comercial");
        JMenuItem itemNovoPedido = new JMenuItem("Novo Pedido de Venda...");
        itemNovoPedido.addActionListener(e -> {
            navegarPara(ABA_PEDIDOS);
            painelPedidos.abrirNovoPedido();
        });
        menuComercial.add(itemNovoPedido);
        menuComercial.add(criarItemMenu("Consulta e Gestão de Pedidos", ABA_PEDIDOS));
        menuComercial.addSeparator();
        menuComercial.add(criarItemMenu("Relatório de Faturamento", ABA_FATURAMENTO));

        JMenu menuAjuda = new JMenu("Sistema");
        menuAjuda.add(criarItemMenu("Visão Geral", ABA_INICIO));
        JMenuItem itemSobre = new JMenuItem("Sobre o Sistema");
        itemSobre.addActionListener(e -> MensagensUI.informacao(this,
                "Sistema de Distribuição e Representação Comercial — v1.0.0\n\n"
                        + "Disciplina: Programação Orientada a Objetos\n"
                        + "Instituição: UTFPR — Campus Santa Helena\n"
                        + "Equipe: CoffeeCandy\n"
                        + "Tecnologias: Java 17, Swing + Java2D + JCalendar, JDBC + H2 Database"));
        menuAjuda.add(itemSobre);
        menuAjuda.addSeparator();
        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.addActionListener(e -> dispose());
        menuAjuda.add(itemSair);

        menuBar.add(menuCadastros);
        menuBar.add(menuComercial);
        menuBar.add(menuAjuda);
        return menuBar;
    }

    private JMenuItem criarItemMenu(String rotulo, String chaveDestino) {
        JMenuItem item = new JMenuItem(rotulo);
        item.addActionListener(e -> navegarPara(chaveDestino));
        return item;
    }

    public void navegarPara(String chave) {
        this.abaAtual = chave;
        for (Map.Entry<String, BotaoMenuLateral> entry : botoesNavegacao.entrySet()) {
            entry.getValue().setAtivo(entry.getKey().equals(abaAtual));
        }
        cardLayout.show(painelConteudo, chave);
        Runnable acao = acoesAtualizacao.get(chave);
        if (acao != null) {
            acao.run();
        }
    }

    /**
     * Botão plano customizado para itens da barra lateral escura, sem gradientes 3D.
     */
    private static final class BotaoMenuLateral extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean ativo;
        private boolean hover;

        BotaoMenuLateral(String texto) {
            super(texto);
            setUI(new BasicButtonUI());
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setPreferredSize(new Dimension(215, 38));
            setAlignmentX(LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setAtivo(boolean ativo) {
            this.ativo = ativo;
            setFont(new Font("Segoe UI", ativo ? Font.BOLD : Font.PLAIN, 13));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (ativo) {
                g2.setColor(TemaVisual.COR_SIDEBAR_SELECIONADO);
                g2.fillRoundRect(0, 1, w, h - 2, 9, 9);
            } else if (hover) {
                g2.setColor(TemaVisual.COR_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 1, w, h - 2, 9, 9);
            }

            g2.setFont(getFont());
            g2.setColor(ativo ? Color.WHITE : new Color(226, 216, 210));
            FontMetrics fm = g2.getFontMetrics();
            int yTexto = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), 14, yTexto);
            g2.dispose();
        }
    }
}
