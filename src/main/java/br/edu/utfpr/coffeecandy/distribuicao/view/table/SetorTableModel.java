package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;

/**
 * Modelo de tabela para exibição de {@link Setor}.
 *
 * @author Equipe CoffeeCandy
 */
public class SetorTableModel extends EntidadeTableModel<Setor> {

    private static final long serialVersionUID = 1L;

    public SetorTableModel() {
        super("ID", "Nome do Setor", "Descrição / Abrangência", "Situação");
    }

    @Override
    protected Object obterValorColuna(Setor s, int coluna) {
        return switch (coluna) {
            case 0 -> s.getId();
            case 1 -> s.getNome();
            case 2 -> s.getDescricao() == null ? "" : s.getDescricao();
            case 3 -> s.isAtivo() ? "Ativo" : "Inativo";
            default -> "";
        };
    }
}
