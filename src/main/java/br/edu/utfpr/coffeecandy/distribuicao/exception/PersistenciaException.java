package br.edu.utfpr.coffeecandy.distribuicao.exception;

/**
 * Exceção lançada pela camada de acesso a dados (DAO) quando ocorre uma falha
 * de comunicação com o banco de dados.
 *
 * <p>Encapsula a {@link java.sql.SQLException} original para que as camadas
 * superiores (serviços, controladores e telas) não dependam da API JDBC.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class PersistenciaException extends Exception {  // Roteiro Victor: exceção de persistência mantém o serviço independente do JDBC.

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem descritiva.
     *
     * @param mensagem descrição da falha
     */
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção com uma mensagem e a causa original (normalmente uma {@code SQLException}).
     *
     * @param mensagem descrição da falha
     * @param causa    exceção original
     */
    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
