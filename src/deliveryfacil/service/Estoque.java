package deliveryfacil.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.domain.ItemPedido;
import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.exception.InsufficientStockException;
import deliveryfacil.product.Produto;

/**
 * Controle de estoque. Responsabilidade única: saber quantas unidades há de cada produto,
 * reservar para um pedido e devolver quando o pagamento falha ou o pedido é cancelado.
 */
public class Estoque {

    private final Map<Integer, Integer> quantidades = new HashMap<>();
    private final AuditLog log = AuditLog.getInstancia();

    /** Sobrecarga 1: reabastece pelo código do produto. */
    public void reabastecer(int idProduto, int quantidade) {
        if (quantidade <= 0) {
            throw new InvalidDataException("A quantidade a reabastecer deve ser maior que zero.");
        }
        quantidades.put(idProduto, disponivel(idProduto) + quantidade);
    }

    /** Sobrecarga 2: reabastece recebendo o próprio produto e registra no log. */
    public void reabastecer(Produto produto, int quantidade) {
        reabastecer(produto.getId(), quantidade);
        log.registrar("Estoque", "+" + quantidade + " un. de " + produto.getNome()
                + " (saldo: " + disponivel(produto.getId()) + ")");
    }

    public int disponivel(int idProduto) {
        Integer qtd = quantidades.get(idProduto);
        return qtd == null ? 0 : qtd;
    }

    /**
     * Reserva todas as unidades do pedido, ou nenhuma: primeiro confere tudo, depois baixa.
     *
     * @throws InsufficientStockException se algum item não tiver unidades suficientes
     */
    public void reservar(List<ItemPedido> itens) {
        for (ItemPedido item : itens) {
            int saldo = disponivel(item.getProduto().getId());
            if (saldo < item.getQuantidade()) {
                log.registrar("Estoque", "Reserva negada: " + item.getProduto().getNome()
                        + " (pedido " + item.getQuantidade() + ", disponível " + saldo + ")");
                throw new InsufficientStockException("Estoque insuficiente de \"" + item.getProduto().getNome()
                        + "\": você pediu " + item.getQuantidade() + " e há " + saldo + " disponível(is).");
            }
        }
        for (ItemPedido item : itens) {
            int id = item.getProduto().getId();
            quantidades.put(id, disponivel(id) - item.getQuantidade());
        }
        log.registrar("Estoque", "Reservadas " + totalUnidades(itens) + " unidade(s) para o pedido em andamento");
    }

    /** Devolve ao estoque as unidades reservadas (pagamento falhou ou pedido cancelado). */
    public void devolver(List<ItemPedido> itens) {
        for (ItemPedido item : itens) {
            int id = item.getProduto().getId();
            quantidades.put(id, disponivel(id) + item.getQuantidade());
        }
        log.registrar("Estoque", "Devolvidas " + totalUnidades(itens) + " unidade(s) ao estoque");
    }

    private int totalUnidades(List<ItemPedido> itens) {
        int total = 0;
        for (ItemPedido item : itens) {
            total += item.getQuantidade();
        }
        return total;
    }
}
