package deliveryfacil.exception;

/** Lançada pelo Proxy de proteção quando o perfil do usuário não permite a operação. */
public class AccessDeniedException extends DeliveryException {

    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String mensagem) {
        super(mensagem);
    }
}
