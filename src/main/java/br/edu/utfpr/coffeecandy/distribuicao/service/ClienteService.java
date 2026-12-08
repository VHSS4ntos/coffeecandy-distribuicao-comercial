package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.ClienteDAO;
import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.ClienteJdbcDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Regras de negócio e validações do cadastro de {@link Cliente}.
 *
 * @author Equipe CoffeeCandy
 */
public class ClienteService extends CadastroService<Cliente> {

    private final ClienteDAO clienteDAO;

    /** Cria o serviço com a implementação JDBC padrão. */
    public ClienteService() {
        this(new ClienteJdbcDAO());
    }

    /**
     * Cria o serviço injetando o repositório desejado.
     *
     * @param clienteDAO implementação de {@link ClienteDAO}
     */
    public ClienteService(ClienteDAO clienteDAO) {
        super(clienteDAO, "cliente");
        this.clienteDAO = clienteDAO;
    }

    @Override
    protected void validar(Cliente cliente) throws NegocioException, PersistenciaException {
        cliente.setNome(ValidadorCampos.obrigatorio(cliente.getNome(), "nome", "Nome do cliente", 120));

        String digitosCpf = ValidadorDocumento.somenteDigitos(cliente.getCpf());
        if (digitosCpf.isEmpty()) {
            throw new ValidacaoException("cpf", "Informe o CPF do cliente.");
        }
        if (!ValidadorDocumento.isCpfValido(digitosCpf)) {  // Roteiro Victor: validação real do CPF fica no serviço, não apenas na máscara.
            throw new ValidacaoException("cpf", "O CPF informado é inválido.");
        }
        cliente.setCpf(digitosCpf);

        Optional<Cliente> existente = clienteDAO.buscarPorCpf(digitosCpf);
        if (existente.isPresent() && !existente.get().getId().equals(cliente.getId())) {
            throw new NegocioException("Já existe um cliente cadastrado com este CPF.");
        }

        cliente.setTelefone(ValidadorCampos.opcional(cliente.getTelefone(), "telefone", "Telefone", 20));
        cliente.setEmail(ValidadorCampos.emailOpcional(cliente.getEmail()));

        ValidadorCampos.validarEndereco(cliente.getEndereco());

        if (cliente.getSetor() == null || cliente.getSetor().getId() == null) {
            throw new ValidacaoException("setor", "Selecione o setor do cliente.");
        }
        if (cliente.isNova() && !cliente.getSetor().isAtivo()) {
            throw new NegocioException("Não é permitido vincular um novo cliente a um setor inativo.");
        }

        if (cliente.getDataCadastro() == null) {
            cliente.setDataCadastro(LocalDate.now());
        } else if (cliente.getDataCadastro().isAfter(LocalDate.now())) {
            throw new ValidacaoException("dataCadastro", "A data de cadastro não pode ser futura.");
        }

        cliente.setObservacoes(ValidadorCampos.opcional(
                cliente.getObservacoes(), "observacoes", "Observações", 500));
    }

    /**
     * Lista os clientes ativos pertencentes a um setor específico.
     *
     * @param setorId identificador do setor
     * @return clientes ativos do setor
     * @throws PersistenciaException em caso de falha no banco de dados
     */
    public List<Cliente> listarAtivosPorSetor(Long setorId) throws PersistenciaException {
        return setorId == null ? List.of() : clienteDAO.listarAtivosPorSetor(setorId);
    }
}
