package deliveryfacil.product;

import java.math.BigDecimal;

/** Bebida: servida na hora, preparo quase imediato. */
public class Bebida extends Produto {

    private final int volumeMl;

    // package-private: só a DrinkFactory cria bebidas
    Bebida(int id, String nome, BigDecimal preco, int volumeMl) {
        super(id, nome, preco);
        this.volumeMl = volumeMl;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    @Override
    public CategoriaProduto getCategoria() {
        return CategoriaProduto.BEBIDA;
    }

    @Override
    public String getDescricaoDetalhada() {
        return "Volume: " + volumeMl + " ml";
    }

    @Override
    public int getTempoPreparoMinutos() {
        return 2;
    }
}
