package deliveryfacil.observer;

import java.io.PrintStream;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.domain.OrderView;
import deliveryfacil.domain.OrderObserver;
import deliveryfacil.domain.StatusPedido;

/** [OBSERVER] Concrete Observer: o setor de entregas age quando o pedido fica pronto, sai e é entregue. */
public class DeliveryObserver implements OrderObserver {

    private final PrintStream saida;

    public DeliveryObserver(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void atualizar(OrderView pedido, StatusPedido statusAnterior) {
        String evento;
        switch (pedido.getStatus()) {
            case PRONTO:
                evento = "Pedido #" + pedido.getId() + " pronto: acionar entregador. Destino: " + pedido.getEndereco();
                break;
            case SAIU_PARA_ENTREGA:
                evento = "Pedido #" + pedido.getId() + " em rota para " + pedido.getEndereco();
                break;
            case ENTREGUE:
                evento = "Pedido #" + pedido.getId() + " entregue em " + pedido.getEndereco() + ". Corrida encerrada.";
                break;
            default:
                return; // nas demais etapas o setor de entregas não participa
        }
        saida.println("   [ENTREGAS] " + evento);
        AuditLog.getInstancia().registrar("Entregas", evento);
    }
}
