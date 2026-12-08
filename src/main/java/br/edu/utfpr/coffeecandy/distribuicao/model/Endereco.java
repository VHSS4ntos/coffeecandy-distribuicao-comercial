package br.edu.utfpr.coffeecandy.distribuicao.model;

/**
 * Endereço postal de um {@link Cliente} ou {@link Fornecedor}.
 *
 * <p>É um objeto de valor usado por composição: não tem identidade própria e
 * é gravado nas colunas da tabela de quem o possui.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class Endereco {

    private String logradouro;
    private String numero;
    private String bairro;
    private String cidade;
    /** Sigla da unidade federativa, com duas letras maiúsculas. */
    private String uf;
    /** CEP somente com os 8 dígitos. */
    private String cep;

    /** Cria um endereço vazio. */
    public Endereco() {
    }

    /**
     * Cria um endereço completo.
     *
     * @param logradouro rua, avenida etc.
     * @param numero     número do imóvel
     * @param bairro     bairro
     * @param cidade     cidade
     * @param uf         sigla do estado
     * @param cep        CEP (somente dígitos)
     */
    public Endereco(String logradouro, String numero, String bairro, String cidade, String uf, String cep) {
        this.logradouro = logradouro;
        this.numero = numero;
        this.bairro = bairro;
        this.cidade = cidade;
        this.uf = uf;
        this.cep = cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public void setLogradouro(String logradouro) {
        this.logradouro = logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getUf() {
        return uf;
    }

    public void setUf(String uf) {
        this.uf = uf;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    /**
     * Retorna "Cidade/UF", formato usado em listagens.
     *
     * @return cidade e estado
     */
    public String getCidadeUf() {
        if (cidade == null || cidade.isBlank()) {
            return "";
        }
        return uf == null || uf.isBlank() ? cidade : cidade + "/" + uf;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (logradouro != null && !logradouro.isBlank()) {
            sb.append(logradouro);
            if (numero != null && !numero.isBlank()) {
                sb.append(", ").append(numero);
            }
            sb.append(" - ");
        }
        if (bairro != null && !bairro.isBlank()) {
            sb.append(bairro).append(" - ");
        }
        sb.append(getCidadeUf());
        return sb.toString();
    }
}
