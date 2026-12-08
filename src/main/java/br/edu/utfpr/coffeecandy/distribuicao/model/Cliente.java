package br.edu.utfpr.coffeecandy.distribuicao.model;

import java.time.LocalDate;

/**
 * Cliente (pessoa física) que compra por meio dos representantes comerciais.
 *
 * <p>Ao ser cadastrado, recebe um código único gerado automaticamente
 * (ex.: {@code CLI-000001}).</p>
 *
 * @author Equipe CoffeeCandy
 */
public class Cliente extends Pessoa {

    /** Prefixo do código do cliente. */
    public static final String PREFIXO_CODIGO = "CLI-";

    private String codigo;
    /** Endereço do cliente (composição: o endereço não existe sem o cliente). */
    private Endereco endereco = new Endereco();
    private Setor setor;
    private LocalDate dataCadastro;
    private String observacoes;

    /**
     * Gera o código do cliente a partir do seu identificador.
     *
     * @param id identificador gerado pelo banco
     * @return código no formato {@code CLI-000000}
     */
    public static String gerarCodigo(long id) {  // Roteiro Victor: chave legível CLI-000009 gerada a partir do id técnico.
        return String.format("%s%06d", PREFIXO_CODIGO, id);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco == null ? new Endereco() : endereco;
    }

    public Setor getSetor() {
        return setor;
    }

    public void setSetor(Setor setor) {
        this.setor = setor;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    @Override
    public String getDescricaoResumida() {
        return codigo == null ? getNome() : codigo + " - " + getNome();
    }
}
