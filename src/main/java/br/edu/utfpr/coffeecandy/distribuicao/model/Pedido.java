package br.edu.utfpr.coffeecandy.distribuicao.model;

import br.edu.utfpr.coffeecandy.distribuicao.exception.NegocioException;
import br.edu.utfpr.coffeecandy.distribuicao.exception.ValidacaoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Pedido de venda lançado por um {@link Representante} para um {@link Cliente}.
 *
 * <p>É composto por um ou mais {@link ItemPedido}, que podem ser de fornecedores
 * diferentes. O <b>valor total não é armazenado</b>: ele é sempre calculado a
 * partir dos itens.</p>
 *
 * <p>Regras garantidas por esta classe:</p>
 * <ul>
 *   <li>itens só podem ser incluídos ou removidos com o pedido {@link StatusPedido#ABERTO};</li>
 *   <li>a quantidade deve ser positiva e o desconto deve ficar entre 0% e 99,99%;</li>
 *   <li>repetir um produto soma a quantidade ao item já existente;</li>
 *   <li>o faturamento exige ao menos um item e uma data válida.</li>
 * </ul>
 *
 * @author Equipe CoffeeCandy
 */
public class Pedido extends Entidade {

    private static final BigDecimal DESCONTO_MAXIMO = new BigDecimal("99.99");
    private static final BigDecimal CEM = new BigDecimal("100");

    private Cliente cliente;
    private Representante representante;
    private LocalDate dataPedido;
    private LocalDate dataFaturamento;
    private StatusPedido status;
    private String observacoes;
    /**
     * Percentual de comissão congelado no momento do faturamento. Fica nulo
     * enquanto o pedido não é faturado e é a fonte usada nos relatórios, para
     * que alterações futuras no cadastro do representante não alterem o passado.
     */
    private BigDecimal percentualComissao;
    /** Itens do pedido (composição: os itens não existem sem o pedido). */
    private final List<ItemPedido> itens = new ArrayList<>();  // Roteiro Marco: composição — os itens não existem sem o pedido.

    /** Cria um novo pedido em aberto, datado de hoje. */
    public Pedido() {
        this.dataPedido = LocalDate.now();
        this.status = StatusPedido.ABERTO;
    }

    /**
     * Reconstrói um pedido existente com os dados gravados no banco.
     * Usado pela camada DAO; não aplica as regras de alteração.
     *
     * @param id              número do pedido
     * @param cliente         cliente comprador
     * @param representante   representante que realizou a venda
     * @param dataPedido      data de emissão
     * @param dataFaturamento data de faturamento (pode ser {@code null})
     * @param status          situação atual
     * @param observacoes     observações livres
     * @param itens           itens do pedido
     */
    public Pedido(Long id, Cliente cliente, Representante representante, LocalDate dataPedido,
                  LocalDate dataFaturamento, StatusPedido status, String observacoes,
                  List<ItemPedido> itens) {
        this(id, cliente, representante, dataPedido, dataFaturamento, status, observacoes, null, itens);
    }

    /**
     * Reconstrói um pedido existente incluindo o percentual de comissão
     * registrado no faturamento.
     *
     * @param id                 número do pedido
     * @param cliente            cliente comprador
     * @param representante      representante que realizou a venda
     * @param dataPedido         data de emissão
     * @param dataFaturamento    data de faturamento (pode ser {@code null})
     * @param status             situação atual
     * @param observacoes        observações livres
     * @param percentualComissao percentual congelado no faturamento (pode ser {@code null})
     * @param itens              itens do pedido
     */
    public Pedido(Long id, Cliente cliente, Representante representante, LocalDate dataPedido,
                  LocalDate dataFaturamento, StatusPedido status, String observacoes,
                  BigDecimal percentualComissao, List<ItemPedido> itens) {
        setId(id);
        this.cliente = cliente;
        this.representante = representante;
        this.dataPedido = dataPedido;
        this.dataFaturamento = dataFaturamento;
        this.status = status;
        this.observacoes = observacoes;
        this.percentualComissao = percentualComissao;
        if (itens != null) {
            this.itens.addAll(itens);
        }
    }

    // ------------------------------------------------------------------ itens

    /**
     * Adiciona um produto ao pedido. Se o produto já estiver no pedido, a
     * quantidade é somada ao item existente.
     *
     * @param produto            produto a vender
     * @param quantidade         quantidade (maior que zero)
     * @param percentualDesconto desconto em % (0 a 99,99); {@code null} equivale a zero
     * @return o item criado ou atualizado
     * @throws NegocioException se o pedido não estiver aberto ou os dados forem inválidos
     */
    public ItemPedido adicionarItem(Produto produto, int quantidade, BigDecimal percentualDesconto)  // Roteiro Breno: repetir o mesmo produto soma a quantidade (regra do domínio).
            throws NegocioException {
        verificarAlteracaoPermitida();
        if (produto == null) {
            throw new ValidacaoException("produto", "Selecione um produto.");
        }
        if (!produto.isAtivo()) {
            throw new NegocioException("O produto \"" + produto.getDescricao() + "\" está inativo.");
        }
        if (produto.getPrecoUnitario() == null || produto.getPrecoUnitario().signum() <= 0) {
            throw new NegocioException("O produto \"" + produto.getDescricao() + "\" não possui preço válido.");
        }
        if (quantidade <= 0) {
            throw new ValidacaoException("quantidade", "A quantidade deve ser maior que zero.");
        }
        BigDecimal desconto = percentualDesconto == null ? BigDecimal.ZERO : percentualDesconto;
        if (desconto.signum() < 0 || desconto.compareTo(DESCONTO_MAXIMO) > 0) {  // Roteiro Breno: desconto limitado a 99,99% no domínio, não só na tela.
            throw new ValidacaoException("desconto", "O desconto deve estar entre 0% e 99,99%.");
        }

        for (ItemPedido existente : itens) {
            if (existente.getProduto().equals(produto)) {
                existente.somarQuantidade(quantidade);
                return existente;
            }
        }
        ItemPedido novo = new ItemPedido(produto, quantidade, desconto);
        itens.add(novo);
        return novo;
    }

    /**
     * Remove um item do pedido.
     *
     * @param item item a remover
     * @throws NegocioException se o pedido não estiver aberto
     */
    public void removerItem(ItemPedido item) throws NegocioException {
        verificarAlteracaoPermitida();
        itens.remove(item);
    }

    /**
     * Retorna os itens do pedido em uma lista somente leitura.
     * Para alterar os itens, use {@link #adicionarItem} e {@link #removerItem}.
     *
     * @return lista imutável de itens
     */
    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);  // Roteiro Marco: lista somente leitura (Collections.unmodifiableList).
    }

    /**
     * Retorna os fornecedores envolvidos no pedido, sem repetição.
     *
     * @return conjunto de fornecedores, na ordem dos itens
     */
    public Set<Fornecedor> getFornecedores() {
        Set<Fornecedor> fornecedores = new LinkedHashSet<>();
        for (ItemPedido item : itens) {
            fornecedores.add(item.getFornecedor());
        }
        return fornecedores;
    }

    // ---------------------------------------------------------------- cálculos

    /**
     * Calcula o valor bruto do pedido (soma dos itens sem desconto).
     *
     * @return valor bruto
     */
    public BigDecimal calcularTotalBruto() {
        return itens.stream().map(ItemPedido::calcularValorBruto)
                .reduce(zero(), BigDecimal::add);
    }

    /**
     * Calcula o total de descontos concedidos.
     *
     * @return soma dos descontos dos itens
     */
    public BigDecimal calcularTotalDescontos() {
        return itens.stream().map(ItemPedido::calcularValorDesconto)
                .reduce(zero(), BigDecimal::add);
    }

    /**
     * Calcula o valor total do pedido, que é a soma dos subtotais dos itens.
     *
     * @return valor total líquido
     */
    public BigDecimal calcularTotal() {
        return itens.stream().map(ItemPedido::calcularSubtotal)
                .reduce(zero(), BigDecimal::add);
    }

    /**
     * Calcula a comissão do representante sobre o total do pedido.
     *
     * <p>Para pedidos faturados usa o percentual registrado no momento do
     * faturamento. Se o pedido ainda não foi faturado, usa o percentual atual
     * do representante (apenas para exibição/previsão).</p>
     *
     * @return valor da comissão, ou zero se não houver representante
     */
    public BigDecimal calcularComissao() {  // Roteiro Marco: usa o percentual congelado; sem snapshot, consultaria o cadastro atual.
        if (representante == null) {
            return zero();
        }
        BigDecimal percentual = percentualComissao != null
                ? percentualComissao
                : representante.getPercentualComissao();
        if (percentual == null) {
            return zero();
        }
        return calcularTotal().multiply(percentual)
                .divide(CEM, ItemPedido.ESCALA_MOEDA, RoundingMode.HALF_UP);
    }

    private static BigDecimal zero() {
        return BigDecimal.ZERO.setScale(ItemPedido.ESCALA_MOEDA, RoundingMode.HALF_UP);
    }

    // ---------------------------------------------------------------- status

    /**
     * Fatura o pedido, mudando o status para {@link StatusPedido#FATURADO}.
     *
     * @param data data do faturamento (não pode ser anterior à data do pedido nem futura)
     * @throws NegocioException se o pedido não puder ser faturado
     */
    public void faturar(LocalDate data) throws NegocioException {  // Roteiro Marco: faturar() grava data/status e o snapshot da comissão.
        if (!status.podeMudarPara(StatusPedido.FATURADO)) {
            throw new NegocioException("Somente pedidos em aberto podem ser faturados. Status atual: "
                    + status.getDescricao() + ".");
        }
        if (itens.isEmpty()) {
            throw new NegocioException("Não é possível faturar um pedido sem itens.");
        }
        if (data == null) {
            throw new ValidacaoException("dataFaturamento", "Informe a data de faturamento.");
        }
        if (dataPedido != null && data.isBefore(dataPedido)) {
            throw new ValidacaoException("dataFaturamento",
                    "A data de faturamento não pode ser anterior à data do pedido.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new ValidacaoException("dataFaturamento", "A data de faturamento não pode ser futura.");
        }
        this.dataFaturamento = data;
        this.status = StatusPedido.FATURADO;
        this.percentualComissao = representante != null  // Roteiro Marco: snapshot — percentual vigente gravado no pedido no faturamento.
                ? representante.getPercentualComissao()
                : null;
    }

    /**
     * Cancela o pedido, mudando o status para {@link StatusPedido#CANCELADO}.
     *
     * @throws NegocioException se o pedido não estiver em aberto
     */
    public void cancelar() throws NegocioException {
        if (!status.podeMudarPara(StatusPedido.CANCELADO)) {
            throw new NegocioException("Somente pedidos em aberto podem ser cancelados. Status atual: "
                    + status.getDescricao() + ".");
        }
        this.status = StatusPedido.CANCELADO;
    }

    /**
     * Indica se o pedido ainda pode ser alterado.
     *
     * @return {@code true} se o status for {@link StatusPedido#ABERTO}
     */
    public boolean isAlteravel() {
        return status.permiteAlteracao();
    }

    private void verificarAlteracaoPermitida() throws NegocioException {
        if (!isAlteravel()) {
            throw new NegocioException("O pedido está " + status.getDescricao().toLowerCase()
                    + " e não pode mais ser alterado.");
        }
    }

    // ------------------------------------------------------- getters/setters

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Representante getRepresentante() {
        return representante;
    }

    public void setRepresentante(Representante representante) {
        this.representante = representante;
    }

    public LocalDate getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido;
    }

    public LocalDate getDataFaturamento() {
        return dataFaturamento;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    /**
     * Retorna o percentual de comissão registrado no faturamento.
     *
     * @return percentual congelado, ou {@code null} se o pedido não foi faturado
     */
    public BigDecimal getPercentualComissao() {
        return percentualComissao;
    }

    @Override
    public String toString() {
        return isNova() ? "Novo pedido" : "Pedido nº " + getId();
    }
}
