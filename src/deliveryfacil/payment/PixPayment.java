package deliveryfacil.payment;

import java.math.BigDecimal;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.util.Moeda;

/** [STRATEGY] Concrete Strategy: PIX, com 5% de desconto sobre o total (itens + entrega). */
public class PixPayment implements PaymentStrategy {

    public static final BigDecimal PERCENTUAL_DESCONTO = new BigDecimal("0.05");

    @Override
    public String getNome() {
        return "PIX";
    }

    @Override
    public ResultadoPagamento processar(BigDecimal totalBruto) {
        BigDecimal desconto = Moeda.arredondar(totalBruto.multiply(PERCENTUAL_DESCONTO));
        BigDecimal valorCobrado = totalBruto.subtract(desconto);

        AuditLog.getInstancia().registrar("Pagamento",
                "PIX aprovado: " + Moeda.formatar(valorCobrado) + " (desconto de " + Moeda.formatar(desconto) + ")");
        return ResultadoPagamento.aprovado(getNome(),
                "Pagamento via PIX confirmado com 5% de desconto.", valorCobrado, desconto, BigDecimal.ZERO);
    }
}
