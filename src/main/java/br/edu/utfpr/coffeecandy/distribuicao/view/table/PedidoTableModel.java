package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.Pedido;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;

/**
 * Modelo de tabela para exibição da listagem de {@link Pedido}.
 *
 * @author Equipe CoffeeCandy
 */
public class PedidoTableModel extends EntidadeTableModel<Pedido> {

    private static final long serialVersionUID = 1L;

    public PedidoTableModel() {
        super("Nº", "Emissão", "Faturamento", "Cliente", "Setor", "Representante",
                "Itens", "Valor Total", "Comissão", "Status");
    }

    @Override
    protected Object obterValorColuna(Pedido p, int coluna) {
        return switch (coluna) {
            case 0 -> p.getId();
            case 1 -> ConversorData.formatar(p.getDataPedido());
            case 2 -> p.getDataFaturamento() == null ? "-" : ConversorData.formatar(p.getDataFaturamento());
            case 3 -> p.getCliente() != null ? p.getCliente().getNome() : "";
            case 4 -> p.getCliente() != null && p.getCliente().getSetor() != null
                    ? p.getCliente().getSetor().getNome() : "";
            case 5 -> p.getRepresentante() != null ? p.getRepresentante().getNome() : "";
            case 6 -> p.getItens().size();
            case 7 -> FormatadorNumero.formatarMoeda(p.calcularTotal());
            case 8 -> FormatadorNumero.formatarMoeda(p.calcularComissao());
            case 9 -> p.getStatus();
            default -> "";
        };
    }
}
