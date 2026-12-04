package deliveryfacil.domain;

/**
 * ============================================================
 *  PADRÃO: OBSERVER  (comportamental)
 * ============================================================
 * ONDE: avisos a cada mudança de status do pedido.
 *
 * POR QUÊ: cliente, cozinha, entregas e relatório precisam saber quando o status
 *       muda, mas o {@link Pedido} não deve conhecer cada um deles (isso o prenderia
 *       a todos e exigiria alterá-lo a cada novo interessado). Com o Observer, o
 *       pedido só conhece esta interface e avisa quem estiver inscrito.
 *
 * PAPÉIS:
 *   Subject           -> Pedido (guarda a lista de observadores e os avisa)
 *   Observer          -> OrderObserver (esta interface)
 *   Concrete Observer -> CustomerObserver, KitchenObserver, DeliveryObserver, SalesReport
 *
 * Quem recebe o aviso enxerga o pedido só como {@link OrderView} (somente leitura).
 */
public interface OrderObserver {

    /**
     * Chamado sempre que o status do pedido muda.
     *
     * @param pedido         pedido que mudou (visão somente leitura)
     * @param statusAnterior status antes da mudança; {@code null} quando o pedido acabou de ser recebido
     */
    void atualizar(OrderView pedido, StatusPedido statusAnterior);
}
