package deliveryfacil.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import deliveryfacil.exception.ResourceNotFoundException;
import deliveryfacil.util.SequenciaId;

/**
 * Guarda os pedidos em memória, numera cada um e inscreve os observadores padrão.
 *
 * <p>GRASP Creator: como este objeto registra e agrega os pedidos, é ele quem os cria
 * ({@link #novoPedido}). GRASP Fabricação Pura: não é um conceito do restaurante,
 * existe para tirar do restante do sistema a responsabilidade de armazenar pedidos.</p>
 */
public class GerenciadorPedidos {

    private final SequenciaId sequencia = new SequenciaId();
    private final Map<Integer, Pedido> pedidos = new LinkedHashMap<>();
    private final List<OrderObserver> observadoresPadrao = new ArrayList<>();

    /** Define quem será avisado em TODO pedido registrado (cliente, cozinha, entregas, relatório). */
    public void adicionarObservador(OrderObserver observador) {
        observadoresPadrao.add(observador);
    }

    /** Cria um pedido ainda sem número e sem observadores (não está registrado). */
    public Pedido novoPedido(String cliente, String endereco) {
        return new Pedido(cliente, endereco);
    }

    /**
     * Registra o pedido: dá o número, inscreve os observadores e publica o status "Recebido".
     * É chamado só depois de o pagamento ser aprovado.
     */
    public Pedido registrar(Pedido pedido) {
        pedido.atribuirId(sequencia.proximo());
        for (OrderObserver observador : observadoresPadrao) {
            pedido.adicionarObservador(observador);
        }
        pedidos.put(pedido.getId(), pedido);
        pedido.publicarRecebimento();
        return pedido;
    }

    public Pedido buscar(int id) {
        Pedido pedido = pedidos.get(id);
        if (pedido == null) {
            throw new ResourceNotFoundException("Pedido #" + id + " não encontrado.");
        }
        return pedido;
    }

    public List<Pedido> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(pedidos.values()));
    }

    public List<Pedido> listarPorCliente(String cliente) {
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido pedido : pedidos.values()) {
            if (pedido.getCliente().equalsIgnoreCase(cliente.trim())) {
                resultado.add(pedido);
            }
        }
        return resultado;
    }
}
