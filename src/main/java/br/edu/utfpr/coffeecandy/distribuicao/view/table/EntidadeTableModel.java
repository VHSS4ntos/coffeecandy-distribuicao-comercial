package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo abstrato genérico de tabela Swing ({@code JTable}) baseado em uma lista de objetos.
 *
 * @param <T> tipo do elemento representado em cada linha
 * @author Equipe CoffeeCandy
 */
public abstract class EntidadeTableModel<T> extends AbstractTableModel {  // Roteiro Breno: TableModel genérico reutilizado pelos cadastros.

    private static final long serialVersionUID = 1L;

    private final String[] colunas;
    private final transient List<T> dados = new ArrayList<>();

    protected EntidadeTableModel(String... colunas) {
        this.colunas = colunas;
    }

    public void setDados(List<T> novosDados) {
        dados.clear();
        if (novosDados != null) {
            dados.addAll(novosDados);
        }
        fireTableDataChanged();
    }

    public List<T> getDados() {
        return List.copyOf(dados);
    }

    public T getItemEm(int linhaModelo) {
        if (linhaModelo < 0 || linhaModelo >= dados.size()) {
            return null;
        }
        return dados.get(linhaModelo);
    }

    @Override
    public int getRowCount() {
        return dados.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int column) {
        return colunas[column];
    }

    protected void alterarNomeColuna(int indice, String novoNome) {
        if (indice >= 0 && indice < colunas.length) {
            colunas[indice] = novoNome;
            fireTableStructureChanged();
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return obterValorColuna(dados.get(rowIndex), columnIndex);
    }

    protected abstract Object obterValorColuna(T item, int coluna);
}
