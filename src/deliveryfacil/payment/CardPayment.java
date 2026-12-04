package deliveryfacil.payment;

import java.math.BigDecimal;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.util.Moeda;

/**
 * [STRATEGY] Concrete Strategy: cartão.
 *
 * <p>Regras: o número precisa ter 16 dígitos; cartões terminados em 0000 são
 * recusados (simula a negativa da operadora). Não há desconto.</p>
 */
public class CardPayment implements PaymentStrategy {

    private static final int TAMANHO_NUMERO = 16;
    private static final String FINAL_RECUSADO = "0000";

    private final String numero;

    public CardPayment(String numeroDigitado) {
        // guarda só os dígitos (aceita espaços e hífens na digitação)
        this.numero = numeroDigitado == null ? "" : numeroDigitado.replaceAll("\\D", "");
    }

    @Override
    public String getNome() {
        return "Cartão";
    }

    @Override
    public ResultadoPagamento processar(BigDecimal totalBruto) {
        if (numero.length() != TAMANHO_NUMERO) {
            return recusar("Cartão inválido: são necessários " + TAMANHO_NUMERO + " dígitos (informados: "
                    + numero.length() + ").");
        }
        if (numero.endsWith(FINAL_RECUSADO)) {
            return recusar("Pagamento recusado pela operadora (cartão final " + FINAL_RECUSADO + ").");
        }

        AuditLog.getInstancia().registrar("Pagamento",
                "Cartão final " + ultimosDigitos() + " aprovado: " + Moeda.formatar(totalBruto));
        return ResultadoPagamento.aprovado(getNome(),
                "Pagamento aprovado no cartão final " + ultimosDigitos() + ".",
                totalBruto, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    private ResultadoPagamento recusar(String motivo) {
        AuditLog.getInstancia().registrar("Pagamento", "Cartão recusado: " + motivo);
        return ResultadoPagamento.recusado(getNome(), motivo);
    }

    /** Nunca expõe o número completo, nem na tela nem no log. */
    private String ultimosDigitos() {
        return numero.substring(numero.length() - 4);
    }
}
