package deliveryfacil.facade;

/** Pedido de um item feito pela tela: código do produto e quantidade. Imutável. */
public final class ItemSolicitado {

    private final int idProduto;
    private final int quantidade;

    public ItemSolicitado(int idProduto, int quantidade) {
        this.idProduto = idProduto;
        this.quantidade = quantidade;
    }

    public int getIdProduto() {
        return idProduto;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
