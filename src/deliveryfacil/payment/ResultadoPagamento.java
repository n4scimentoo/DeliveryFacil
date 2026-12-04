package deliveryfacil.payment;

import java.math.BigDecimal;

/**
 * Resultado de uma tentativa de pagamento. Imutável.
 *
 * <p>Criado só pelos métodos estáticos {@link #aprovado} e {@link #recusado}, o que
 * evita objetos em estado inconsistente (ex.: recusado, mas com troco).</p>
 */
public final class ResultadoPagamento {

    private final boolean aprovado;
    private final String forma;
    private final String mensagem;
    private final BigDecimal valorCobrado;
    private final BigDecimal desconto;
    private final BigDecimal troco;

    private ResultadoPagamento(boolean aprovado, String forma, String mensagem,
                               BigDecimal valorCobrado, BigDecimal desconto, BigDecimal troco) {
        this.aprovado = aprovado;
        this.forma = forma;
        this.mensagem = mensagem;
        this.valorCobrado = valorCobrado;
        this.desconto = desconto;
        this.troco = troco;
    }

    public static ResultadoPagamento aprovado(String forma, String mensagem,
                                              BigDecimal valorCobrado, BigDecimal desconto, BigDecimal troco) {
        return new ResultadoPagamento(true, forma, mensagem, valorCobrado, desconto, troco);
    }

    public static ResultadoPagamento recusado(String forma, String mensagem) {
        return new ResultadoPagamento(false, forma, mensagem,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public boolean isAprovado() {
        return aprovado;
    }

    public String getForma() {
        return forma;
    }

    public String getMensagem() {
        return mensagem;
    }

    /** Valor efetivamente cobrado (já com desconto). */
    public BigDecimal getValorCobrado() {
        return valorCobrado;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public BigDecimal getTroco() {
        return troco;
    }

    @Override
    public String toString() {
        return (aprovado ? "APROVADO" : "RECUSADO") + " (" + forma + "): " + mensagem;
    }
}
