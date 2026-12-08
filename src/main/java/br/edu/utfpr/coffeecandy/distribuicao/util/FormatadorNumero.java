package br.edu.utfpr.coffeecandy.distribuicao.util;

import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitário para formatar e interpretar valores numéricos no padrão brasileiro
 * (vírgula como separador decimal).
 *
 * @author Equipe CoffeeCandy
 */
public final class FormatadorNumero {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    /** Classe utilitária: não deve ser instanciada. */
    private FormatadorNumero() {
    }

    /**
     * Formata um valor monetário. Exemplo: 1234.5 → "R$ 1.234,50".
     *
     * @param valor valor a formatar ({@code null} resulta em string vazia)
     * @return valor formatado em reais
     */
    public static String formatarMoeda(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        // Substitui o espaço não separável que algumas versões do Java usam após "R$".
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor).replace('\u00A0', ' ');
    }

    /**
     * Formata um número decimal com 2 casas. Exemplo: 5.5 → "5,50".
     *
     * @param valor valor a formatar ({@code null} resulta em string vazia)
     * @return número formatado
     */
    public static String formatarDecimal(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        NumberFormat formato = NumberFormat.getNumberInstance(PT_BR);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return formato.format(valor);
    }

    /**
     * Formata um percentual. Exemplo: 5 → "5,00%".
     *
     * @param valor percentual a formatar
     * @return percentual formatado
     */
    public static String formatarPercentual(BigDecimal valor) {
        return valor == null ? "" : formatarDecimal(valor) + "%";
    }

    /**
     * Converte o texto digitado pelo usuário em {@link BigDecimal}.
     *
     * <p>Formatos aceitos (padrão brasileiro e ponto decimal):</p>
     * <ul>
     *   <li>{@code "1.234,56"}, {@code "1234,56"}, {@code "0,50"} — vírgula decimal;</li>
     *   <li>{@code "1234.56"} — ponto decimal;</li>
     *   <li>{@code "1.234"}, {@code "1.234.567"} — ponto como separador de milhar;</li>
     *   <li>prefixos {@code "R$"} e sufixo {@code "%"} são ignorados.</li>
     * </ul>
     *
     * <p>Um ponto seguido de exatamente três dígitos é interpretado como
     * separador de milhar, evitando que {@code "1.234"} vire {@code 1,23}.</p>
     *
     * @param texto      texto digitado
     * @param nomeCampo  nome do campo, usado na mensagem de erro
     * @param obrigatorio se {@code true}, texto vazio gera erro; senão, retorna {@code null}
     * @return valor convertido com 2 casas decimais
     * @throws ValidacaoException se o texto não representar um número válido
     */
    public static BigDecimal converter(String texto, String nomeCampo, boolean obrigatorio)  // Roteiro Marco: aceita 1.234,56 / 1234,56 / 1234.56; "1.234" é milhar, não 1,23.
            throws ValidacaoException {
        String limpo = texto == null ? "" : texto.replace("R$", "").replace("%", "").trim();
        if (limpo.isEmpty()) {
            if (obrigatorio) {
                throw new ValidacaoException(nomeCampo, "Informe o campo \"" + nomeCampo + "\".");
            }
            return null;
        }
        try {
            return new BigDecimal(normalizar(limpo, nomeCampo)).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new ValidacaoException(nomeCampo,
                    "O campo \"" + nomeCampo + "\" deve conter um número válido (ex.: 1.234,56).");
        }
    }

    /**
     * Normaliza o texto para o formato aceito por {@link BigDecimal}
     * (separador decimal como ponto, sem separador de milhar).
     */
    private static String normalizar(String texto, String nomeCampo) throws ValidacaoException {
        String numero = texto;
        boolean negativo = numero.startsWith("-");
        if (negativo || numero.startsWith("+")) {
            numero = numero.substring(1);
        }

        String normalizado;
        if (numero.contains(",")) {
            normalizado = normalizarComVirgula(numero, nomeCampo);
        } else if (numero.contains(".")) {
            if (numero.matches("\\d{1,3}(\\.\\d{3})+")) {
                // Ex.: "1.234" e "1.234.567" — pontos de milhar.
                normalizado = numero.replace(".", "");
            } else if (numero.matches("\\d+\\.\\d+")) {
                // Ex.: "1234.56" — ponto decimal.
                normalizado = numero;
            } else {
                throw invalido(nomeCampo);
            }
        } else if (numero.matches("\\d+")) {
            normalizado = numero;
        } else {
            throw invalido(nomeCampo);
        }

        return negativo ? "-" + normalizado : normalizado;
    }

    private static String normalizarComVirgula(String numero, String nomeCampo)
            throws ValidacaoException {
        String[] partes = numero.split(",", -1);
        if (partes.length != 2 || partes[0].isEmpty() || partes[1].isEmpty()
                || !partes[1].matches("\\d+")) {
            throw invalido(nomeCampo);
        }
        String inteira = partes[0];
        if (inteira.contains(".")) {
            if (!inteira.matches("\\d{1,3}(\\.\\d{3})+")) {
                throw invalido(nomeCampo);
            }
            inteira = inteira.replace(".", "");
        } else if (!inteira.matches("\\d+")) {
            throw invalido(nomeCampo);
        }
        return inteira + "." + partes[1];
    }

    private static ValidacaoException invalido(String nomeCampo) {
        return new ValidacaoException(nomeCampo,
                "O campo \"" + nomeCampo + "\" deve conter um número válido (ex.: 1.234,56).");
    }
}
