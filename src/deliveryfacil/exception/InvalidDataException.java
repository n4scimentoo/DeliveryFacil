package deliveryfacil.exception;

/** Lançada quando um dado informado (nome, preço, quantidade...) é inválido. */
public class InvalidDataException extends DeliveryException {

    private static final long serialVersionUID = 1L;

    public InvalidDataException(String mensagem) {
        super(mensagem);
    }
}
