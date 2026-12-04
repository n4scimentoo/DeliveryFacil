package deliveryfacil.observer;

import java.io.PrintStream;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.domain.ItemPedido;
import deliveryfacil.domain.OrderView;
import deliveryfacil.domain.OrderObserver;
import deliveryfacil.domain.StatusPedido;

/**
 * [OBSERVER] Concrete Observer: a cozinha só se importa com três momentos:
 * pedido novo na fila, início do preparo (imprime a comanda) e cancelamento.
 */
public class KitchenObserver implements OrderObserver {

    private final PrintStream saida;

    public KitchenObserver(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void atualizar(OrderView pedido, StatusPedido statusAnterior) {
        String evento;
        switch (pedido.getStatus()) {
            case RECEBIDO:
                evento = "Pedido #" + pedido.getId() + " entrou na fila (" + pedido.getQuantidadeTotalItens() + " item(ns)).";
                saida.println("   [COZINHA]  " + evento);
                break;
            case EM_PREPARO:
                evento = "Preparando o pedido #" + pedido.getId() + ". Tempo estimado: "
                        + pedido.getTempoPreparoEstimado() + " min.";
                saida.println("   [COZINHA]  " + evento);
                for (ItemPedido item : pedido.getItens()) {
                    saida.println("              - " + item.getQuantidade() + "x " + item.getProduto().getNome()
                            + " (" + item.getProduto().getDescricaoDetalhada() + ")");
                }
                break;
            case CANCELADO:
                evento = "Pedido #" + pedido.getId() + " cancelado: interromper o preparo.";
                saida.println("   [COZINHA]  " + evento);
                break;
            default:
                return; // nas demais etapas a cozinha não tem nada a fazer
        }
        AuditLog.getInstancia().registrar("Cozinha", evento);
    }
}
