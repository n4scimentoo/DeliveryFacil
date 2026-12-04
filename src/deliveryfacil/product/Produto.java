package deliveryfacil.product;

import java.math.BigDecimal;

import deliveryfacil.util.Moeda;

/**
 * Produto do cardápio (classe abstrata = Product do Factory Method).
 *
 * <p>É imutável: todos os atributos são {@code final} e não há setters, então
 * pode ser compartilhado com segurança entre pedidos e telas.</p>
 *
 * <p>Os construtores das subclasses são <b>package-private</b>: só as fábricas
 * deste pacote conseguem criar produtos.</p>
 */
public abstract class Produto {

    private final int id;
    private final String nome;
    private final BigDecimal preco;

    protected Produto(int id, String nome, BigDecimal preco) {
        this.id = id;
        this.nome = nome;
        this.preco = Moeda.arredondar(preco);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    /** Cada subclasse informa a sua categoria. */
    public abstract CategoriaProduto getCategoria();

    /** Texto com o que é específico do tipo (ingredientes, volume, porção). */
    public abstract String getDescricaoDetalhada();

    /** Tempo de preparo em minutos; varia conforme o tipo de produto (polimorfismo). */
    public abstract int getTempoPreparoMinutos();

    @Override
    public String toString() {
        return String.format("#%d %s [%s] %s", id, nome, getCategoria().getRotulo(), Moeda.formatar(preco));
    }
}
