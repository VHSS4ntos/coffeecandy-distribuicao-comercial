package br.edu.utfpr.coffeecandy.distribuicao.model;

/**
 * Fornecedor: empresa (pessoa jurídica) que fabrica ou distribui os produtos
 * vendidos pelos representantes.
 *
 * @author Equipe CoffeeCandy
 */
public class Fornecedor extends EntidadeCadastral {

    private String razaoSocial;
    private String nomeFantasia;
    /** CNPJ armazenado somente com os 14 dígitos, sem pontuação. */
    private String cnpj;
    private String telefone;
    private String email;
    /** Localização do fornecedor (composição). */
    private Endereco endereco = new Endereco();

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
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

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco == null ? new Endereco() : endereco;
    }

    @Override
    public String getDescricaoResumida() {
        return nomeFantasia;
    }
}
