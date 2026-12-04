package deliveryfacil.facade;

import deliveryfacil.product.Produto;

/** Linha do cardápio exibido ao usuário: o produto mais o saldo em estoque. Imutável. */
public final class ItemCardapio {

    private final Produto produto;
    private final int disponivel;

    public ItemCardapio(Produto produto, int disponivel) {
        this.produto = produto;
        this.disponivel = disponivel;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getDisponivel() {
        return disponivel;
    }
}
