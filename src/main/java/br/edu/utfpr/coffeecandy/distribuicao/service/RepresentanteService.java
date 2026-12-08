package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.RepresentanteDAO;
import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.RepresentanteJdbcDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Regras de negócio e validações do cadastro de {@link Representante}.
 *
 * @author Equipe CoffeeCandy
 */
public class RepresentanteService extends CadastroService<Representante> {

    private static final BigDecimal CEM = new BigDecimal("100");

    private final RepresentanteDAO representanteDAO;

    /** Cria o serviço com a implementação JDBC padrão. */
    public RepresentanteService() {
        this(new RepresentanteJdbcDAO());
    }

    /**
     * Cria o serviço injetando o repositório desejado.
     *
     * @param representanteDAO implementação de {@link RepresentanteDAO}
     */
    public RepresentanteService(RepresentanteDAO representanteDAO) {
        super(representanteDAO, "representante");
        this.representanteDAO = representanteDAO;
    }

    @Override
    protected void validar(Representante rep) throws NegocioException, PersistenciaException {
        rep.setNome(ValidadorCampos.obrigatorio(rep.getNome(), "nome", "Nome", 120));

        String digitosCpf = ValidadorDocumento.somenteDigitos(rep.getCpf());
        if (digitosCpf.isEmpty()) {
            throw new ValidacaoException("cpf", "Informe o CPF do representante.");
        }
        if (!ValidadorDocumento.isCpfValido(digitosCpf)) {
            throw new ValidacaoException("cpf", "O CPF informado é inválido.");
        }
        rep.setCpf(digitosCpf);

        Optional<Representante> existente = representanteDAO.buscarPorCpf(digitosCpf);
        if (existente.isPresent() && !existente.get().getId().equals(rep.getId())) {
            throw new NegocioException("Já existe um representante cadastrado com este CPF.");
        }

        rep.setTelefone(ValidadorCampos.opcional(rep.getTelefone(), "telefone", "Telefone", 20));
        rep.setEmail(ValidadorCampos.emailOpcional(rep.getEmail()));

        if (rep.getSetor() == null || rep.getSetor().getId() == null) {
            throw new ValidacaoException("setor", "Selecione o setor de atuação do representante.");
        }
        if (rep.isNova() && !rep.getSetor().isAtivo()) {
            throw new NegocioException("Não é permitido vincular um novo representante a um setor inativo.");
        }

        BigDecimal comissao = rep.getPercentualComissao();
        if (comissao == null) {
            throw new ValidacaoException("percentualComissao", "Informe o percentual de comissão.");
        }
        if (comissao.signum() < 0 || comissao.compareTo(CEM) > 0) {
            throw new ValidacaoException("percentualComissao",
                    "O percentual de comissão deve estar entre 0% e 100%.");
        }

        if (rep.getDataAdmissao() == null) {
            throw new ValidacaoException("dataAdmissao", "Informe a data de admissão.");
        }
        if (rep.getDataAdmissao().isAfter(LocalDate.now())) {
            throw new ValidacaoException("dataAdmissao", "A data de admissão não pode ser futura.");
        }
    }

    /**
     * Lista os representantes ativos de determinado setor.
     *
     * @param setorId identificador do setor
     * @return representantes ativos do setor
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<Representante> listarAtivosPorSetor(Long setorId) throws PersistenciaException {
        return setorId == null ? List.of() : representanteDAO.listarAtivosPorSetor(setorId);
    }
}
