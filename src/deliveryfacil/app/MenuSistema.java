


package deliveryfacil.app;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import deliveryfacil.audit.AuditRecord;
import deliveryfacil.domain.OrderView;
import deliveryfacil.exception.AccessDeniedException;
import deliveryfacil.exception.DeliveryException;
import deliveryfacil.exception.PaymentRefusedException;
import deliveryfacil.facade.ItemCardapio;
import deliveryfacil.facade.ItemSolicitado;
import deliveryfacil.facade.SistemaDelivery;
import deliveryfacil.payment.PaymentStrategy;
import deliveryfacil.payment.CardPayment;
import deliveryfacil.payment.CashPayment;
import deliveryfacil.payment.PixPayment;
import deliveryfacil.domain.Pedido;
import deliveryfacil.product.CategoriaProduto;
import deliveryfacil.product.Produto;
import deliveryfacil.security.Usuario;
import deliveryfacil.util.Moeda;
import deliveryfacil.util.Texto;

/**
 * Menu do usuário logado. Todos os perfis veem o MESMO menu: quem decide se a operação é
 * permitida é o Proxy, que esta classe usa sem saber (ela só enxerga {@link SistemaDelivery}).
 *
 * <p>GRASP Baixo Acoplamento: a interface depende apenas da interface do sistema, nunca de
 * estoque, pagamento, pedidos ou segurança por dentro.</p>
 */
public class MenuSistema {

    /** Uma entrada do menu: título e a ação executada (evita um {@code switch} gigante). */
    private static final class Opcao {
        private final String titulo;
        private final Runnable acao;

        private Opcao(String titulo, Runnable acao) {
            this.titulo = titulo;
            this.acao = acao;
        }
    }

    /** Uma forma de pagamento oferecida ao usuário e como construir a estratégia correspondente. */
    private static final class FormaDePagamento {
        private final String titulo;
        private final Supplier<PaymentStrategy> criador;

        private FormaDePagamento(String titulo, Supplier<PaymentStrategy> criador) {
            this.titulo = titulo;
            this.criador = criador;
        }
    }

    private static final int LIMITE_LOG_EXIBIDO = 40;

    private final SistemaDelivery sistema;
    private final Usuario usuario;
    private final LeitorConsole leitor;
    private final PrintStream saida;
    private final Map<Integer, Opcao> opcoes = new LinkedHashMap<>();
    private final Map<Integer, FormaDePagamento> formasDePagamento = new LinkedHashMap<>();

    /**
     * @param sistema na prática é o Proxy do usuário; a tela não precisa saber disso
     */
    public MenuSistema(SistemaDelivery sistema, Usuario usuario, LeitorConsole leitor, PrintStream saida) {
        this.sistema = sistema;
        this.usuario = usuario;
        this.leitor = leitor;
        this.saida = saida;
        montarOpcoes();
        montarFormasDePagamento();
    }

    private void montarOpcoes() {
        opcoes.put(1, new Opcao("Ver cardápio e estoque", this::verCardapio));
        opcoes.put(2, new Opcao("Fazer pedido", this::fazerPedido));
        opcoes.put(3, new Opcao("Consultar pedidos de um cliente", this::consultarPedidosDoCliente));
        opcoes.put(4, new Opcao("Detalhar um pedido", this::detalharPedido));
        opcoes.put(5, new Opcao("Cancelar pedido", this::cancelarPedido));
        opcoes.put(6, new Opcao("Listar todos os pedidos", this::listarTodosOsPedidos));
        opcoes.put(7, new Opcao("Avançar status do pedido", this::avancarStatus));
        opcoes.put(8, new Opcao("Cadastrar produto", this::cadastrarProduto));
        opcoes.put(9, new Opcao("Reabastecer estoque", this::reabastecerEstoque));
        opcoes.put(10, new Opcao("Relatório de vendas", this::verRelatorio));
        opcoes.put(11, new Opcao("Log de auditoria", this::verLogAuditoria));
    }

    private void montarFormasDePagamento() {
        formasDePagamento.put(1, new FormaDePagamento("PIX (5% de desconto)", new Supplier<PaymentStrategy>() {
            @Override
            public PaymentStrategy get() {
                return new PixPayment();
            }
        }));
        formasDePagamento.put(2, new FormaDePagamento("Cartão (16 dígitos)", new Supplier<PaymentStrategy>() {
            @Override
            public PaymentStrategy get() {
                return new CardPayment(leitor.lerTexto("   Número do cartão: "));
            }
        }));
        formasDePagamento.put(3, new FormaDePagamento("Dinheiro (com troco)", new Supplier<PaymentStrategy>() {
            @Override
            public PaymentStrategy get() {
                return new CashPayment(leitor.lerValor("   Valor entregue em dinheiro (R$): "));
            }
        }));
    }

    // ------------------------------------------------------------------ laço do menu

    /** Repete o menu até o usuário escolher 0 (sair). */
    public void executar() {
        while (true) {
            imprimirMenu();
            int escolha = leitor.lerInteiro("Escolha uma opção: ");
            if (escolha == 0) {
                return;
            }
            Opcao opcao = opcoes.get(escolha);
            if (opcao == null) {
                saida.println("\n   Opção inválida.");
                continue;
            }
            try {
                opcao.acao.run();
            } catch (AccessDeniedException e) {
                saida.println("\n   [ACESSO NEGADO] " + e.getMessage());
            } catch (DeliveryException e) {
                saida.println("\n   [ERRO] " + e.getMessage());
            }
        }
    }

    private void imprimirMenu() {
        saida.println();
        saida.println(Texto.linha('=', 56));
        saida.println(" DeliveryFácil  |  " + usuario);
        saida.println(Texto.linha('=', 56));
        for (Map.Entry<Integer, Opcao> entrada : opcoes.entrySet()) {
            saida.printf("  %2d - %s%n", entrada.getKey(), entrada.getValue().titulo);
        }
        saida.println("   0 - Sair (voltar à tela inicial)");
        saida.println(Texto.linha('-', 56));
    }

    // ------------------------------------------------------------------ operações

    private void verCardapio() {
        imprimirCardapio(sistema.verCardapio());
    }

    private void imprimirCardapio(List<ItemCardapio> cardapio) {
        saida.println();
        saida.println(Texto.linha('-', 100));
        saida.printf(" %-4s %-10s %-20s %11s %8s   %s%n", "Cód.", "Categoria", "Produto", "Preço", "Estoque", "Detalhes");
        saida.println(Texto.linha('-', 100));
        for (ItemCardapio linha : cardapio) {
            Produto p = linha.getProduto();
            saida.printf(" %-4d %-10s %-20s %11s %8d   %s%n", p.getId(), p.getCategoria().getRotulo(), p.getNome(),
                    Moeda.formatar(p.getPreco()), linha.getDisponivel(), p.getDescricaoDetalhada());
        }
        saida.println(Texto.linha('-', 100));
    }

    private void fazerPedido() {
        List<ItemCardapio> cardapio = sistema.verCardapio();
        imprimirCardapio(cardapio);
        saida.println(" Taxa de entrega fixa: " + Moeda.formatar(Pedido.TAXA_ENTREGA) + ".");
        saida.println();

        String cliente = leitor.lerTexto("Nome do cliente", usuario.getNome());
        String endereco = "";
        while (endereco.isEmpty()) {
            endereco = leitor.lerTexto("Endereço de entrega: ");
        }

        List<ItemSolicitado> itens = new ArrayList<>();
        while (true) {
            String codigo = leitor.lerTexto("Código do produto (ENTER para finalizar os itens): ");
            if (codigo.isEmpty()) {
                break;
            }
            int idProduto = converterCodigo(codigo, cardapio);
            if (idProduto < 0) {
                saida.println("   Código inválido. Use um dos códigos do cardápio.");
                continue;
            }
            int quantidade = leitor.lerInteiro("Quantidade: ");
            if (quantidade <= 0) {
                saida.println("   A quantidade deve ser maior que zero.");
                continue;
            }
            itens.add(new ItemSolicitado(idProduto, quantidade));
            saida.println("   Item adicionado.");
        }
        if (itens.isEmpty()) {
            saida.println("\n   Nenhum item informado: pedido não realizado.");
            return;
        }

        while (true) {
            PaymentStrategy pagamento = escolherPagamento();
            try {
                saida.println("\n   Processando o pedido...");
                OrderView pedido = sistema.fazerPedido(cliente, endereco, itens, pagamento);
                saida.println("\n   Pedido realizado com sucesso!");
                saida.println(pedido.detalhar());
                return;
            } catch (PaymentRefusedException e) {
                saida.println("\n   [PAGAMENTO RECUSADO] " + e.getMessage());
                saida.println("   O estoque reservado foi devolvido.");
                if (!leitor.confirmar("Deseja tentar outra forma de pagamento")) {
                    return;
                }
            }
        }
    }

    private int converterCodigo(String texto, List<ItemCardapio> cardapio) {
        try {
            int codigo = Integer.parseInt(texto);
            for (ItemCardapio linha : cardapio) {
                if (linha.getProduto().getId() == codigo) {
                    return codigo;
                }
            }
        } catch (NumberFormatException e) {
            // cai no retorno -1
        }
        return -1;
    }

    private PaymentStrategy escolherPagamento() {
        saida.println("\n Forma de pagamento:");
        for (Map.Entry<Integer, FormaDePagamento> forma : formasDePagamento.entrySet()) {
            saida.printf("   %d - %s%n", forma.getKey(), forma.getValue().titulo);
        }
        while (true) {
            FormaDePagamento forma = formasDePagamento.get(leitor.lerInteiro("Escolha: "));
            if (forma != null) {
                return forma.criador.get(); // [STRATEGY] a tela escolhe a estratégia; a fachada só a usa
            }
            saida.println("   Forma de pagamento inválida.");
        }
    }

    private void consultarPedidosDoCliente() {
        String cliente = leitor.lerTexto("Nome do cliente", usuario.getNome());
        imprimirLista(sistema.listarPedidosDoCliente(cliente), "Nenhum pedido encontrado para " + cliente + ".");
    }

    private void detalharPedido() {
        int id = leitor.lerInteiro("Número do pedido: ");
        saida.println();
        saida.println(sistema.consultarPedido(id).detalhar());
    }

    private void cancelarPedido() {
        int id = leitor.lerInteiro("Número do pedido a cancelar: ");
        saida.println();
        OrderView pedido = sistema.cancelarPedido(id);
        saida.println("\n   Pedido #" + pedido.getId() + " cancelado. Estoque devolvido e valor estornado ("
                + Moeda.formatar(pedido.getTotalPago()) + ").");
    }

    private void listarTodosOsPedidos() {
        imprimirLista(sistema.listarTodosOsPedidos(), "Nenhum pedido registrado até o momento.");
    }

    private void imprimirLista(List<OrderView> pedidos, String mensagemVazia) {
        saida.println();
        if (pedidos.isEmpty()) {
            saida.println("   " + mensagemVazia);
            return;
        }
        saida.println(Texto.linha('-', 70));
        saida.printf(" %-4s %-12s %-18s %12s  %s%n", "Nº", "Cliente", "Status", "Total pago", "Pagamento");
        saida.println(Texto.linha('-', 70));
        for (OrderView pedido : pedidos) {
            saida.println(" " + pedido.resumo());
        }
        saida.println(Texto.linha('-', 70));
    }

    private void avancarStatus() {
        int id = leitor.lerInteiro("Número do pedido: ");
        saida.println();
        OrderView pedido = sistema.avancarStatus(id);
        saida.println("\n   Pedido #" + pedido.getId() + " agora está: " + pedido.getStatus().getRotulo() + ".");
    }

    private void cadastrarProduto() {
        saida.println("\n Categoria do produto:");
        CategoriaProduto[] categorias = CategoriaProduto.values();
        for (int i = 0; i < categorias.length; i++) {
            saida.println("   " + (i + 1) + " - " + categorias[i].getRotulo());
        }
        int escolha = leitor.lerInteiro("Escolha: ");
        if (escolha < 1 || escolha > categorias.length) {
            saida.println("   Categoria inválida.");
            return;
        }
        CategoriaProduto categoria = categorias[escolha - 1];
        String nome = leitor.lerTexto("Nome do produto: ");
        BigDecimal preco = leitor.lerValor("Preço (R$): ");
        String detalhe = leitor.lerTexto(categoria.getRotuloDetalhe() + ": ");
        int estoque = leitor.lerInteiro("Estoque inicial: ");

        Produto produto = sistema.cadastrarProduto(categoria, nome, preco, detalhe, estoque);
        saida.println("\n   Produto cadastrado: " + produto);
        saida.println("   (objeto criado pela fábrica como " + produto.getClass().getSimpleName() + ")");
    }

    private void reabastecerEstoque() {
        int id = leitor.lerInteiro("Código do produto: ");
        int quantidade = leitor.lerInteiro("Quantidade a adicionar: ");
        sistema.reabastecerEstoque(id, quantidade);
        saida.println("\n   Estoque reabastecido.");
    }

    private void verRelatorio() {
        saida.println();
        saida.println(sistema.gerarRelatorioVendas());
    }

    private void verLogAuditoria() {
        List<AuditRecord> registros = sistema.consultarLogAuditoria();
        saida.println();
        saida.println(Texto.linha('=', 100));
        int inicio = Math.max(0, registros.size() - LIMITE_LOG_EXIBIDO);
        saida.println(" LOG DE AUDITORIA  (" + (registros.size() - inicio) + " de " + registros.size() + " registros)");
        saida.println(Texto.linha('=', 100));
        for (int i = inicio; i < registros.size(); i++) {
            saida.println(" " + registros.get(i));
        }
        saida.println(Texto.linha('=', 100));
    }
}
