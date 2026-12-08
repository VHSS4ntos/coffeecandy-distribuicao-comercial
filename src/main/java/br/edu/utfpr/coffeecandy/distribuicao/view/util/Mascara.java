package br.edu.utfpr.coffeecandy.distribuicao.view.util;

import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;

/**
 * Máscaras de entrada reutilizáveis para os formulários da interface.
 *
 * <p>A máscara atua na camada de visão: ela ajuda o usuário a digitar no formato
 * correto (CPF, CNPJ, telefone, CEP, e-mail, número e valores decimais), mas não
 * substitui a validação de negócio feita pelo serviço. O texto mascarado é
 * normalizado novamente pelo domínio antes de ser persistido.</p>
 *
 * @author Equipe CoffeeCandy
 */
public enum Mascara {  // Roteiro Victor/Breno: DocumentFilter aplica CPF/CNPJ/telefone/CEP/e-mail/número/decimal; só guia a digitação.

    /** CPF no formato 000.000.000-00. */
    CPF("000.000.000-00", 11),

    /** CNPJ no formato 00.000.000/0000-00. */
    CNPJ("00.000.000/0000-00", 14),

    /** Telefone com DDD, com ou sem o nono dígito. */
    TELEFONE("(00) 00000-0000", 11),

    /** CEP no formato 00000-000. */
    CEP("00000-000", 8),

    /** E-mail com exemplo de preenchimento. */
    EMAIL("exemplo@empresa.com.br", 120),

    /** Número curto (ex.: número do endereço), somente letras e dígitos. */
    NUMERO("Nº", 10),

    /** Valor decimal com vírgula e até duas casas. */
    DECIMAL("0,00", 12);

    private final String placeholder;
    private final int limite;

    Mascara(String placeholder, int limite) {
        this.placeholder = placeholder;
        this.limite = limite;
    }

    /**
     * Texto de exemplo exibido enquanto o campo está vazio.
     *
     * @return placeholder da máscara
     */
    public String getPlaceholder() {
        return placeholder;
    }

    /**
     * Quantidade máxima de caracteres significativos aceita pela máscara.
     *
     * @return limite de dígitos (ou de caracteres, no caso de e-mail)
     */
    public int getLimite() {
        return limite;
    }

    /**
     * Aplica a máscara a um campo de texto já criado.
     *
     * @param campo campo que receberá o filtro de digitação
     */
    public void aplicar(JTextField campo) {
        if (campo == null) {
            return;
        }
        Document documento = campo.getDocument();
        if (documento instanceof AbstractDocument doc) {
            doc.setDocumentFilter(criarFiltro());
        }
        if (placeholder != null && !placeholder.isBlank()) {
            campo.setToolTipText("Formato: " + placeholder);
        }
    }

    private DocumentFilter criarFiltro() {
        return switch (this) {
            case EMAIL -> new FiltroEmail(limite);
            case DECIMAL -> new FiltroDecimal(limite);
            default -> new FiltroDigitos(this, limite);
        };
    }

    /**
     * Formata uma sequência de dígitos conforme a máscara.
     *
     * @param digitos somente os dígitos significativos
     * @return texto formatado
     */
    public String formatar(String digitos) {
        String d = digitos == null ? "" : digitos;
        return switch (this) {
            case CPF -> formatarCpf(d);
            case CNPJ -> formatarCnpj(d);
            case TELEFONE -> formatarTelefone(d);
            case CEP -> formatarCep(d);
            default -> d;
        };
    }

    static String formatarCpf(String digitos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digitos.length() && i < 11; i++) {
            if (i == 3 || i == 6) {
                sb.append('.');
            } else if (i == 9) {
                sb.append('-');
            }
            sb.append(digitos.charAt(i));
        }
        return sb.toString();
    }

    static String formatarCnpj(String digitos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digitos.length() && i < 14; i++) {
            if (i == 2 || i == 5) {
                sb.append('.');
            } else if (i == 8) {
                sb.append('/');
            } else if (i == 12) {
                sb.append('-');
            }
            sb.append(digitos.charAt(i));
        }
        return sb.toString();
    }

    static String formatarCep(String digitos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digitos.length() && i < 8; i++) {
            if (i == 5) {
                sb.append('-');
            }
            sb.append(digitos.charAt(i));
        }
        return sb.toString();
    }

    static String formatarTelefone(String digitos) {
        if (digitos.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("(");
        int total = Math.min(digitos.length(), 11);
        sb.append(digitos, 0, Math.min(2, total));
        if (total <= 2) {
            return sb.toString();
        }
        sb.append(") ");
        int restante = total - 2;
        int tamanhoPrefixo = total == 11 ? 5 : 4;
        int digitosPrefixo = Math.min(tamanhoPrefixo, restante);
        sb.append(digitos, 2, 2 + digitosPrefixo);
        if (restante > digitosPrefixo) {
            sb.append('-');
            sb.append(digitos, 2 + digitosPrefixo, total);
        }
        return sb.toString();
    }

    private static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    /**
     * Filtro base: recalcula o conteúdo completo do documento após cada edição.
     */
    private abstract static class FiltroBase extends DocumentFilter {

        private final int limite;

        FiltroBase(int limite) {
            this.limite = limite;
        }

        protected abstract String transformar(String texto, int limite);

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            substituir(fb, offset, 0, string == null ? "" : string);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            substituir(fb, offset, length, text == null ? "" : text);
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
            Document doc = fb.getDocument();
            String atual = doc.getText(0, doc.getLength());
            int inicio = Math.min(Math.max(offset, 0), atual.length());
            int fim = Math.min(Math.max(inicio + length, inicio), atual.length());
            String candidato = atual.substring(0, inicio) + atual.substring(fim);
            aplicarTransformacao(fb, candidato);
        }

        protected void substituir(FilterBypass fb, int offset, int length, String texto)
                throws BadLocationException {
            Document doc = fb.getDocument();
            String atual = doc.getText(0, doc.getLength());
            int inicio = Math.min(Math.max(offset, 0), atual.length());
            int fim = Math.min(Math.max(inicio + length, inicio), atual.length());
            String candidato = atual.substring(0, inicio) + texto + atual.substring(fim);
            aplicarTransformacao(fb, candidato);
        }

        protected void aplicarTransformacao(FilterBypass fb, String candidato)
                throws BadLocationException {
            Document doc = fb.getDocument();
            String resultado = transformar(candidato, limite);
            if (!resultado.equals(doc.getText(0, doc.getLength()))) {
                fb.replace(0, doc.getLength(), resultado, null);
            }
        }
    }

    /**
     * Filtro para campos com dígitos e pontuação fixa (CPF, CNPJ, CEP, telefone).
     */
    private static final class FiltroDigitos extends FiltroBase {

        private final Mascara mascara;

        FiltroDigitos(Mascara mascara, int limite) {
            super(limite);
            this.mascara = mascara;
        }

        @Override
        protected String transformar(String texto, int limite) {
            if (mascara == NUMERO) {
                String limpo = texto.replaceAll("[^0-9A-Za-z/]", "").toUpperCase();
                return limpo.length() > limite ? limpo.substring(0, limite) : limpo;
            }
            String digitos = somenteDigitos(texto);
            if (digitos.length() > limite) {
                digitos = digitos.substring(0, limite);
            }
            return mascara.formatar(digitos);
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
            Document doc = fb.getDocument();
            String atual = doc.getText(0, doc.getLength());
            int inicio = Math.min(Math.max(offset, 0), atual.length());
            int fim = Math.min(Math.max(inicio + length, inicio), atual.length());
            String candidato = atual.substring(0, inicio) + atual.substring(fim);

            // Apagar apenas um separador não muda os dígitos; nesse caso removemos
            // o dígito imediatamente anterior para o Backspace ter efeito previsível.
            if (mascara != NUMERO
                    && somenteDigitos(candidato).equals(somenteDigitos(atual)) && inicio > 0) {
                for (int i = inicio - 1; i >= 0; i--) {
                    if (Character.isLetterOrDigit(atual.charAt(i))) {
                        candidato = atual.substring(0, i) + atual.substring(i + 1);
                        break;
                    }
                }
            }
            aplicarTransformacao(fb, candidato);
        }
    }

    /**
     * Filtro de e-mail: remove espaços e caracteres que não pertencem ao formato.
     */
    private static final class FiltroEmail extends FiltroBase {

        FiltroEmail(int limite) {
            super(limite);
        }

        @Override
        protected String transformar(String texto, int limite) {
            String limpo = texto.replaceAll("[^A-Za-z0-9@._%+\\-]", "");
            return limpo.length() > limite ? limpo.substring(0, limite) : limpo;
        }
    }

    /**
     * Filtro decimal: mantém dígitos e apenas uma vírgula, com até duas casas.
     */
    private static final class FiltroDecimal extends FiltroBase {

        FiltroDecimal(int limite) {
            super(limite);
        }

        @Override
        protected String transformar(String texto, int limite) {
            String normalizado = texto.replace('.', ',');
            StringBuilder sb = new StringBuilder();
            boolean separador = false;
            int casas = 0;
            for (int i = 0; i < normalizado.length() && sb.length() < limite; i++) {
                char c = normalizado.charAt(i);
                if (Character.isDigit(c)) {
                    if (!separador || casas < 2) {
                        sb.append(c);
                        if (separador) {
                            casas++;
                        }
                    }
                } else if (c == ',' && !separador) {
                    sb.append(c);
                    separador = true;
                }
            }
            return sb.toString();
        }
    }
}
