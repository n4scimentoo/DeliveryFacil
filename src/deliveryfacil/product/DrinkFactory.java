package deliveryfacil.product;

import java.math.BigDecimal;

import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.util.SequenciaId;

/** [FACTORY METHOD] Concrete Creator: fabrica {@link Bebida}. O detalhe é o volume em ml. */
public class DrinkFactory extends ProductFactory {

    public DrinkFactory(SequenciaId sequencia) {
        super(sequencia);
    }

    @Override
    public CategoriaProduto getCategoria() {
        return CategoriaProduto.BEBIDA;
    }

    @Override
    protected Produto instanciar(int id, String nome, BigDecimal preco, String detalhe) {
        return new Bebida(id, nome, preco, converterVolume(detalhe));
    }

    /** Aceita "350", "350ml" ou "350 ml". */
    private int converterVolume(String detalhe) {
        String numero = detalhe.toLowerCase().replace("ml", "").trim();
        try {
            int volume = Integer.parseInt(numero);
            if (volume <= 0) {
                throw new InvalidDataException("O volume da bebida deve ser maior que zero.");
            }
            return volume;
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Volume inválido: \"" + detalhe + "\". Informe um número em ml.");
        }
    }
}
