package deliveryfacil.observer;

import java.io.PrintStream;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.domain.OrderView;
import deliveryfacil.domain.OrderObserver;
import deliveryfacil.domain.StatusPedido;

/** [OBSERVER] Concrete Observer: avisa o cliente a CADA mudança de status. */
public class CustomerObserver implements OrderObserver {

    private final PrintStream saida;

    public CustomerObserver(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void atualizar(OrderView pedido, StatusPedido statusAnterior) {
        String mensagem = "Olá, " + pedido.getCliente() + "! Pedido #" + pedido.getId() + ": "
                + pedido.getStatus().getMensagemCliente();
        saida.println("   [CLIENTE]  " + mensagem);
        AuditLog.getInstancia().registrar("Aviso ao Cliente",
                "Pedido #" + pedido.getId() + " -> " + pedido.getStatus().getRotulo() + " (" + pedido.getCliente() + ")");
    }
}
