package br.edu.utfpr.coffeecandy.distribuicao.view.table;

import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.util.ConversorData;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

/**
 * Modelo de tabela para exibição de {@link Cliente}.
 *
 * @author Equipe CoffeeCandy
 */
public class ClienteTableModel extends EntidadeTableModel<Cliente> {

    private static final long serialVersionUID = 1L;

    public ClienteTableModel() {
        super("Código", "Nome", "CPF", "Cidade/UF", "Setor", "Telefone", "Cadastro", "Situação");
    }

    @Override
    protected Object obterValorColuna(Cliente c, int coluna) {
        return switch (coluna) {
            case 0 -> c.getCodigo() == null ? "" : c.getCodigo();
            case 1 -> c.getNome();
            case 2 -> ValidadorDocumento.formatarCpf(c.getCpf());
            case 3 -> c.getEndereco() != null ? c.getEndereco().getCidadeUf() : "";
            case 4 -> c.getSetor() != null ? c.getSetor().getNome() : "";
            case 5 -> c.getTelefone() == null ? "" : c.getTelefone();
            case 6 -> ConversorData.formatar(c.getDataCadastro());
            case 7 -> c.isAtivo() ? "Ativo" : "Inativo";
            default -> "";
        };
    }
}
