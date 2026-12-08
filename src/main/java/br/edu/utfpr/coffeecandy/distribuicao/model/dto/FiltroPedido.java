package br.edu.utfpr.coffeecandy.distribuicao.model.dto;

import br.edu.utfpr.coffeecandy.distribuicao.model.Cliente;
import br.edu.utfpr.coffeecandy.distribuicao.model.Fornecedor;
import br.edu.utfpr.coffeecandy.distribuicao.model.Representante;
import br.edu.utfpr.coffeecandy.distribuicao.model.Setor;
import br.edu.utfpr.coffeecandy.distribuicao.model.StatusPedido;

import java.time.LocalDate;

/**
 * Critérios da consulta de pedidos. Todos os campos são opcionais: um campo
 * {@code null} significa "sem filtro" para aquele critério.
 *
 * <p>O período (data inicial/final) é aplicado sobre a <b>data do pedido</b>.
 * O filtro por fornecedor retorna os pedidos que tenham ao menos um item
 * daquele fornecedor.</p>
 *
 * @author Equipe CoffeeCandy
 */
public class FiltroPedido {

    private LocalDate dataInicial;
    private LocalDate dataFinal;
    private Fornecedor fornecedor;
    private Representante representante;
    private Cliente cliente;
    private Setor setor;
    private StatusPedido status;

    public LocalDate getDataInicial() {
        return dataInicial;
    }

    public void setDataInicial(LocalDate dataInicial) {
        this.dataInicial = dataInicial;
    }

    public LocalDate getDataFinal() {
        return dataFinal;
    }

    public void setDataFinal(LocalDate dataFinal) {
        this.dataFinal = dataFinal;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public Representante getRepresentante() {
        return representante;
    }

    public void setRepresentante(Representante representante) {
        this.representante = representante;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Setor getSetor() {
        return setor;
    }

    public void setSetor(Setor setor) {
        this.setor = setor;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }
}
