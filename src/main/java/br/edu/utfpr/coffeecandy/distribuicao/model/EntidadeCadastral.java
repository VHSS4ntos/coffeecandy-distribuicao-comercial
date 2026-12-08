package br.edu.utfpr.coffeecandy.distribuicao.model;

/**
 * Superclasse abstrata dos cadastros básicos do sistema (setor, representante,
 * cliente, fornecedor e produto).
 *
 * <p>Acrescenta o indicador {@code ativo}: cadastros que já foram usados em
 * pedidos não são excluídos fisicamente, apenas inativados, para preservar o
 * histórico comercial.</p>
 *
 * @author Equipe CoffeeCandy
 */
public abstract class EntidadeCadastral extends Entidade {

    /** Indica se o cadastro está ativo, ou seja, se pode ser usado em novos pedidos. */
    private boolean ativo = true;

    /**
     * Indica se o cadastro está ativo.
     *
     * @return {@code true} se ativo
     */
    public boolean isAtivo() {
        return ativo;
    }

    /**
     * Ativa ou inativa o cadastro.
     *
     * @param ativo novo estado
     */
    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    /**
     * Retorna uma descrição curta e legível do cadastro, usada em mensagens ao usuário.
     *
     * @return descrição do cadastro
     */
    public abstract String getDescricaoResumida();

    @Override
    public String toString() {
        return getDescricaoResumida();
    }
}
