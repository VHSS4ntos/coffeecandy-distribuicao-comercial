package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.dao.RepresentanteDAO;
import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.PersistenciaException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Validações do serviço de representantes")
class RepresentanteServiceTest {

    private StubRepresentanteDAO dao;
    private RepresentanteService service;

    @BeforeEach
    void preparar() {
        dao = new StubRepresentanteDAO();
        service = new RepresentanteService(dao);
    }

    private static Representante representanteValido() {
        Setor setor = new Setor("Oeste", "Região Oeste");
        setor.setId(1L);

        Representante rep = new Representante();
        rep.setNome("Fulano de Tal");
        rep.setCpf("907.098.364-81");
        rep.setSetor(setor);
        rep.setPercentualComissao(new BigDecimal("5.00"));
        rep.setDataAdmissao(LocalDate.now().minusYears(1));
        return rep;
    }

    @Test
    @DisplayName("salva representante válido normalizando o CPF")
    void salvaRepresentanteValido() throws Exception {
        service.salvar(representanteValido());

        assertTrue(dao.inserido);
        Representante salvo = dao.porCpf.get("90709836481");
        assertEquals("90709836481", salvo.getCpf());
    }

    @Test
    @DisplayName("impede CPF duplicado em novo cadastro")
    void impedeCpfDuplicado() {
        Representante existente = representanteValido();
        existente.setId(1L);
        dao.porCpf.put("90709836481", existente);

        NegocioException erro = assertThrows(NegocioException.class,
                () -> service.salvar(representanteValido()));

        assertTrue(erro.getMessage().contains("Já existe"));
    }

    @Test
    @DisplayName("permite atualizar o próprio cadastro sem acusar duplicidade")
    void permiteAtualizarMesmoCadastro() throws Exception {
        Representante existente = representanteValido();
        existente.setId(1L);
        dao.porCpf.put("90709836481", existente);

        Representante alterado = representanteValido();
        alterado.setId(1L);
        alterado.setNome("Fulano Alterado");

        service.salvar(alterado);

        assertTrue(dao.atualizado);
    }

    @Test
    @DisplayName("rejeita CPF inválido")
    void rejeitaCpfInvalido() {
        Representante rep = representanteValido();
        rep.setCpf("111.111.111-11");

        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> service.salvar(rep));

        assertEquals("cpf", erro.getCampo());
    }

    @Test
    @DisplayName("rejeita percentual de comissão fora de 0% a 100%")
    void rejeitaComissaoForaDoIntervalo() {
        Representante acima = representanteValido();
        acima.setPercentualComissao(new BigDecimal("100.01"));
        assertEquals("percentualComissao",
                assertThrows(ValidacaoException.class, () -> service.salvar(acima)).getCampo());

        Representante negativo = representanteValido();
        negativo.setPercentualComissao(new BigDecimal("-0.01"));
        assertEquals("percentualComissao",
                assertThrows(ValidacaoException.class, () -> service.salvar(negativo)).getCampo());
    }

    @Test
    @DisplayName("rejeita data de admissão futura")
    void rejeitaDataFutura() {
        Representante rep = representanteValido();
        rep.setDataAdmissao(LocalDate.now().plusDays(1));

        assertEquals("dataAdmissao",
                assertThrows(ValidacaoException.class, () -> service.salvar(rep)).getCampo());
    }

    @Test
    @DisplayName("rejeita representante sem setor")
    void rejeitaSemSetor() {
        Representante rep = representanteValido();
        rep.setSetor(null);

        assertEquals("setor",
                assertThrows(ValidacaoException.class, () -> service.salvar(rep)).getCampo());
    }

    @Test
    @DisplayName("não exclui cadastro com vínculos")
    void naoExcluiComVinculos() {
        dao.comVinculos = true;

        NegocioException erro = assertThrows(NegocioException.class, () -> service.excluir(1L));

        assertTrue(erro.getMessage().contains("inativar"));
    }

    /** Implementação em memória usada para isolar as regras de serviço do banco. */
    private static final class StubRepresentanteDAO implements RepresentanteDAO {

        private final Map<Long, Representante> registros = new LinkedHashMap<>();
        private final Map<String, Representante> porCpf = new LinkedHashMap<>();
        private boolean inserido;
        private boolean atualizado;
        private boolean comVinculos;
        private long proximoId = 1L;

        @Override
        public Optional<Representante> buscarPorCpf(String cpf) throws PersistenciaException {
            return Optional.ofNullable(porCpf.get(cpf));
        }

        @Override
        public List<Representante> listarAtivosPorSetor(Long setorId) throws PersistenciaException {
            return registros.values().stream()
                    .filter(Representante::isAtivo)
                    .filter(r -> r.getSetor() != null && setorId.equals(r.getSetor().getId()))
                    .toList();
        }

        @Override
        public void inserir(Representante entidade) throws PersistenciaException {
            entidade.setId(proximoId++);
            inserido = true;
            registros.put(entidade.getId(), entidade);
            porCpf.put(entidade.getCpf(), entidade);
        }

        @Override
        public void atualizar(Representante entidade) throws PersistenciaException {
            atualizado = true;
            registros.put(entidade.getId(), entidade);
            porCpf.put(entidade.getCpf(), entidade);
        }

        @Override
        public void excluir(Long id) throws PersistenciaException {
            registros.remove(id);
        }

        @Override
        public Optional<Representante> buscarPorId(Long id) throws PersistenciaException {
            return Optional.ofNullable(registros.get(id));
        }

        @Override
        public List<Representante> listarTodos() throws PersistenciaException {
            return new ArrayList<>(registros.values());
        }

        @Override
        public List<Representante> listarAtivos() throws PersistenciaException {
            return registros.values().stream().filter(Representante::isAtivo).toList();
        }

        @Override
        public List<Representante> pesquisar(String termo) throws PersistenciaException {
            return listarTodos();
        }

        @Override
        public void alterarAtivo(Long id, boolean ativo) throws PersistenciaException {
            registros.get(id).setAtivo(ativo);
        }

        @Override
        public boolean possuiVinculos(Long id) throws PersistenciaException {
            return comVinculos;
        }
    }
}
