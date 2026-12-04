package deliveryfacil.product;

/**
 * Categorias vendidas pela lanchonete.
 *
 * <p>Cada categoria sabe o rótulo do seu campo específico ("Ingredientes", "Volume..."),
 * então a interface pode pedir o dado certo sem usar {@code if}/{@code switch}.</p>
 */
public enum CategoriaProduto {

    LANCHE("Lanche", "Ingredientes"),
    BEBIDA("Bebida", "Volume em ml (ex.: 350)"),
    SOBREMESA("Sobremesa", "Porção (ex.: fatia, pote 150g)");

    private final String rotulo;
    private final String rotuloDetalhe;

    CategoriaProduto(String rotulo, String rotuloDetalhe) {
        this.rotulo = rotulo;
        this.rotuloDetalhe = rotuloDetalhe;
    }

    public String getRotulo() {
        return rotulo;
    }

    /** Texto usado para pedir o campo específico da categoria ao cadastrar um produto. */
    public String getRotuloDetalhe() {
        return rotuloDetalhe;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
