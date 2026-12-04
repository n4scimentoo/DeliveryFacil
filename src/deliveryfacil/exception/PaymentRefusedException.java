package deliveryfacil.exception;

/** Lançada quando a estratégia de pagamento não aprova a cobrança. */
public class PaymentRefusedException extends DeliveryException {

    private static final long serialVersionUID = 1L;

    public PaymentRefusedException(String mensagem) {
        super(mensagem);
    }
}
