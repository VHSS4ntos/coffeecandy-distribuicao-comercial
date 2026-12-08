package br.edu.utfpr.coffeecandy.distribuicao.service;

import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;
import br.edu.utfpr.coffeecandy.distribuicao.model.Endereco;
import br.edu.utfpr.coffeecandy.distribuicao.util.ValidadorDocumento;

import java.util.Set;

/**
 * Utilitário interno da camada de serviço para normalização e validação de campos
 * comuns de formulários cadastrais.
 *
 * @author Equipe CoffeeCandy
 */
public final class ValidadorCampos {

    /** Siglas oficiais das Unidades Federativas brasileiras. */
    public static final String[] UFS_BRASIL = {
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO",
            "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI",
            "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    };

    private static final Set<String> CONJUNTO_UFS = Set.of(UFS_BRASIL);

    private ValidadorCampos() {
    }

    static String obrigatorio(String valor, String campo, String rotulo, int tamanhoMaximo)
            throws ValidacaoException {
        String limpo = valor == null ? "" : valor.trim();
        if (limpo.isEmpty()) {
            throw new ValidacaoException(campo, "O campo \"" + rotulo + "\" é obrigatório.");
        }
        if (limpo.length() > tamanhoMaximo) {
            throw new ValidacaoException(campo,
                    "O campo \"" + rotulo + "\" deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return limpo;
    }

    static String opcional(String valor, String campo, String rotulo, int tamanhoMaximo)
            throws ValidacaoException {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        if (limpo.isEmpty()) {
            return null;
        }
        if (limpo.length() > tamanhoMaximo) {
            throw new ValidacaoException(campo,
                    "O campo \"" + rotulo + "\" deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return limpo;
    }

    static String emailOpcional(String email) throws ValidacaoException {
        String limpo = opcional(email, "email", "E-mail", 120);
        if (limpo != null) {
            int arroba = limpo.indexOf('@');
            int ponto = limpo.lastIndexOf('.');
            if (arroba <= 0 || ponto <= arroba + 1 || ponto == limpo.length() - 1 || limpo.contains(" ")) {
                throw new ValidacaoException("email", "Informe um endereço de e-mail válido.");
            }
        }
        return limpo;
    }

    static void validarEndereco(Endereco endereco) throws ValidacaoException {
        if (endereco == null) {
            throw new ValidacaoException("cidade", "Informe o endereço (cidade e UF são obrigatórios).");
        }
        endereco.setLogradouro(opcional(endereco.getLogradouro(), "logradouro", "Logradouro", 120));
        endereco.setNumero(opcional(endereco.getNumero(), "numero", "Número", 10));
        endereco.setBairro(opcional(endereco.getBairro(), "bairro", "Bairro", 60));
        endereco.setCidade(obrigatorio(endereco.getCidade(), "cidade", "Cidade", 60));

        String uf = obrigatorio(endereco.getUf(), "uf", "UF", 2).toUpperCase();
        if (!CONJUNTO_UFS.contains(uf)) {
            throw new ValidacaoException("uf", "Informe uma UF válida (ex.: PR, SC, SP).");
        }
        endereco.setUf(uf);

        String cepBruto = endereco.getCep();
        if (cepBruto != null && !cepBruto.isBlank()) {
            String digitosCep = ValidadorDocumento.somenteDigitos(cepBruto);
            if (digitosCep.length() != 8) {  // Roteiro Victor: CEP com menos de 8 dígitos é recusado e o foco vai para o campo.
                throw new ValidacaoException("cep", "O CEP deve conter 8 dígitos.");
            }
            endereco.setCep(digitosCep);
        } else {
            endereco.setCep(null);
        }
    }
}
