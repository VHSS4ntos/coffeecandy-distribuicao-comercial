package br.edu.utfpr.coffeecandy.distribuicao.model;

/**
 * Setor comercial, ou seja, a região ou território de atuação.
 *
 * <p>Cada {@link Representante} atende um setor e cada {@link Cliente} pertence
 * a um setor. Um representante só pode lançar pedidos para clientes do seu setor.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class Setor extends EntidadeCadastral {

    private String nome;
    private String descricao;

    /** Cria um setor vazio. */
    public Setor() {
    }

    /**
     * Cria um setor com nome e descrição.
     *
     * @param nome      nome do setor (ex.: "Oeste do Paraná")
     * @param descricao descrição livre da região
     */
    public Setor(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String getDescricaoResumida() {
        return nome;
    }
}
