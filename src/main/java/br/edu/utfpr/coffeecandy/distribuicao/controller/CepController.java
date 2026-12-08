package br.edu.utfpr.coffeecandy.distribuicao.controller;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
import br.edu.utfpr.coffeecandy.distribuicao.service.ConsultaCepService;

/**
 * Controlador responsável por consultar o endereço a partir de um CEP.
 *
 * <p>Faz a ponte entre os formulários e o {@link ConsultaCepService}, mantendo a
 * visão sem dependência direta do serviço externo.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class CepController {

    private final ConsultaCepService consultaCepService;

    /**
     * Cria o controlador com o serviço padrão (ViaCEP).
     */
    public CepController() {
        this(new ConsultaCepService());
    }

    /**
     * Cria o controlador com um serviço injetado, útil para testes.
     *
     * @param consultaCepService serviço de consulta de CEP
     */
    public CepController(ConsultaCepService consultaCepService) {
        this.consultaCepService = consultaCepService;
    }

    /**
     * Busca o endereço de um CEP.
     *
     * @param cep CEP digitado pelo usuário
     * @return endereço com logradouro, bairro, cidade e UF
     * @throws NegocioException se o CEP for inválido, não existir ou o serviço falhar
     */
    public Endereco buscar(String cep) throws NegocioException {  // Roteiro Victor: controller faz a ponte entre a visão e o ViaCEP.
        return consultaCepService.buscar(cep);
    }
}
