package deliveryfacil.product;

import java.math.BigDecimal;

import deliveryfacil.util.SequenciaId;

/** [FACTORY METHOD] Concrete Creator: fabrica {@link Lanche}. O detalhe são os ingredientes. */
public class SnackFactory extends ProductFactory {

    public SnackFactory(SequenciaId sequencia) {
        super(sequencia);
    }

    @Override
    public CategoriaProduto getCategoria() {
        return CategoriaProduto.LANCHE;
    }

    @Override
    protected Produto instanciar(int id, String nome, BigDecimal preco, String detalhe) {
        return new Lanche(id, nome, preco, detalhe);
    }
}
