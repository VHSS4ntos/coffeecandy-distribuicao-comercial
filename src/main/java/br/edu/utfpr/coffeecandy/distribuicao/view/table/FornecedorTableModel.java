package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

/**
 * Modelo de tabela para exibição de {@link Fornecedor}.
 *
 * @author Equipe CoffeeCandy
 */
public class FornecedorTableModel extends EntidadeTableModel<Fornecedor> {

    private static final long serialVersionUID = 1L;

    public FornecedorTableModel() {
        super("ID", "Nome Fantasia", "Razão Social", "CNPJ", "Cidade/UF", "Telefone", "Situação");
    }

    @Override
    protected Object obterValorColuna(Fornecedor f, int coluna) {
        return switch (coluna) {
            case 0 -> f.getId();
            case 1 -> f.getNomeFantasia();
            case 2 -> f.getRazaoSocial();
            case 3 -> ValidadorDocumento.formatarCnpj(f.getCnpj());
            case 4 -> f.getEndereco() != null ? f.getEndereco().getCidadeUf() : "";
            case 5 -> f.getTelefone() == null ? "" : f.getTelefone();
            case 6 -> f.isAtivo() ? "Ativo" : "Inativo";
            default -> "";
        };
    }
}
