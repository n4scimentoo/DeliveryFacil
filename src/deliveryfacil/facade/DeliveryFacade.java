package deliveryfacil.facade;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.audit.AuditRecord;
import deliveryfacil.domain.GerenciadorPedidos;
import deliveryfacil.domain.ItemPedido;
import deliveryfacil.domain.Pedido;
import deliveryfacil.domain.OrderView;
import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.exception.PaymentRefusedException;
import deliveryfacil.observer.SalesReport;
import deliveryfacil.payment.PaymentStrategy;
import deliveryfacil.payment.ResultadoPagamento;
import deliveryfacil.product.CategoriaProduto;
import deliveryfacil.product.Produto;
import deliveryfacil.product.ProductFactory;
import deliveryfacil.product.RegistroDeFabricas;
import deliveryfacil.service.Cardapio;
import deliveryfacil.service.Estoque;
import deliveryfacil.util.Moeda;
import deliveryfacil.util.Texto;

/**
 * ============================================================
 *  PADRÃO: FACADE  (estrutural)
 * ============================================================
 * ONDE: porta de entrada do sistema para a interface de console.
 *
 * POR QUÊ: para fazer UM pedido é preciso coordenar cardápio, estoque, pagamento,
 *       gerenciador de pedidos e observadores. Sem a fachada, a tela teria de conhecer
 *       todos esses subsistemas e a ordem certa de chamá-los. Com ela, a tela faz UMA
 *       chamada ({@link #fazerPedido}) e a fachada conduz os passos.
 *
 * PAPÉIS:
 *   Facade     -> DeliveryFacade (esta classe)
 *   Subsistemas -> Cardapio, Estoque, GerenciadorPedidos, RegistroDeFabricas, SalesReport,
 *                  PaymentStrategy, AuditLog
 *
 * GRASP Controller: recebe os eventos do sistema (casos de uso) e os delega, sem conter
 * regras de negócio: as regras estão nas classes especialistas.
 */
public class DeliveryFacade implements SistemaDelivery {

    private static final String ORIGEM = "Facade";

    // subsistemas escondidos atrás da fachada (composição)
    private final Cardapio cardapio;
    private final Estoque estoque;
    private final GerenciadorPedidos pedidos;
    private final RegistroDeFabricas fabricas;
    private final SalesReport relatorio;

    // [SINGLETON] a fachada registra o que faz no log único
    private final AuditLog log = AuditLog.getInstancia();

    /** As dependências chegam prontas pelo construtor (injeção de dependência): baixo acoplamento. */
    public DeliveryFacade(Cardapio cardapio, Estoque estoque, GerenciadorPedidos pedidos,
                          RegistroDeFabricas fabricas, SalesReport relatorio) {
        this.cardapio = cardapio;
        this.estoque = estoque;
        this.pedidos = pedidos;
        this.fabricas = fabricas;
        this.relatorio = relatorio;
    }

    @Override
    public List<ItemCardapio> verCardapio() {
        List<ItemCardapio> linhas = new ArrayList<>();
        for (Produto produto : cardapio.listar()) {
            linhas.add(new ItemCardapio(produto, estoque.disponivel(produto.getId())));
        }
        return linhas;
    }

    /**
     * O fluxo completo de um pedido, em uma única chamada para a tela:
     * 1) monta o pedido, 2) reserva o estoque, 3) cobra pela estratégia recebida,
     * 4) devolve o estoque se a cobrança falhar, 5) registra e 6) avisa os observadores.
     */
    @Override
    public OrderView fazerPedido(String cliente, String endereco, List<ItemSolicitado> itens,
                                      PaymentStrategy pagamento) {
        if (itens == null || itens.isEmpty()) {
            throw new InvalidDataException("O pedido precisa ter pelo menos um item.");
        }
        if (pagamento == null) {
            throw new InvalidDataException("Escolha uma forma de pagamento.");
        }

        // 1) monta o pedido (ainda não registrado)
        Pedido pedido = pedidos.novoPedido(cliente, endereco);
        for (ItemSolicitado solicitado : itens) {
            pedido.adicionarItem(cardapio.buscar(solicitado.getIdProduto()), solicitado.getQuantidade());
        }
        List<ItemPedido> itensDoPedido = pedido.getItens();
        log.registrar(ORIGEM, "Novo pedido de " + pedido.getCliente() + ": " + pedido.getQuantidadeTotalItens()
                + " item(ns), total bruto " + Moeda.formatar(pedido.getTotalBruto()));

        // 2) reserva o estoque ANTES de cobrar
        estoque.reservar(itensDoPedido);

        // 3) cobra, usando a estratégia escolhida (a fachada não sabe qual é)
        ResultadoPagamento resultado;
        try {
            resultado = pagamento.processar(pedido.getTotalBruto());
        } catch (RuntimeException e) {
            estoque.devolver(itensDoPedido); // qualquer falha inesperada também devolve o estoque
            throw e;
        }

        // 4) pagamento recusado: devolve o estoque e avisa quem pediu
        if (!resultado.isAprovado()) {
            estoque.devolver(itensDoPedido);
            log.registrar(ORIGEM, "Pedido de " + pedido.getCliente() + " NÃO realizado: " + resultado.getMensagem());
            throw new PaymentRefusedException(resultado.getMensagem());
        }

        // 5) registra o pedido, que 6) publica o status "Recebido" aos observadores
        pedido.registrarPagamento(resultado);
        pedidos.registrar(pedido);
        log.registrar(ORIGEM, "Pedido #" + pedido.getId() + " realizado por " + pedido.getCliente() + " ("
                + resultado.getForma() + ", " + Moeda.formatar(resultado.getValorCobrado()) + ")");
        return pedido;
    }

    @Override
    public OrderView consultarPedido(int idPedido) {
        return pedidos.buscar(idPedido);
    }

    @Override
    public List<OrderView> listarPedidosDoCliente(String cliente) {
        if (Texto.vazio(cliente)) {
            throw new InvalidDataException("Informe o nome do cliente.");
        }
        return new ArrayList<OrderView>(pedidos.listarPorCliente(cliente));
    }

    @Override
    public List<OrderView> listarTodosOsPedidos() {
        return new ArrayList<OrderView>(pedidos.listarTodos());
    }

    @Override
    public OrderView cancelarPedido(int idPedido) {
        Pedido pedido = pedidos.buscar(idPedido);
        pedido.cancelar(); // lança exceção se já passou de "Em preparo"; avisa os observadores
        estoque.devolver(pedido.getItens());
        log.registrar(ORIGEM, "Pedido #" + idPedido + " cancelado; estorno de "
                + Moeda.formatar(pedido.getTotalPago()) + " (" + pedido.getFormaPagamento() + ")");
        return pedido;
    }

    @Override
    public OrderView avancarStatus(int idPedido) {
        Pedido pedido = pedidos.buscar(idPedido);
        pedido.avancarStatus(); // avisa os observadores
        log.registrar(ORIGEM, "Pedido #" + idPedido + " avançou para \"" + pedido.getStatus().getRotulo() + "\"");
        return pedido;
    }

    @Override
    public Produto cadastrarProduto(CategoriaProduto categoria, String nome, BigDecimal preco, String detalhe,
                                    int estoqueInicial) {
        if (estoqueInicial < 0) {
            throw new InvalidDataException("O estoque inicial não pode ser negativo.");
        }
        // [FACTORY METHOD] a fachada não usa "new": pede à fábrica da categoria
        ProductFactory fabrica = fabricas.obter(categoria);
        Produto produto = fabrica.criarProduto(nome, preco, detalhe);
        cardapio.adicionar(produto);
        if (estoqueInicial > 0) {
            estoque.reabastecer(produto, estoqueInicial);
        }
        log.registrar(ORIGEM, "Produto cadastrado no cardápio: " + produto);
        return produto;
    }

    @Override
    public void reabastecerEstoque(int idProduto, int quantidade) {
        Produto produto = cardapio.buscar(idProduto);
        estoque.reabastecer(produto, quantidade);
        log.registrar(ORIGEM, "Estoque de " + produto.getNome() + " reabastecido em " + quantidade + " un.");
    }

    @Override
    public String gerarRelatorioVendas() {
        return relatorio.gerar();
    }

    @Override
    public List<AuditRecord> consultarLogAuditoria() {
        return log.getRegistros();
    }
}
