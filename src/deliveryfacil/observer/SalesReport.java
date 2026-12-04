package deliveryfacil.observer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.domain.ItemPedido;
import deliveryfacil.domain.OrderView;
import deliveryfacil.domain.OrderObserver;
import deliveryfacil.domain.StatusPedido;
import deliveryfacil.util.Moeda;
import deliveryfacil.util.Texto;

/**
 * [OBSERVER] Concrete Observer: mantém as vendas atualizadas sozinho, ouvindo as mudanças
 * de status. Quando um pedido é cancelado, o faturamento dele sai do relatório.
 *
 * <p>Guarda uma foto resumida de cada pedido ({@link Venda}); assim o relatório não depende
 * do repositório de pedidos (baixo acoplamento).</p>
 */
public class SalesReport implements OrderObserver {

    /** Resumo de um pedido para fins de relatório. */
    private static final class Venda {
        private final String forma;
        private final BigDecimal total;
        private final BigDecimal desconto;
        private final Map<String, Integer> itens = new LinkedHashMap<>();
        private StatusPedido status;

        private Venda(OrderView pedido) {
            this.forma = pedido.getFormaPagamento();
            this.total = pedido.getTotalPago();
            this.desconto = pedido.getDesconto();
            this.status = pedido.getStatus();
            for (ItemPedido item : pedido.getItens()) {
                itens.put(item.getProduto().getNome(), item.getQuantidade());
            }
        }
    }

    private final Map<Integer, Venda> vendas = new LinkedHashMap<>();

    @Override
    public void atualizar(OrderView pedido, StatusPedido statusAnterior) {
        Venda venda = vendas.get(pedido.getId());
        if (venda == null) {
            vendas.put(pedido.getId(), new Venda(pedido));
        } else {
            venda.status = pedido.getStatus();
        }
        AuditLog.getInstancia().registrar("Relatório de Vendas",
                "Pedido #" + pedido.getId() + " registrado como " + pedido.getStatus().getRotulo());
    }

    /** Monta o texto do relatório de vendas com os dados acumulados até agora. */
    public String gerar() {
        String dupla = Texto.linha('=', 52);
        StringBuilder sb = new StringBuilder();
        sb.append(dupla).append('\n').append(" RELATÓRIO DE VENDAS\n").append(dupla).append('\n');
        if (vendas.isEmpty()) {
            return sb.append(" Nenhuma venda registrada até o momento.\n").append(dupla).toString();
        }

        int entregues = 0;
        int andamento = 0;
        int cancelados = 0;
        BigDecimal faturado = BigDecimal.ZERO;
        BigDecimal emAndamento = BigDecimal.ZERO;
        BigDecimal estornado = BigDecimal.ZERO;
        BigDecimal descontos = BigDecimal.ZERO;
        Map<String, BigDecimal> porForma = new TreeMap<>();
        Map<String, Integer> pedidosPorForma = new TreeMap<>();
        Map<String, Integer> porProduto = new LinkedHashMap<>();

        for (Venda v : vendas.values()) {
            if (v.status == StatusPedido.CANCELADO) {
                cancelados++;
                estornado = estornado.add(v.total);
                continue; // pedido cancelado não conta como venda
            }
            if (v.status == StatusPedido.ENTREGUE) {
                entregues++;
                faturado = faturado.add(v.total);
            } else {
                andamento++;
                emAndamento = emAndamento.add(v.total);
            }
            descontos = descontos.add(v.desconto);
            porForma.merge(v.forma, v.total, BigDecimal::add);
            pedidosPorForma.merge(v.forma, 1, Integer::sum);
            for (Map.Entry<String, Integer> item : v.itens.entrySet()) {
                porProduto.merge(item.getKey(), item.getValue(), Integer::sum);
            }
        }

        int vendasValidas = entregues + andamento;
        sb.append(String.format(" Pedidos recebidos ............ %d%n", vendas.size()));
        sb.append(String.format("   Entregues ................. %d%n", entregues));
        sb.append(String.format("   Em andamento .............. %d%n", andamento));
        sb.append(String.format("   Cancelados ................ %d%n", cancelados));
        sb.append(String.format(" Faturamento realizado ....... %s  (entregues)%n", Moeda.formatar(faturado)));
        sb.append(String.format(" Faturamento em andamento .... %s%n", Moeda.formatar(emAndamento)));
        sb.append(String.format(" Valor estornado ............. %s  (cancelados)%n", Moeda.formatar(estornado)));
        sb.append(String.format(" Descontos concedidos ........ %s%n", Moeda.formatar(descontos)));
        if (vendasValidas > 0) {
            BigDecimal total = faturado.add(emAndamento);
            sb.append(String.format(" Ticket médio ................ %s%n",
                    Moeda.formatar(total.divide(BigDecimal.valueOf(vendasValidas), 2, RoundingMode.HALF_UP))));
        }

        sb.append("\n Por forma de pagamento (exceto cancelados):\n");
        for (Map.Entry<String, BigDecimal> e : porForma.entrySet()) {
            sb.append(String.format("   %-10s %2d pedido(s)  %s%n", e.getKey(), pedidosPorForma.get(e.getKey()),
                    Moeda.formatar(e.getValue())));
        }

        sb.append("\n Produtos mais vendidos (exceto cancelados):\n");
        List<Map.Entry<String, Integer>> ranking = new ArrayList<>(porProduto.entrySet());
        Collections.sort(ranking, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                return b.getValue().compareTo(a.getValue());
            }
        });
        for (Map.Entry<String, Integer> e : ranking) {
            sb.append(String.format("   %-24s %3d un.%n", e.getKey(), e.getValue()));
        }
        return sb.append(dupla).toString();
    }
}
