package deliveryfacil.util;

/**
 * Gerador sequencial de identificadores (1, 2, 3...).
 *
 * <p>É uma instância comum (não estática): cada sistema montado tem as suas
 * próprias sequências, o que mantém a demonstração independente do uso manual.</p>
 */
public class SequenciaId {

    private int ultimo;

    /** Começa em 0: o primeiro identificador gerado será 1. */
    public SequenciaId() {
        this(0);
    }

    /** Sobrecarga do construtor: permite começar a partir de outro valor. */
    public SequenciaId(int ultimoUsado) {
        this.ultimo = ultimoUsado;
    }

    public synchronized int proximo() {
        ultimo++;
        return ultimo;
    }
}
