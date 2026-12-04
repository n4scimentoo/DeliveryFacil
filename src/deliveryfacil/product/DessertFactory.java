package deliveryfacil.product;

import java.math.BigDecimal;

import deliveryfacil.util.SequenciaId;

/** [FACTORY METHOD] Concrete Creator: fabrica {@link Sobremesa}. O detalhe é a porção. */
public class DessertFactory extends ProductFactory {

    public DessertFactory(SequenciaId sequencia) {
        super(sequencia);
    }

    @Override
    public CategoriaProduto getCategoria() {
        return CategoriaProduto.SOBREMESA;
    }

    @Override
    protected Produto instanciar(int id, String nome, BigDecimal preco, String detalhe) {
        return new Sobremesa(id, nome, preco, detalhe);
    }
}
