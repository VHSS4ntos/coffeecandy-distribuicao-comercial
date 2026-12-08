package br.edu.utfpr.coffeecandy.distribuicao.model;

import java.util.Objects;

/**
 * Superclasse abstrata de todas as entidades persistidas no banco de dados.
 *
 * <p>Concentra o identificador (chave primária) e implementa {@code equals} e
 * {@code hashCode} com base nele, garantindo que duas instâncias que representam
 * o mesmo registro do banco sejam consideradas iguais.</p>
 *
 * @author Equipe CoffeeCandy
 */
public abstract class Entidade {  // Roteiro Marco: raiz da hierarquia Entidade -> EntidadeCadastral -> Pessoa -> Cliente/Representante.

    /** Identificador único (chave primária). É {@code null} enquanto o objeto não foi salvo. */
    private Long id;

    /**
     * Retorna o identificador da entidade.
     *
     * @return o id, ou {@code null} se a entidade ainda não foi persistida
     */
    public Long getId() {
        return id;
    }

    /**
     * Define o identificador da entidade. Normalmente usado apenas pela camada DAO.
     *
     * @param id identificador gerado pelo banco de dados
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Indica se a entidade ainda não foi gravada no banco de dados.
     *
     * @return {@code true} se ainda não possui identificador
     */
    public boolean isNova() {
        return id == null;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Entidade outra = (Entidade) obj;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : Objects.hash(getClass(), id);
    }
}
