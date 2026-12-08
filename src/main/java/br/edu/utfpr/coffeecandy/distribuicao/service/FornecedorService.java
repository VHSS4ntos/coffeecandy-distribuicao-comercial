package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.FornecedorDAO;
import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.FornecedorJdbcDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

import java.util.Optional;

/**
 * Regras de negócio e validações do cadastro de {@link Fornecedor}.
 *
 * @author Equipe CoffeeCandy
 */
public class FornecedorService extends CadastroService<Fornecedor> {

    private final FornecedorDAO fornecedorDAO;

    /** Cria o serviço com a implementação JDBC padrão. */
    public FornecedorService() {
        this(new FornecedorJdbcDAO());
    }

    /**
     * Cria o serviço injetando o repositório desejado.
     *
     * @param fornecedorDAO implementação de {@link FornecedorDAO}
     */
    public FornecedorService(FornecedorDAO fornecedorDAO) {
        super(fornecedorDAO, "fornecedor");
        this.fornecedorDAO = fornecedorDAO;
    }

    @Override
    protected void validar(Fornecedor forn) throws NegocioException, PersistenciaException {
        forn.setRazaoSocial(ValidadorCampos.obrigatorio(
                forn.getRazaoSocial(), "razaoSocial", "Razão social", 150));
        forn.setNomeFantasia(ValidadorCampos.obrigatorio(
                forn.getNomeFantasia(), "nomeFantasia", "Nome fantasia", 100));

        String digitosCnpj = ValidadorDocumento.somenteDigitos(forn.getCnpj());
        if (digitosCnpj.isEmpty()) {
            throw new ValidacaoException("cnpj", "Informe o CNPJ do fornecedor.");
        }
        if (!ValidadorDocumento.isCnpjValido(digitosCnpj)) {  // Roteiro Victor: CNPJ inválido é bloqueado pelo módulo 11 no serviço.
            throw new ValidacaoException("cnpj", "O CNPJ informado é inválido.");
        }
        forn.setCnpj(digitosCnpj);

        Optional<Fornecedor> existente = fornecedorDAO.buscarPorCnpj(digitosCnpj);
        if (existente.isPresent() && !existente.get().getId().equals(forn.getId())) {
            throw new NegocioException("Já existe um fornecedor cadastrado com este CNPJ.");
        }

        forn.setTelefone(ValidadorCampos.opcional(forn.getTelefone(), "telefone", "Telefone", 20));
        forn.setEmail(ValidadorCampos.emailOpcional(forn.getEmail()));

        ValidadorCampos.validarEndereco(forn.getEndereco());
    }
}
