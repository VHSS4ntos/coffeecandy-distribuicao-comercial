package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.dto.LinhaFaturamento;
import br.edu.utfpr.coffeecandy.distribuicao.model.dto.TipoAgrupamento;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de tabela do relatório de faturamento, adaptando colunas ao
 * {@link TipoAgrupamento} selecionado.
 *
 * @author Equipe CoffeeCandy
 */
public class FaturamentoTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final transient List<LinhaFaturamento> linhas = new ArrayList<>();
    private TipoAgrupamento agrupamento = TipoAgrupamento.FORNECEDOR;
    private BigDecimal totalGeral = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    public void atualizarDados(List<LinhaFaturamento> novasLinhas, TipoAgrupamento novoAgrupamento,
                               BigDecimal novoTotalGeral) {
        boolean mudouEstrutura = this.agrupamento != novoAgrupamento;
        this.agrupamento = novoAgrupamento == null ? TipoAgrupamento.FORNECEDOR : novoAgrupamento;
        this.totalGeral = novoTotalGeral == null
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : novoTotalGeral;
        this.linhas.clear();
        if (novasLinhas != null) {
            this.linhas.addAll(novasLinhas);
        }
        if (mudouEstrutura) {
            fireTableStructureChanged();
        } else {
            fireTableDataChanged();
        }
    }

    public TipoAgrupamento getAgrupamento() {
        return agrupamento;
    }

    @Override
    public int getRowCount() {
        return linhas.size();
    }

    @Override
    public int getColumnCount() {
        return agrupamento == TipoAgrupamento.REPRESENTANTE ? 5 : 4;
    }

    @Override
    public String getColumnName(int column) {
        String tituloPrimeiraColuna = switch (agrupamento) {
            case FORNECEDOR -> "Fornecedor";
            case REPRESENTANTE -> "Representante";
            case SETOR -> "Setor";
        };
        return switch (column) {
            case 0 -> tituloPrimeiraColuna;
            case 1 -> "Pedidos Faturados";
            case 2 -> "Valor Faturado";
            case 3 -> "Participação (%)";
            case 4 -> "Comissão Devida";
            default -> "";
        };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        LinhaFaturamento linha = linhas.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> linha.getDescricao();
            case 1 -> linha.getQuantidadePedidos();
            case 2 -> FormatadorNumero.formatarMoeda(linha.getValorFaturado());
            case 3 -> linha.calcularParticipacao(totalGeral);
            case 4 -> FormatadorNumero.formatarMoeda(linha.getComissao());
            default -> "";
        };
    }
}
