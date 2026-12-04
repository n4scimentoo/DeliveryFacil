package deliveryfacil.product;

import java.math.BigDecimal;

/** Lanche: preparado na chapa, é o item que mais demora na cozinha. */
public class Lanche extends Produto {

    private final String ingredientes;

    // package-private: só a SnackFactory cria lanches
    Lanche(int id, String nome, BigDecimal preco, String ingredientes) {
        super(id, nome, preco);
        this.ingredientes = ingredientes;
    }

    public String getIngredientes() {
        return ingredientes;
    }

    @Override
    public CategoriaProduto getCategoria() {
        return CategoriaProduto.LANCHE;
    }

    @Override
    public String getDescricaoDetalhada() {
        return "Ingredientes: " + ingredientes;
    }

    @Override
    public int getTempoPreparoMinutos() {
        return 15;
    }
}
