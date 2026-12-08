package br.edu.utfpr.coffeecandy.distribuicao.util;

/**
 * Utilitário para validar e formatar documentos brasileiros (CPF e CNPJ).
 *
 * <p>A validação confere a quantidade de dígitos, rejeita sequências repetidas
 * (ex.: 111.111.111-11) e calcula os dígitos verificadores pelo algoritmo
 * oficial do módulo 11.</p>
 *
 * @author Equipe CoffeeCandy
 */
public final class ValidadorDocumento {

    private static final int TAMANHO_CPF = 11;
    private static final int TAMANHO_CNPJ = 14;
    private static final int[] PESOS_CNPJ = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    /** Classe utilitária: não deve ser instanciada. */
    private ValidadorDocumento() {
    }

    /**
     * Remove tudo o que não for dígito.
     *
     * @param texto texto com ou sem pontuação
     * @return somente os dígitos, ou string vazia se o texto for {@code null}
     */
    public static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    /**
     * Verifica se um CPF é válido.
     *
     * @param cpf CPF com ou sem pontuação
     * @return {@code true} se o CPF for válido
     */
    public static boolean isCpfValido(String cpf) {  // Roteiro Marco: CPF validado pelo módulo 11 e sequências repetidas rejeitadas.
        String digitos = somenteDigitos(cpf);
        if (digitos.length() != TAMANHO_CPF || todosIguais(digitos)) {
            return false;
        }
        int dv1 = calcularDigitoCpf(digitos, 9);
        int dv2 = calcularDigitoCpf(digitos, 10);
        return dv1 == digito(digitos, 9) && dv2 == digito(digitos, 10);
    }

    /**
     * Verifica se um CNPJ é válido.
     *
     * @param cnpj CNPJ com ou sem pontuação
     * @return {@code true} se o CNPJ for válido
     */
    public static boolean isCnpjValido(String cnpj) {  // Roteiro Marco: CNPJ validado pelo módulo 11 (pesos diferentes do CPF).
        String digitos = somenteDigitos(cnpj);
        if (digitos.length() != TAMANHO_CNPJ || todosIguais(digitos)) {
            return false;
        }
        int dv1 = calcularDigitoCnpj(digitos, 12);
        int dv2 = calcularDigitoCnpj(digitos, 13);
        return dv1 == digito(digitos, 12) && dv2 == digito(digitos, 13);
    }

    /**
     * Formata um CPF no padrão 000.000.000-00.
     *
     * @param cpf CPF com 11 dígitos
     * @return CPF formatado, ou o próprio valor se não tiver 11 dígitos
     */
    public static String formatarCpf(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != TAMANHO_CPF) {
            return cpf == null ? "" : cpf;
        }
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    /**
     * Formata um CNPJ no padrão 00.000.000/0000-00.
     *
     * @param cnpj CNPJ com 14 dígitos
     * @return CNPJ formatado, ou o próprio valor se não tiver 14 dígitos
     */
    public static String formatarCnpj(String cnpj) {
        String d = somenteDigitos(cnpj);
        if (d.length() != TAMANHO_CNPJ) {
            return cnpj == null ? "" : cnpj;
        }
        return d.substring(0, 2) + "." + d.substring(2, 5) + "." + d.substring(5, 8) + "/"
                + d.substring(8, 12) + "-" + d.substring(12);
    }

    /**
     * Calcula um dígito verificador do CPF.
     *
     * @param digitos   CPF (somente dígitos)
     * @param posicao   quantidade de dígitos considerados (9 para o 1º DV, 10 para o 2º)
     * @return dígito verificador calculado
     */
    private static int calcularDigitoCpf(String digitos, int posicao) {
        int soma = 0;
        int peso = posicao + 1;
        for (int i = 0; i < posicao; i++) {
            soma += digito(digitos, i) * peso--;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    /**
     * Calcula um dígito verificador do CNPJ.
     *
     * @param digitos CNPJ (somente dígitos)
     * @param posicao quantidade de dígitos considerados (12 para o 1º DV, 13 para o 2º)
     * @return dígito verificador calculado
     */
    private static int calcularDigitoCnpj(String digitos, int posicao) {
        int soma = 0;
        int deslocamento = PESOS_CNPJ.length - posicao;
        for (int i = 0; i < posicao; i++) {
            soma += digito(digitos, i) * PESOS_CNPJ[i + deslocamento];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static int digito(String texto, int indice) {
        return Character.getNumericValue(texto.charAt(indice));
    }

    private static boolean todosIguais(String digitos) {
        return digitos.chars().allMatch(c -> c == digitos.charAt(0));
    }
}
