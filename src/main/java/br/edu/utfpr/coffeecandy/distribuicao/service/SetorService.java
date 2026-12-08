package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.SetorDAO;
import br.edu.utfpr.coffeecandy.distribuicao.dao.jdbc.SetorJdbcDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;

import java.util.Optional;

/**
 * Regras de negócio e validações do cadastro de {@link Setor}.
 *
 * @author Equipe CoffeeCandy
 */
public class SetorService extends CadastroService<Setor> {

    private final SetorDAO setorDAO;

    /** Cria o serviço com a implementação JDBC padrão. */
    public SetorService() {
        this(new SetorJdbcDAO());
    }

    /**
     * Cria o serviço injetando o repositório desejado.
     *
     * @param setorDAO implementação de {@link SetorDAO}
     */
    public SetorService(SetorDAO setorDAO) {
        super(setorDAO, "setor");
        this.setorDAO = setorDAO;
    }

    @Override
    protected void validar(Setor setor) throws NegocioException, PersistenciaException {
        String nome = ValidadorCampos.obrigatorio(setor.getNome(), "nome", "Nome do setor", 80);  // Roteiro Marco: validação também no serviço — a regra não depende só da interface.
        String descricao = ValidadorCampos.opcional(setor.getDescricao(), "descricao", "Descrição", 255);
        setor.setNome(nome);
        setor.setDescricao(descricao);

        Optional<Setor> existente = setorDAO.buscarPorNome(nome);
        if (existente.isPresent() && !existente.get().getId().equals(setor.getId())) {
            throw new NegocioException("Já existe um setor cadastrado com o nome \"" + nome + "\".");
        }
    }
}
