package deliveryfacil.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Visão SOMENTE LEITURA de um pedido.
 *
 * <p>Tudo o que sai da fachada (e que passa pelo Proxy) é devolvido com este tipo. Assim,
 * quem consulta um pedido não tem como chamar {@code avancarStatus()} ou {@code cancelar()}
 * por fora do Proxy: essas operações existem só na classe {@link Pedido}.</p>
 */
public interface OrderView {

    int getId();

    String getCliente();

    String getEndereco();

    StatusPedido getStatus();

    List<ItemPedido> getItens();

    /** Soma das quantidades de todos os itens. */
    int getQuantidadeTotalItens();

    /** Soma dos itens, sem taxa e sem desconto. */
    BigDecimal getSubtotal();

    BigDecimal getTaxaEntrega();

    /** Subtotal + taxa de entrega, antes de qualquer desconto. */
    BigDecimal getTotalBruto();

    BigDecimal getDesconto();

    /** Valor efetivamente cobrado (já com desconto). */
    BigDecimal getTotalPago();

    BigDecimal getTroco();

    /** Nome da forma de pagamento usada (PIX, Cartão ou Dinheiro). */
    String getFormaPagamento();

    /** Tempo estimado de preparo em minutos (itens são preparados em paralelo: vale o mais demorado). */
    int getTempoPreparoEstimado();

    /** Uma linha: número, cliente, status, total e forma de pagamento. */
    String resumo();

    /** Texto completo do pedido, estilo recibo. */
    String detalhar();
}
