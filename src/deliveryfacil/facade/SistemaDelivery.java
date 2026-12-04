package deliveryfacil.facade;

import java.math.BigDecimal;
import java.util.List;

import deliveryfacil.audit.AuditRecord;
import deliveryfacil.domain.OrderView;
import deliveryfacil.payment.PaymentStrategy;
import deliveryfacil.product.CategoriaProduto;
import deliveryfacil.product.Produto;

/**
 * Interface única do sistema: tudo o que a tela pode pedir ao DeliveryFácil.
 *
 * <p>É o contrato compartilhado por dois padrões estruturais:</p>
 * <ul>
 *   <li>{@link DeliveryFacade} (Facade) implementa as operações de verdade;</li>
 *   <li>{@code DeliveryProxy} (Proxy) implementa o mesmo contrato, confere a permissão e só
 *       então repassa a chamada.</li>
 * </ul>
 * <p>Como os dois têm a mesma interface, a tela não sabe (nem precisa saber) com qual está falando.
 * Essa é a forma do Proxy: Subject = esta interface, RealSubject = Facade, Proxy = DeliveryProxy.</p>
 */
public interface SistemaDelivery {

    /** Lista os produtos com a quantidade disponível em estoque. */
    List<ItemCardapio> verCardapio();

    /** Faz um pedido completo: valida, reserva estoque, cobra, registra e avisa os interessados. */
    OrderView fazerPedido(String cliente, String endereco, List<ItemSolicitado> itens,
                               PaymentStrategy pagamento);

    OrderView consultarPedido(int idPedido);

    List<OrderView> listarPedidosDoCliente(String cliente);

    List<OrderView> listarTodosOsPedidos();

    /** Cancela (só em Recebido ou Em preparo) e devolve o estoque. */
    OrderView cancelarPedido(int idPedido);

    /** Leva o pedido para a próxima etapa do fluxo. */
    OrderView avancarStatus(int idPedido);

    Produto cadastrarProduto(CategoriaProduto categoria, String nome, BigDecimal preco, String detalhe,
                             int estoqueInicial);

    void reabastecerEstoque(int idProduto, int quantidade);

    String gerarRelatorioVendas();

    List<AuditRecord> consultarLogAuditoria();
}
