package deliveryfacil.payment;

import java.math.BigDecimal;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.util.Moeda;

/**
 * [STRATEGY] Concrete Strategy: dinheiro.
 *
 * <p>O valor entregue precisa cobrir o total; o troco é calculado pela estratégia.
 * Não há desconto.</p>
 */
public class CashPayment implements PaymentStrategy {

    private final BigDecimal valorEntregue;

    public CashPayment(BigDecimal valorEntregue) {
        this.valorEntregue = valorEntregue;
    }

    @Override
    public String getNome() {
        return "Dinheiro";
    }

    @Override
    public ResultadoPagamento processar(BigDecimal totalBruto) {
        if (valorEntregue == null || valorEntregue.compareTo(totalBruto) < 0) {
            BigDecimal entregue = valorEntregue == null ? BigDecimal.ZERO : valorEntregue;
            String motivo = "Valor entregue (" + Moeda.formatar(entregue) + ") não cobre o total de "
                    + Moeda.formatar(totalBruto) + ": faltam " + Moeda.formatar(totalBruto.subtract(entregue)) + ".";
            AuditLog.getInstancia().registrar("Pagamento", "Dinheiro recusado: " + motivo);
            return ResultadoPagamento.recusado(getNome(), motivo);
        }

        BigDecimal troco = valorEntregue.subtract(totalBruto);
        AuditLog.getInstancia().registrar("Pagamento",
                "Dinheiro aprovado: " + Moeda.formatar(totalBruto) + " (troco " + Moeda.formatar(troco) + ")");
        return ResultadoPagamento.aprovado(getNome(),
                "Pagamento em dinheiro confirmado. Troco: " + Moeda.formatar(troco) + ".",
                totalBruto, BigDecimal.ZERO, troco);
    }
}
