package deliveryfacil.payment;

import java.math.BigDecimal;

/**
 * ============================================================
 *  PADRÃO: STRATEGY  (comportamental)
 * ============================================================
 * ONDE: cobrança do pedido (PIX, cartão, dinheiro).
 *
 * POR QUÊ: cada forma de pagamento tem regras diferentes (desconto, validação do
 *       cartão, troco). Sem o padrão, o código de cobrança seria um {@code if/else}
 *       gigante que cresceria a cada nova forma de pagar. Com ele, cada regra fica
 *       isolada em uma classe e o pedido é cobrado do mesmo jeito, qualquer que seja
 *       a forma escolhida.
 *
 * PAPÉIS:
 *   Strategy          -> PaymentStrategy (esta interface)
 *   Concrete Strategy -> PixPayment, CardPayment, CashPayment
 *   Context           -> DeliveryFacade (recebe a estratégia e chama {@link #processar})
 *
 * Nova forma de pagamento = nova classe que implementa esta interface.
 */
public interface PaymentStrategy {

    /** Nome exibido ao cliente (ex.: "PIX"). */
    String getNome();

    /**
     * Calcula o valor final (aplicando descontos, se houver) e tenta cobrar.
     *
     * @param totalBruto soma dos itens mais a taxa de entrega, sem desconto
     * @return resultado aprovado ou recusado; nunca {@code null}
     */
    ResultadoPagamento processar(BigDecimal totalBruto);
}
