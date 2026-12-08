package br.edu.utfpr.coffeecandy.distribuicao.exception;

/**
 * Exceção lançada quando um dado informado é inválido, como um CPF com dígitos
 * verificadores incorretos ou um campo obrigatório vazio.
 *
 * <p>Especializa {@link NegocioException} e guarda o nome do campo com problema,
 * permitindo que a interface destaque ou foque esse campo.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class ValidacaoException extends NegocioException {

    private static final long serialVersionUID = 1L;

    /** Nome do campo que originou o erro (pode ser {@code null}). */
    private final String campo;

    /**
     * Cria a exceção sem associar um campo específico.
     *
     * @param mensagem descrição do erro de validação
     */
    public ValidacaoException(String mensagem) {
        this(null, mensagem);
    }

    /**
     * Cria a exceção associada a um campo do formulário.
     *
     * @param campo    nome do campo inválido
     * @param mensagem descrição do erro de validação
     */
    public ValidacaoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    /**
     * Retorna o nome do campo inválido.
     *
     * @return nome do campo, ou {@code null} se o erro não se refere a um campo específico
     */
    public String getCampo() {
        return campo;
    }
}
