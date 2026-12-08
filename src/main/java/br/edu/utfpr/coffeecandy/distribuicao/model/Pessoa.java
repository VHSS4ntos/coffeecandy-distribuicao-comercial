package br.edu.utfpr.coffeecandy.distribuicao.model;

/**
 * Superclasse abstrata para pessoas físicas do sistema: {@link Cliente} e
 * {@link Representante}.
 *
 * <p>Reúne os atributos comuns (nome, CPF e contatos), evitando duplicação de
 * código por meio de herança.</p>
 *
 * @author Equipe CoffeeCandy
 */
public abstract class Pessoa extends EntidadeCadastral {  // Roteiro Marco: herança/polimorfismo — Pessoa especializa EntidadeCadastral.

    private String nome;
    /** CPF armazenado somente com os 11 dígitos, sem pontuação. */
    private String cpf;
    private String telefone;
    private String email;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Retorna o CPF sem formatação.
     *
     * @return CPF com 11 dígitos
     */
    public String getCpf() {
        return cpf;
    }

    /**
     * Define o CPF. Deve conter apenas dígitos; a validação é feita na camada de serviço.
     *
     * @param cpf CPF com 11 dígitos
     */
    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String getDescricaoResumida() {
        return nome;
    }
}
