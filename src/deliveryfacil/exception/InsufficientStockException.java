package deliveryfacil.exception;

/** Lançada quando não há unidades suficientes de um produto para reservar. */
public class InsufficientStockException extends DeliveryException {

    private static final long serialVersionUID = 1L;

    public InsufficientStockException(String mensagem) {
        super(mensagem);
    }
}
