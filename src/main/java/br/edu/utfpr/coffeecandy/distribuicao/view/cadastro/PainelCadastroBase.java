package br.edu.utfpr.coffeecandy.distribuicao.view.cadastro;

import br.edu.utfpr.coffeecandy.distribuicao.controller.CadastroController;
import br.edu.utfpr.coffeecandy.distribuicao.model.EntidadeCadastral;
import br.edu.utfpr.coffeecandy.distribuicao.view.table.EntidadeTableModel;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.MensagensUI;
import br.edu.utfpr.coffeecandy.distribuicao.view.util.TemaVisual;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Painel genérico reutilizável para listagem, pesquisa, ativação/inativação e
 * manutenção de todas as entidades cadastrais.
 *
 * @param <T> tipo do cadastro
 * @author Equipe CoffeeCandy
 */
@SuppressWarnings("this-escape")
public abstract class PainelCadastroBase<T extends EntidadeCadastral> extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient CadastroController<T> controller;
    private final EntidadeTableModel<T> tableModel;
    private final JTable tabela;
    private final JTextField txtPesquisa;
    private final JCheckBox chkApenasAtivos;
    private final JLabel lblContador;

    protected PainelCadastroBase(String titulo, String subtitulo,
                                 CadastroController<T> controller,
                                 EntidadeTableModel<T> tableModel) {
        super(new BorderLayout(0, 14));
        this.controller = controller;
        this.tableModel = tableModel;

        setBackground(TemaVisual.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Barra de ações principais
        JPanel barraBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barraBotoes.setOpaque(false);

        JButton btnNovo = TemaVisual.criarBotaoPrimario("+ Novo Cadastro");
        btnNovo.addActionListener(e -> acaoNovo());

        JButton btnEditar = TemaVisual.criarBotaoSecundario("Editar");
        btnEditar.addActionListener(e -> acaoEditar());

        JButton btnAlternarAtivo = TemaVisual.criarBotaoAviso("Ativar / Inativar");
        btnAlternarAtivo.addActionListener(e -> acaoAlternarAtivo());

        JButton btnExcluir = TemaVisual.criarBotaoPerigo("Excluir");
        btnExcluir.addActionListener(e -> acaoExcluir());

        barraBotoes.add(btnNovo);
        barraBotoes.add(btnEditar);
        barraBotoes.add(btnAlternarAtivo);
        barraBotoes.add(btnExcluir);

        JPanel topo = TemaVisual.criarCabecalhoTela(titulo, subtitulo, barraBotoes);

        // Barra de pesquisa expansível em GridBagLayout
        JPanel barraPesquisa = TemaVisual.criarPainelCard();
        barraPesquisa.setLayout(new GridBagLayout());

        txtPesquisa = TemaVisual.criarCampoTexto(26, "Nome, código, CPF/CNPJ ou cidade");
        txtPesquisa.setToolTipText("Digite nome, código, CPF/CNPJ ou cidade e pressione Enter");
        txtPesquisa.addActionListener(e -> recarregarTabela());

        chkApenasAtivos = new JCheckBox("Mostrar apenas ativos");  // Roteiro Victor: "Mostrar apenas ativos" remove inativados da lista.
        chkApenasAtivos.setOpaque(false);
        chkApenasAtivos.setFont(TemaVisual.FONTE_PADRAO);
        chkApenasAtivos.setForeground(TemaVisual.COR_TEXTO);
        chkApenasAtivos.addActionListener(e -> recarregarTabela());

        JButton btnBuscar = TemaVisual.criarBotaoSecundario("Filtrar");
        btnBuscar.addActionListener(e -> recarregarTabela());

        JButton btnLimpar = TemaVisual.criarBotaoSecundario("Limpar");  // Roteiro Victor: Limpar zera a pesquisa e volta a listar todos.
        btnLimpar.addActionListener(e -> {
            txtPesquisa.setText("");
            chkApenasAtivos.setSelected(false);
            recarregarTabela();
        });

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(0, 4, 0, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        barraPesquisa.add(TemaVisual.criarRotulo("Pesquisar:"), c);

        c.gridx = 1;
        c.weightx = 1.0;
        c.fill = GridBagConstraints.HORIZONTAL;
        barraPesquisa.add(txtPesquisa, c);

        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        barraPesquisa.add(btnBuscar, c);

        c.gridx = 3;
        barraPesquisa.add(btnLimpar, c);

        c.gridx = 4;
        c.insets = new Insets(0, 12, 0, 4);
        barraPesquisa.add(chkApenasAtivos, c);

        JPanel painelNorte = new JPanel(new BorderLayout(0, 14));
        painelNorte.setOpaque(false);
        painelNorte.add(topo, BorderLayout.NORTH);
        painelNorte.add(barraPesquisa, BorderLayout.SOUTH);
        add(painelNorte, BorderLayout.NORTH);

        // Tabela central
        tabela = new JTable(tableModel);
        TemaVisual.estilizarTabela(tabela);
        tabela.addMouseListener(new MouseAdapter() {  // Roteiro Victor: duplo clique reaproveita o formulário no modo atualizar.
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    acaoEditar();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA));
        scroll.getViewport().setBackground(TemaVisual.COR_CARD);
        add(scroll, BorderLayout.CENTER);

        // Rodapé informativo
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        lblContador = new JLabel("0 registros");
        lblContador.setFont(TemaVisual.FONTE_SUBTITULO);
        lblContador.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        JLabel lblDica = new JLabel("Duplo clique em uma linha para editar os dados cadastrais.");
        lblDica.setFont(TemaVisual.FONTE_SUBTITULO);
        lblDica.setForeground(TemaVisual.COR_TEXTO_SUAVE);
        rodape.add(lblContador, BorderLayout.WEST);
        rodape.add(lblDica, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);
    }

    protected JTable getTabela() {
        return tabela;
    }

    protected Window obterJanelaPai() {
        return SwingUtilities.getWindowAncestor(this);
    }

    public void recarregarTabela() {
        try {
            String termo = txtPesquisa.getText();
            List<T> registros = (termo == null || termo.isBlank())
                    ? controller.listarTodos()
                    : controller.pesquisar(termo);  // Roteiro Victor: termo de pesquisa chega ao DAO e vira LIKE parametrizado.
            if (chkApenasAtivos.isSelected()) {
                registros = registros.stream()
                        .filter(EntidadeCadastral::isAtivo)
                        .collect(Collectors.toList());
            }
            tableModel.setDados(registros);
            lblContador.setText(registros.size() + (registros.size() == 1
                    ? " registro exibido" : " registros exibidos"));
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
    }

    protected T obterSelecionado() {
        int linhaVisivel = tabela.getSelectedRow();
        if (linhaVisivel < 0) {
            MensagensUI.aviso(this, "Selecione um registro na tabela.");
            return null;
        }
        int linhaModelo = tabela.convertRowIndexToModel(linhaVisivel);
        return tableModel.getItemEm(linhaModelo);
    }

    private void acaoNovo() {
        if (abrirDialogoCadastro(null)) {
            recarregarTabela();
        }
    }

    private void acaoEditar() {
        T selecionado = obterSelecionado();
        if (selecionado != null && abrirDialogoCadastro(selecionado)) {
            recarregarTabela();
        }
    }

    private void acaoAlternarAtivo() {
        T selecionado = obterSelecionado();
        if (selecionado == null) {
            return;
        }
        boolean novoEstado = !selecionado.isAtivo();
        String verbo = novoEstado ? "reativar" : "inativar";
        if (MensagensUI.confirmar(this,
                "Deseja realmente " + verbo + " \"" + selecionado.getDescricaoResumida() + "\"?",
                "Confirmar alteração de situação")) {
            try {
                controller.alterarAtivo(selecionado.getId(), novoEstado);
                recarregarTabela();
            } catch (Exception ex) {
                MensagensUI.tratarErro(this, ex);
            }
        }
    }

    private void acaoExcluir() {
        T selecionado = obterSelecionado();
        if (selecionado == null) {
            return;
        }
        try {
            if (controller.possuiVinculos(selecionado.getId())) {  // Roteiro Victor: com vínculos, oferece inativação em vez de exclusão física.
                if (selecionado.isAtivo()) {
                    boolean inativar = MensagensUI.confirmar(this,
                            "\"" + selecionado.getDescricaoResumida() + "\" já possui vínculos no histórico "
                                    + "e não pode ser excluído fisicamente.\nDeseja inativá-lo em vez disso?",
                            "Registro com vínculos");
                    if (inativar) {
                        controller.alterarAtivo(selecionado.getId(), false);
                        recarregarTabela();
                    }
                } else {
                    MensagensUI.aviso(this,
                            "\"" + selecionado.getDescricaoResumida() + "\" possui vínculos no histórico "
                                    + "e já se encontra inativo.");
                }
                return;
            }
            if (MensagensUI.confirmar(this,
                    "Confirma a exclusão definitiva de \"" + selecionado.getDescricaoResumida() + "\"?",
                    "Confirmar exclusão")) {
                controller.excluir(selecionado.getId());
                recarregarTabela();
            }
        } catch (Exception ex) {
            MensagensUI.tratarErro(this, ex);
        }
    }

    protected abstract boolean abrirDialogoCadastro(T entidade);
}
