package deliveryfacil.product;

import java.math.BigDecimal;

/** Sobremesa: já vem pronta da geladeira, só precisa ser porcionada. */
public class Sobremesa extends Produto {

    private final String porcao;

    // package-private: só a DessertFactory cria sobremesas
    Sobremesa(int id, String nome, BigDecimal preco, String porcao) {
        super(id, nome, preco);
        this.porcao = porcao;
    }

    public String getPorcao() {
        return porcao;
    }

    @Override
    public CategoriaProduto getCategoria() {
        return CategoriaProduto.SOBREMESA;
    }

    @Override
    public String getDescricaoDetalhada() {
        return "Porção: " + porcao;
    }

    @Override
    public int getTempoPreparoMinutos() {
        return 5;
    }
}
