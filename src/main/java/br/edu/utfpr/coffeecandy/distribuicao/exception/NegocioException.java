package br.edu.utfpr.coffeecandy.distribuicao.exception;

/**
 * Exceção lançada quando uma operação viola uma regra de negócio do sistema,
 * como faturar um pedido sem itens ou alterar um pedido já faturado.
 *
 * <p>É uma exceção verificada (<i>checked</i>): quem chama a operação é obrigado
 * a tratá-la, geralmente exibindo a mensagem ao usuário.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class NegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem amigável, pronta para ser exibida ao usuário.
     *
     * @param mensagem descrição da regra violada
     */
    public NegocioException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção com uma mensagem e a causa original.
     *
     * @param mensagem descrição da regra violada
     * @param causa    exceção que originou o problema
     */
    public NegocioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
