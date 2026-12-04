package deliveryfacil.domain;

import java.math.BigDecimal;

import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.product.Produto;
import deliveryfacil.util.Moeda;

/** Uma linha do pedido: um produto e a quantidade pedida. Imutável. */
public final class ItemPedido {

    private final Produto produto;
    private final int quantidade;

    public ItemPedido(Produto produto, int quantidade) {
        if (produto == null) {
            throw new InvalidDataException("O item precisa de um produto.");
        }
        if (quantidade <= 0) {
            throw new InvalidDataException("A quantidade de \"" + produto.getNome() + "\" deve ser maior que zero.");
        }
        this.produto = produto;
        this.quantidade = quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    /** Information Expert: o item conhece preço e quantidade, então ele calcula o próprio subtotal. */
    public BigDecimal getSubtotal() {
        return produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
    }

    @Override
    public String toString() {
        return quantidade + "x " + produto.getNome() + " (" + Moeda.formatar(getSubtotal()) + ")";
    }
}
