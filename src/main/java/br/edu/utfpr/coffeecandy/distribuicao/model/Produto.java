package br.edu.utfpr.coffeecandy.distribuicao.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Produto oferecido por um {@link Fornecedor} e vendido pelos representantes.
 *
 * @author Equipe CoffeeCandy
 */
public class Produto extends EntidadeCadastral {

    private String codigo;
    private String descricao;
    /** Preço de tabela atual. Ao entrar em um pedido, ele é copiado para o item. */
    private BigDecimal precoUnitario;
    private Fornecedor fornecedor;
    private LocalDate dataCadastro;
    private String observacoes;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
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
        return codigo + " - " + descricao;
    }
}
