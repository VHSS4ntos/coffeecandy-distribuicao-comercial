package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.FormatadorNumero;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

/**
 * Modelo de tabela para exibição de {@link Representante}.
 *
 * @author Equipe CoffeeCandy
 */
public class RepresentanteTableModel extends EntidadeTableModel<Representante> {

    private static final long serialVersionUID = 1L;

    public RepresentanteTableModel() {
        super("ID", "Nome", "CPF", "Setor", "Comissão", "Telefone", "Admissão", "Situação");
    }

    @Override
    protected Object obterValorColuna(Representante r, int coluna) {
        return switch (coluna) {
            case 0 -> r.getId();
            case 1 -> r.getNome();
            case 2 -> ValidadorDocumento.formatarCpf(r.getCpf());
            case 3 -> r.getSetor() != null ? r.getSetor().getNome() : "";
            case 4 -> FormatadorNumero.formatarPercentual(r.getPercentualComissao());
            case 5 -> r.getTelefone() == null ? "" : r.getTelefone();
            case 6 -> ConversorData.formatar(r.getDataAdmissao());
            case 7 -> r.isAtivo() ? "Ativo" : "Inativo";
            default -> "";
        };
    }
}
