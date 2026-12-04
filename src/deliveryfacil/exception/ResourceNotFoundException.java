package deliveryfacil.exception;

/** Lançada quando um produto ou pedido procurado não existe. */
public class ResourceNotFoundException extends DeliveryException {

    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }
}
