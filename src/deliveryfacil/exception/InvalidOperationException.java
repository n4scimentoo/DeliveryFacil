package deliveryfacil.exception;

/** Lançada quando a operação não é permitida no estado atual (ex.: cancelar pedido já pronto). */
public class InvalidOperationException extends DeliveryException {

    private static final long serialVersionUID = 1L;

    public InvalidOperationException(String mensagem) {
        super(mensagem);
    }
}
