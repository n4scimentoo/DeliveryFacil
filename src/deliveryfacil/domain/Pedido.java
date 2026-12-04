package deliveryfacil.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.exception.InvalidOperationException;
import deliveryfacil.payment.ResultadoPagamento;
import deliveryfacil.product.Produto;
import deliveryfacil.util.Moeda;
import deliveryfacil.util.Texto;

/**
 * Pedido de delivery. É o <b>Subject</b> do padrão Observer: guarda os observadores
 * inscritos e os avisa a cada mudança de status.
 *
 * <p>GRASP Information Expert: o pedido conhece os seus itens, então ele calcula subtotal,
 * total e tempo de preparo, e conhece o próprio status, então ele valida cancelamento e avanço.</p>
 *
 * <p>Encapsulamento: o construtor e {@code atribuirId} são package-private (só o
 * {@link GerenciadorPedidos} cria e numera pedidos) e a lista de itens é devolvida
 * como somente leitura.</p>
 */
public class Pedido implements OrderView {

    /** Taxa de entrega fixa de R$ 6,00. */
    public static final BigDecimal TAXA_ENTREGA = new BigDecimal("6.00");

    private int id;
    private final String cliente;
    private final String endereco;
    private final List<ItemPedido> itens = new ArrayList<>();
    private StatusPedido status = StatusPedido.RECEBIDO;
    private ResultadoPagamento pagamento;

    // [OBSERVER] lista de observadores inscritos neste pedido
    private final List<OrderObserver> observadores = new ArrayList<>();

    Pedido(String cliente, String endereco) {
        if (Texto.vazio(cliente)) {
            throw new InvalidDataException("O nome do cliente é obrigatório.");
        }
        if (Texto.vazio(endereco)) {
            throw new InvalidDataException("O endereço de entrega é obrigatório.");
        }
        this.cliente = cliente.trim();
        this.endereco = endereco.trim();
    }

    // ------------------------------------------------------------------ itens

    /** Adiciona um produto ao pedido (sobrecarga que cria o item internamente: GRASP Creator). */
    public void adicionarItem(Produto produto, int quantidade) {
        adicionarItem(new ItemPedido(produto, quantidade));
    }

    /** Adiciona um item pronto; se o produto já estiver no pedido, soma as quantidades. */
    public void adicionarItem(ItemPedido novo) {
        for (int i = 0; i < itens.size(); i++) {
            ItemPedido existente = itens.get(i);
            if (existente.getProduto().getId() == novo.getProduto().getId()) {
                itens.set(i, new ItemPedido(existente.getProduto(), existente.getQuantidade() + novo.getQuantidade()));
                return;
            }
        }
        itens.add(novo);
    }

    // -------------------------------------------------------------- pagamento

    /** Guarda o pagamento aprovado. */
    public void registrarPagamento(ResultadoPagamento resultado) {
        if (resultado == null || !resultado.isAprovado()) {
            throw new InvalidOperationException("Só é possível registrar um pagamento aprovado.");
        }
        this.pagamento = resultado;
    }

    // ----------------------------------------------------- ciclo de vida/status

    /** Avança para a próxima etapa do fluxo e avisa os observadores. */
    public void avancarStatus() {
        if (status.isFinal()) {
            throw new InvalidOperationException(
                    "O pedido #" + id + " já está \"" + status.getRotulo() + "\" e não pode avançar.");
        }
        mudarStatus(status.proximo());
    }

    /** Cancela o pedido, mas só enquanto ele está Recebido ou Em preparo. */
    public void cancelar() {
        if (!status.podeCancelar()) {
            throw new InvalidOperationException("O pedido #" + id + " não pode ser cancelado porque está \""
                    + status.getRotulo() + "\". Só é possível cancelar enquanto estiver Recebido ou Em preparo.");
        }
        mudarStatus(StatusPedido.CANCELADO);
    }

    private void mudarStatus(StatusPedido novo) {
        StatusPedido anterior = this.status;
        this.status = novo;
        notificarObservadores(anterior);
    }

    // ------------------------------------------------------------- [OBSERVER]

    public void adicionarObservador(OrderObserver observador) {
        observadores.add(observador);
    }

    public void removerObservador(OrderObserver observador) {
        observadores.remove(observador);
    }

    /** Primeiro aviso: o pedido acabou de ser aceito (não há status anterior). */
    void publicarRecebimento() {
        notificarObservadores(null);
    }

    private void notificarObservadores(StatusPedido anterior) {
        // percorre uma cópia: um observador pode se desinscrever durante o aviso
        for (OrderObserver observador : new ArrayList<>(observadores)) {
            observador.atualizar(this, anterior);
        }
    }

    // ---------------------------------------------------------------- consultas

    /** Só o {@link GerenciadorPedidos} numera pedidos (package-private). */
    void atribuirId(int novoId) {
        this.id = novoId;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getCliente() {
        return cliente;
    }

    @Override
    public String getEndereco() {
        return endereco;
    }

    @Override
    public StatusPedido getStatus() {
        return status;
    }

    @Override
    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    @Override
    public int getQuantidadeTotalItens() {
        int total = 0;
        for (ItemPedido item : itens) {
            total += item.getQuantidade();
        }
        return total;
    }

    @Override
    public BigDecimal getSubtotal() {
        BigDecimal soma = BigDecimal.ZERO;
        for (ItemPedido item : itens) {
            soma = soma.add(item.getSubtotal());
        }
        return soma;
    }

    @Override
    public BigDecimal getTaxaEntrega() {
        return TAXA_ENTREGA;
    }

    @Override
    public BigDecimal getTotalBruto() {
        return getSubtotal().add(TAXA_ENTREGA);
    }

    @Override
    public BigDecimal getDesconto() {
        return pagamento == null ? BigDecimal.ZERO : pagamento.getDesconto();
    }

    @Override
    public BigDecimal getTotalPago() {
        return pagamento == null ? BigDecimal.ZERO : pagamento.getValorCobrado();
    }

    @Override
    public BigDecimal getTroco() {
        return pagamento == null ? BigDecimal.ZERO : pagamento.getTroco();
    }

    @Override
    public String getFormaPagamento() {
        return pagamento == null ? "-" : pagamento.getForma();
    }

    @Override
    public int getTempoPreparoEstimado() {
        int maior = 0;
        for (ItemPedido item : itens) {
            // polimorfismo: cada tipo de Produto informa o seu próprio tempo
            maior = Math.max(maior, item.getProduto().getTempoPreparoMinutos());
        }
        return maior;
    }

    @Override
    public String resumo() {
        return String.format("#%-3d %-12s %-18s %12s  %s",
                id, cliente, status.getRotulo(), Moeda.formatar(getTotalPago()), getFormaPagamento());
    }

    @Override
    public String detalhar() {
        String linha = Texto.linha('-', 52);
        StringBuilder sb = new StringBuilder();
        sb.append(linha).append('\n');
        sb.append(String.format(" PEDIDO #%d  |  Status: %s%n", id, status.getRotulo()));
        sb.append(" Cliente : ").append(cliente).append('\n');
        sb.append(" Endereço: ").append(endereco).append('\n');
        sb.append(linha).append('\n');
        for (ItemPedido item : itens) {
            sb.append(String.format(" %3dx %-30s %12s%n", item.getQuantidade(), item.getProduto().getNome(),
                    Moeda.formatar(item.getSubtotal())));
        }
        sb.append(linha).append('\n');
        sb.append(String.format(" %-35s %12s%n", "Subtotal dos itens", Moeda.formatar(getSubtotal())));
        sb.append(String.format(" %-35s %12s%n", "Taxa de entrega", Moeda.formatar(TAXA_ENTREGA)));
        if (pagamento != null) {
            if (getDesconto().signum() > 0) {
                sb.append(String.format(" %-35s %12s%n", "Desconto (" + pagamento.getForma() + ")",
                        "- " + Moeda.formatar(getDesconto())));
            }
            sb.append(String.format(" %-35s %12s%n", "TOTAL PAGO", Moeda.formatar(getTotalPago())));
            sb.append(" Pagamento: ").append(pagamento.getForma());
            if (getTroco().signum() > 0) {
                sb.append("  |  Troco: ").append(Moeda.formatar(getTroco()));
            }
            sb.append('\n');
        }
        sb.append(" Preparo estimado: ").append(getTempoPreparoEstimado()).append(" min\n");
        sb.append(linha);
        return sb.toString();
    }

    @Override
    public String toString() {
        return resumo();
    }
}
