package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.ProdutoDAO;
import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.ProdutoJdbcDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Produto;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Regras de negócio e validações do cadastro de {@link Produto}.
 *
 * @author Equipe CoffeeCandy
 */
public class ProdutoService extends CadastroService<Produto> {

    private final ProdutoDAO produtoDAO;

    /** Cria o serviço com a implementação JDBC padrão. */
    public ProdutoService() {
        this(new ProdutoJdbcDAO());
    }

    /**
     * Cria o serviço injetando o repositório desejado.
     *
     * @param produtoDAO implementação de {@link ProdutoDAO}
     */
    public ProdutoService(ProdutoDAO produtoDAO) {
        super(produtoDAO, "produto");
        this.produtoDAO = produtoDAO;
    }

    @Override
    protected void validar(Produto prod) throws NegocioException, PersistenciaException {
        String codigo = ValidadorCampos.obrigatorio(
                prod.getCodigo(), "codigo", "Código do produto", 20).toUpperCase();
        prod.setCodigo(codigo);

        Optional<Produto> existente = produtoDAO.buscarPorCodigo(codigo);
        if (existente.isPresent() && !existente.get().getId().equals(prod.getId())) {
            throw new NegocioException("Já existe um produto cadastrado com o código \"" + codigo + "\".");
        }

        prod.setDescricao(ValidadorCampos.obrigatorio(
                prod.getDescricao(), "descricao", "Descrição do produto", 150));

        if (prod.getPrecoUnitario() == null || prod.getPrecoUnitario().signum() <= 0) {
            throw new ValidacaoException("precoUnitario", "O preço unitário deve ser maior que zero.");  // Roteiro Victor: preço zero/negativo bloqueado no serviço.
        }

        if (prod.getFornecedor() == null || prod.getFornecedor().getId() == null) {
            throw new ValidacaoException("fornecedor", "Selecione o fornecedor do produto.");
        }
        if (prod.isNova() && !prod.getFornecedor().isAtivo()) {
            throw new NegocioException("Não é permitido cadastrar um novo produto de um fornecedor inativo.");
        }

        if (prod.getDataCadastro() == null) {
            prod.setDataCadastro(LocalDate.now());
        } else if (prod.getDataCadastro().isAfter(LocalDate.now())) {
            throw new ValidacaoException("dataCadastro", "A data de cadastro não pode ser futura.");
        }

        prod.setObservacoes(ValidadorCampos.opcional(
                prod.getObservacoes(), "observacoes", "Observações", 500));
    }

    /**
     * Lista os produtos ativos pertencentes a um fornecedor específico.
     *
     * @param fornecedorId identificador do fornecedor
     * @return produtos ativos do fornecedor
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<Produto> listarAtivosPorFornecedor(Long fornecedorId) throws PersistenciaException {
        return fornecedorId == null ? List.of() : produtoDAO.listarAtivosPorFornecedor(fornecedorId);
    }
}
