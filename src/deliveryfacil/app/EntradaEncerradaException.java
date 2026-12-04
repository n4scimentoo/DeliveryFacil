package deliveryfacil.app;

/** Lançada quando o teclado/entrada padrão é fechado (fim do arquivo, Ctrl+D/Ctrl+Z). */
public class EntradaEncerradaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EntradaEncerradaException() {
        super("Entrada encerrada.");
    }
}
