package deliveryfacil.domain;

/**
 * Etapas da vida de um pedido: Recebido, Em preparo, Pronto, Saiu para entrega e Entregue
 * (ou Cancelado, que só é possível enquanto está Recebido ou Em preparo).
 *
 * <p>O enum carrega as próprias regras (se pode cancelar, qual é o próximo passo,
 * mensagem ao cliente), então ninguém precisa de {@code switch} para isso.</p>
 */
public enum StatusPedido {

    RECEBIDO("Recebido", true, "recebemos o seu pedido e o pagamento foi confirmado."),
    EM_PREPARO("Em preparo", true, "a cozinha começou a preparar o seu pedido."),
    PRONTO("Pronto", false, "o seu pedido está pronto e aguarda o entregador."),
    SAIU_PARA_ENTREGA("Saiu para entrega", false, "o entregador saiu com o seu pedido. Já está a caminho!"),
    ENTREGUE("Entregue", false, "pedido entregue. Bom apetite!"),
    CANCELADO("Cancelado", false, "o pedido foi cancelado e o valor será estornado.");

    private final String rotulo;
    private final boolean cancelavel;
    private final String mensagemCliente;

    StatusPedido(String rotulo, boolean cancelavel, String mensagemCliente) {
        this.rotulo = rotulo;
        this.cancelavel = cancelavel;
        this.mensagemCliente = mensagemCliente;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getMensagemCliente() {
        return mensagemCliente;
    }

    /** Só dá para cancelar enquanto o pedido está Recebido ou Em preparo. */
    public boolean podeCancelar() {
        return cancelavel;
    }

    /** Entregue e Cancelado encerram o pedido: não há próxima etapa. */
    public boolean isFinal() {
        return this == ENTREGUE || this == CANCELADO;
    }

    /** Próxima etapa do fluxo normal (Recebido -> Em preparo -> Pronto -> Saiu para entrega -> Entregue). */
    public StatusPedido proximo() {
        if (isFinal()) {
            throw new IllegalStateException("O status " + rotulo + " é final.");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
