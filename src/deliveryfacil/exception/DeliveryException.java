package deliveryfacil.exception;

/**
 * Exceção-base de todas as regras de negócio do DeliveryFácil.
 *
 * <p>Usa herança: cada tipo de falha (acesso negado, estoque, pagamento...) é uma
 * subclasse, o que permite à interface tratar tudo com um único {@code catch}
 * ou diferenciar os casos quando precisar.</p>
 */
public class DeliveryException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DeliveryException(String mensagem) {
        super(mensagem);
    }
}
