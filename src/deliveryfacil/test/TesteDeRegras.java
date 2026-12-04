package deliveryfacil.test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.app.MontadorSistema;
import deliveryfacil.domain.OrderView;
import deliveryfacil.domain.OrderObserver;
import deliveryfacil.domain.StatusPedido;
import deliveryfacil.exception.AccessDeniedException;
import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.exception.DeliveryException;
import deliveryfacil.exception.InsufficientStockException;
import deliveryfacil.exception.InvalidOperationException;
import deliveryfacil.exception.PaymentRefusedException;
import deliveryfacil.facade.ItemCardapio;
import deliveryfacil.facade.ItemSolicitado;
import deliveryfacil.facade.SistemaDelivery;
import deliveryfacil.payment.PaymentStrategy;
import deliveryfacil.payment.CardPayment;
import deliveryfacil.payment.CashPayment;
import deliveryfacil.payment.PixPayment;
import deliveryfacil.payment.ResultadoPagamento;
import deliveryfacil.product.Bebida;
import deliveryfacil.product.CategoriaProduto;
import deliveryfacil.product.Lanche;
import deliveryfacil.product.Produto;
import deliveryfacil.product.Sobremesa;
import deliveryfacil.security.DeliveryProxy;
import deliveryfacil.security.Perfil;
import deliveryfacil.security.Usuario;
import deliveryfacil.util.Moeda;

/**
 * Testes automáticos das regras de negócio descritas na documentação técnica.
 *
 * <p>Não usa JUnit de propósito: assim o projeto continua sem nenhuma dependência externa.
 * Para rodar no Eclipse: botão direito nesta classe -> Run As -> Java Application.
 * Cada verificação imprime OK ou FALHOU e o resumo aparece no final.</p>
 */
public final class TesteDeRegras {

    private static int total;
    private static int falhas;

    private TesteDeRegras() {
    }

    public static void main(String[] args) {
        testarSingleton();
        testarFactoryMethod();
        testarStrategy();
        testarEstoqueEFluxoDoPedido();
        testarObserver();
        testarRelatorio();
        testarProxyEFachada();

        System.out.println();
        System.out.println("==================================================");
        System.out.println(" Resultado: " + (total - falhas) + " de " + total + " verificações passaram.");
        System.out.println("==================================================");
        if (falhas > 0) {
            System.exit(1);
        }
    }

    // ----------------------------------------------------------------- 1) Singleton

    private static void testarSingleton() {
        secao("Singleton");
        verificar("getInstancia() devolve sempre o mesmo objeto",
                AuditLog.getInstancia() == AuditLog.getInstancia());
        int antes = AuditLog.getInstancia().quantidade();
        AuditLog.getInstancia().registrar("Teste", "evento");
        verificar("o registro aparece pela outra referência", AuditLog.getInstancia().quantidade() == antes + 1);
        try {
            AuditLog.getInstancia().getRegistros().clear();
            verificar("a lista devolvida é somente leitura", false);
        } catch (UnsupportedOperationException e) {
            verificar("a lista devolvida é somente leitura", true);
        }
    }

    // ------------------------------------------------------------- 2) Factory Method

    private static void testarFactoryMethod() {
        secao("Factory Method");
        SistemaDelivery admin = admin(novoSistema());
        Produto lanche = admin.cadastrarProduto(CategoriaProduto.LANCHE, "X-Teste", dinheiro("20"), "pão, carne", 5);
        Produto bebida = admin.cadastrarProduto(CategoriaProduto.BEBIDA, "Suco Teste", dinheiro("7"), "300 ml", 5);
        Produto sobremesa = admin.cadastrarProduto(CategoriaProduto.SOBREMESA, "Mousse", dinheiro("9"), "pote", 5);
        verificar("a categoria LANCHE gera um Lanche", lanche instanceof Lanche);
        verificar("a categoria BEBIDA gera uma Bebida", bebida instanceof Bebida);
        verificar("a categoria SOBREMESA gera uma Sobremesa", sobremesa instanceof Sobremesa);
        verificar("bebida aceita volume '300 ml' e guarda 300", ((Bebida) bebida).getVolumeMl() == 300);
        verificar("tempo de preparo é polimórfico (15, 2 e 5 min)",
                lanche.getTempoPreparoMinutos() == 15 && bebida.getTempoPreparoMinutos() == 2
                        && sobremesa.getTempoPreparoMinutos() == 5);
        verificar("o código dos produtos é sequencial", bebida.getId() == lanche.getId() + 1);
        verificar("volume inválido é recusado", lanca(InvalidDataException.class, () ->
                admin.cadastrarProduto(CategoriaProduto.BEBIDA, "Ruim", dinheiro("5"), "abc", 1)));
        verificar("preço zero é recusado", lanca(InvalidDataException.class, () ->
                admin.cadastrarProduto(CategoriaProduto.LANCHE, "Ruim", dinheiro("0"), "x", 1)));
        verificar("nome vazio é recusado", lanca(InvalidDataException.class, () ->
                admin.cadastrarProduto(CategoriaProduto.LANCHE, "  ", dinheiro("5"), "x", 1)));
    }

    // ---------------------------------------------------------------- 3) Strategy

    private static void testarStrategy() {
        secao("Strategy (regras de pagamento)");
        BigDecimal bruto = dinheiro("37.00");

        ResultadoPagamento pix = new PixPayment().processar(bruto);
        verificar("PIX aprova com 5% de desconto sobre o total (37,00 -> 35,15)",
                pix.isAprovado() && pix.getValorCobrado().compareTo(dinheiro("35.15")) == 0
                        && pix.getDesconto().compareTo(dinheiro("1.85")) == 0);
        verificar("desconto + valor cobrado = total bruto (sem centavo perdido)",
                pix.getDesconto().add(pix.getValorCobrado()).compareTo(bruto) == 0);

        verificar("cartão com 16 dígitos é aprovado, sem desconto", aprovado(new CardPayment("4111111111111234"), bruto)
                && new CardPayment("4111111111111234").processar(bruto).getValorCobrado().compareTo(bruto) == 0);
        verificar("cartão aceita espaços e hífens na digitação", aprovado(new CardPayment("4111 1111-1111 1234"), bruto));
        verificar("cartão com 15 dígitos é recusado", !aprovado(new CardPayment("411111111111123"), bruto));
        verificar("cartão com 17 dígitos é recusado", !aprovado(new CardPayment("41111111111112345"), bruto));
        verificar("cartão final 0000 é recusado pela operadora", !aprovado(new CardPayment("4111111111110000"), bruto));
        verificar("cartão nulo é recusado", !aprovado(new CardPayment(null), bruto));

        ResultadoPagamento troco = new CashPayment(dinheiro("50")).processar(bruto);
        verificar("dinheiro com valor maior aprova e calcula troco (50 - 37 = 13)",
                troco.isAprovado() && troco.getTroco().compareTo(dinheiro("13.00")) == 0);
        verificar("dinheiro com valor exato aprova sem troco",
                aprovado(new CashPayment(dinheiro("37")), bruto)
                        && new CashPayment(dinheiro("37")).processar(bruto).getTroco().signum() == 0);
        verificar("dinheiro insuficiente é recusado", !aprovado(new CashPayment(dinheiro("36.99")), bruto));
        verificar("dinheiro sem valor informado é recusado", !aprovado(new CashPayment(null), bruto));
        verificar("número do cartão não aparece completo no resultado",
                !new CardPayment("4111111111111234").processar(bruto).getMensagem().contains("4111111111111234"));
    }

    // --------------------------------------------- estoque, taxa e fluxo do pedido

    private static void testarEstoqueEFluxoDoPedido() {
        secao("Estoque, taxa de entrega e fluxo do pedido");
        SistemaDelivery sistema = novoSistema();
        SistemaDelivery admin = admin(sistema);
        SistemaDelivery func = perfil(sistema, "Carla", Perfil.FUNCIONARIO);
        SistemaDelivery maria = perfil(sistema, "Maria", Perfil.CLIENTE);

        int burguerAntes = estoqueDe(admin, 1);
        OrderView p = maria.fazerPedido("Maria", "Rua A, 1", itens(1, 2, 4, 1), new PixPayment());
        verificar("taxa de entrega é R$ 6,00", p.getTaxaEntrega().compareTo(dinheiro("6.00")) == 0);
        verificar("total bruto = itens (50,00) + entrega (6,00)", p.getTotalBruto().compareTo(dinheiro("56.00")) == 0);
        verificar("PIX: desconto de 5% sobre itens + entrega (56,00 -> 53,20)",
                p.getTotalPago().compareTo(dinheiro("53.20")) == 0);
        verificar("pedido nasce como Recebido", p.getStatus() == StatusPedido.RECEBIDO);
        verificar("estoque é baixado após o pedido (-2)", estoqueDe(admin, 1) == burguerAntes - 2);

        int antes = estoqueDe(admin, 1);
        verificar("pagamento recusado lança PaymentRefusedException", lanca(PaymentRefusedException.class, () ->
                maria.fazerPedido("Maria", "Rua A, 1", itens(1, 3), new CardPayment("4111111111110000"))));
        verificar("pagamento recusado devolve o estoque reservado", estoqueDe(admin, 1) == antes);
        verificar("pedido recusado não é registrado", admin.listarTodosOsPedidos().size() == 1);
        verificar("o pedido seguinte recebe o número 2 (sem 'buracos')",
                maria.fazerPedido("Maria", "Rua A, 1", itens(6, 1), new CashPayment(dinheiro("20")))
                        .getId() == 2);

        int disponivel = estoqueDe(admin, 8);
        verificar("estoque insuficiente é recusado", lanca(InsufficientStockException.class, () ->
                maria.fazerPedido("Maria", "Rua A, 1", itens(1, 1, 8, disponivel + 1), new PixPayment())));
        verificar("reserva é tudo-ou-nada: nada foi baixado do outro item", estoqueDe(admin, 1) == antes);

        verificar("pedido sem itens é recusado", lanca(InvalidDataException.class, () ->
                maria.fazerPedido("Maria", "Rua A, 1", new ArrayList<ItemSolicitado>(), new PixPayment())));
        verificar("quantidade zero é recusada", lanca(InvalidDataException.class, () ->
                maria.fazerPedido("Maria", "Rua A, 1", itens(1, 0), new PixPayment())));
        verificar("endereço vazio é recusado", lanca(InvalidDataException.class, () ->
                maria.fazerPedido("Maria", " ", itens(1, 1), new PixPayment())));
        verificar("produto inexistente é recusado", lanca(DeliveryException.class, () ->
                maria.fazerPedido("Maria", "Rua A, 1", itens(99, 1), new PixPayment())));

        // fluxo completo
        StatusPedido[] fluxo = {StatusPedido.EM_PREPARO, StatusPedido.PRONTO, StatusPedido.SAIU_PARA_ENTREGA,
                StatusPedido.ENTREGUE};
        boolean ordemCerta = true;
        for (StatusPedido esperado : fluxo) {
            ordemCerta &= func.avancarStatus(1).getStatus() == esperado;
        }
        verificar("fluxo: Recebido > Em preparo > Pronto > Saiu para entrega > Entregue", ordemCerta);
        verificar("pedido Entregue não avança mais", lanca(InvalidOperationException.class, () -> func.avancarStatus(1)));
        verificar("pedido Entregue não pode ser cancelado", lanca(InvalidOperationException.class, () -> func.cancelarPedido(1)));

        // cancelamento
        OrderView c = maria.fazerPedido("Maria", "Rua A, 1", itens(2, 2), new PixPayment());
        int antesCancelar = estoqueDe(admin, 2);
        maria.cancelarPedido(c.getId());
        verificar("cancelar em Recebido muda para Cancelado", c.getStatus() == StatusPedido.CANCELADO);
        verificar("cancelar devolve o estoque", estoqueDe(admin, 2) == antesCancelar + 2);
        verificar("pedido cancelado não pode ser cancelado de novo", lanca(InvalidOperationException.class, () ->
                maria.cancelarPedido(c.getId())));

        OrderView d = maria.fazerPedido("Maria", "Rua A, 1", itens(3, 1), new PixPayment());
        func.avancarStatus(d.getId()); // Em preparo
        maria.cancelarPedido(d.getId());
        verificar("também dá para cancelar em Em preparo", d.getStatus() == StatusPedido.CANCELADO);

        OrderView e = maria.fazerPedido("Maria", "Rua A, 1", itens(3, 1), new PixPayment());
        func.avancarStatus(e.getId());
        func.avancarStatus(e.getId()); // Pronto
        verificar("em Pronto o cancelamento é recusado", lanca(InvalidOperationException.class, () ->
                maria.cancelarPedido(e.getId())));
        verificar("pedido inexistente: erro claro", lanca(DeliveryException.class, () -> func.consultarPedido(999)));
    }

    // ------------------------------------------------------------------ 6) Observer

    private static void testarObserver() {
        secao("Observer");
        final List<String> recebidos = new ArrayList<String>();
        OrderObserver espiao = new OrderObserver() {
            @Override
            public void atualizar(OrderView pedido, StatusPedido anterior) {
                recebidos.add((anterior == null ? "-" : anterior.name()) + ">" + pedido.getStatus().name());
            }
        };

        // monta um sistema em que o "espião" também é observador
        deliveryfacil.domain.GerenciadorPedidos gerenciador = new deliveryfacil.domain.GerenciadorPedidos();
        gerenciador.adicionarObservador(espiao);
        deliveryfacil.domain.Pedido pedido = gerenciador.novoPedido("Ana", "Rua B, 2");
        pedido.adicionarItem(umLanche(), 1);
        pedido.registrarPagamento(new PixPayment().processar(pedido.getTotalBruto()));
        gerenciador.registrar(pedido);
        pedido.avancarStatus();
        pedido.cancelar();

        verificar("observador é avisado do recebimento, da mudança e do cancelamento",
                recebidos.equals(Arrays.asList("-" + ">RECEBIDO", "RECEBIDO>EM_PREPARO", "EM_PREPARO>CANCELADO")));

        pedido.removerObservador(espiao);
        int antes = recebidos.size();
        deliveryfacil.domain.Pedido outro = gerenciador.novoPedido("Ana", "Rua B, 2");
        outro.adicionarItem(umLanche(), 1);
        outro.registrarPagamento(new PixPayment().processar(outro.getTotalBruto()));
        outro.removerObservador(espiao); // não inscrito: nada acontece
        outro.adicionarObservador(espiao);
        outro.removerObservador(espiao);
        outro.avancarStatus();
        verificar("observador removido deixa de ser avisado", recebidos.size() == antes);

        // os 4 observadores reais reagem ao fluxo de um pedido
        ByteCaptura captura = new ByteCaptura();
        SistemaDelivery sistema = MontadorSistema.montar(captura.stream());
        SistemaDelivery func = perfil(sistema, "Carla", Perfil.FUNCIONARIO);
        OrderView p = func.fazerPedido("Bia", "Rua C, 3", itens(1, 1), new PixPayment());
        func.avancarStatus(p.getId()); // Em preparo
        func.avancarStatus(p.getId()); // Pronto
        String texto = captura.texto();
        verificar("cliente é avisado", texto.contains("[CLIENTE]") && texto.contains("Bia"));
        verificar("cozinha recebe a comanda ao iniciar o preparo", texto.contains("[COZINHA]") && texto.contains("Tempo estimado"));
        verificar("entregas é acionada quando o pedido fica pronto", texto.contains("[ENTREGAS]") && texto.contains("acionar entregador"));
    }

    // ------------------------------------------------------------ relatório de vendas

    private static void testarRelatorio() {
        secao("Relatório de vendas (Observer)");
        SistemaDelivery sistema = novoSistema();
        SistemaDelivery admin = admin(sistema);
        SistemaDelivery maria = perfil(sistema, "Maria", Perfil.CLIENTE);
        verificar("sem vendas, o relatório informa que está vazio", admin.gerarRelatorioVendas().contains("Nenhuma venda"));

        OrderView a = maria.fazerPedido("Maria", "Rua A", itens(1, 1, 5, 1), new PixPayment());   // 35,15
        OrderView b = maria.fazerPedido("Maria", "Rua A", itens(1, 1, 5, 1), new CardPayment("5555444433332222")); // 37,00
        maria.cancelarPedido(b.getId());
        String relatorio = admin.gerarRelatorioVendas();
        verificar("relatório conta 2 pedidos recebidos e 1 cancelado",
                relatorio.contains("Pedidos recebidos ............ 2") && relatorio.contains("Cancelados ................ 1"));
        verificar("pedido cancelado sai do faturamento (só o PIX de R$ 35,15 fica)",
                relatorio.contains("Faturamento em andamento .... " + Moeda.formatar(a.getTotalPago())));
        verificar("valor estornado aparece (R$ 37,00)", relatorio.contains("Valor estornado ............. R$ 37,00"));
    }

    // ------------------------------------------------- 4) Proxy e 5) Facade (permissões)

    private static void testarProxyEFachada() {
        secao("Proxy: tabela de permissões da documentação");
        SistemaDelivery sistema = novoSistema();
        SistemaDelivery maria = perfil(sistema, "Maria", Perfil.CLIENTE);
        SistemaDelivery joao = perfil(sistema, "João", Perfil.CLIENTE);
        SistemaDelivery func = perfil(sistema, "Carla", Perfil.FUNCIONARIO);
        SistemaDelivery admin = admin(sistema);

        OrderView deMaria = maria.fazerPedido("Maria", "Rua A", itens(1, 1), new PixPayment());   // #1
        OrderView deJoao = joao.fazerPedido("João", "Rua B", itens(2, 1), new PixPayment());      // #2
        verificar("pedidos de teste criados (#1 Maria, #2 João)", deMaria.getId() == 1 && deJoao.getId() == 2);

        // Ver cardápio e estoque: todos
        verificar("ver cardápio: cliente", permitido(() -> maria.verCardapio()));
        verificar("ver cardápio: funcionário", permitido(() -> func.verCardapio()));
        verificar("ver cardápio: administrador", permitido(() -> admin.verCardapio()));

        // Fazer pedido: cliente só em seu nome
        verificar("fazer pedido em seu nome: cliente", permitido(() ->
                maria.fazerPedido("Maria", "Rua A", itens(6, 1), new PixPayment())));
        verificar("fazer pedido em nome de outro: cliente NEGADO", !permitido(() ->
                maria.fazerPedido("João", "Rua A", itens(6, 1), new PixPayment())));
        verificar("fazer pedido em nome de outro: funcionário", permitido(() ->
                func.fazerPedido("João", "Rua A", itens(6, 1), new PixPayment())));
        verificar("fazer pedido em nome de outro: administrador", permitido(() ->
                admin.fazerPedido("João", "Rua A", itens(6, 1), new PixPayment())));
        verificar("nome do cliente não diferencia maiúsculas de minúsculas", permitido(() ->
                maria.fazerPedido("MARIA", "Rua A", itens(6, 1), new PixPayment())));

        // Consultar e detalhar pedidos: cliente só os seus
        verificar("consultar pedido próprio: cliente", permitido(() -> maria.consultarPedido(1)));
        verificar("consultar pedido alheio: cliente NEGADO", !permitido(() -> maria.consultarPedido(2)));
        verificar("consultar pedidos de outro cliente: cliente NEGADO", !permitido(() -> maria.listarPedidosDoCliente("João")));
        verificar("consultar os próprios pedidos: cliente", permitido(() -> maria.listarPedidosDoCliente("Maria")));
        verificar("consultar pedido alheio: funcionário", permitido(() -> func.consultarPedido(2)));
        verificar("consultar pedido alheio: administrador", permitido(() -> admin.consultarPedido(2)));
        verificar("cliente só enxerga os seus pedidos na listagem",
                maria.listarPedidosDoCliente("Maria").size() >= 1
                        && todosDe("Maria", maria.listarPedidosDoCliente("Maria")));

        // Listar todos os pedidos
        verificar("listar todos: cliente NEGADO", !permitido(() -> maria.listarTodosOsPedidos()));
        verificar("listar todos: funcionário", permitido(() -> func.listarTodosOsPedidos()));
        verificar("listar todos: administrador", permitido(() -> admin.listarTodosOsPedidos()));

        // Avançar status
        verificar("avançar status: cliente NEGADO", !permitido(() -> maria.avancarStatus(1)));
        verificar("avançar status: funcionário", permitido(() -> func.avancarStatus(1)));
        verificar("avançar status: administrador", permitido(() -> admin.avancarStatus(1)));

        // Cancelar pedido
        verificar("cancelar pedido alheio: cliente NEGADO", !permitido(() -> maria.cancelarPedido(2)));
        verificar("cancelar pedido alheio: funcionário", permitido(() -> func.cancelarPedido(2)));
        OrderView outro = maria.fazerPedido("Maria", "Rua A", itens(6, 1), new PixPayment());
        verificar("cancelar pedido próprio: cliente", permitido(() -> maria.cancelarPedido(outro.getId())));
        OrderView outro2 = joao.fazerPedido("João", "Rua B", itens(6, 1), new PixPayment());
        verificar("cancelar pedido alheio: administrador", permitido(() -> admin.cancelarPedido(outro2.getId())));

        // Administração
        verificar("cadastrar produto: cliente NEGADO", !permitido(() -> maria.cadastrarProduto(CategoriaProduto.LANCHE, "X", dinheiro("9"), "y", 1)));
        verificar("cadastrar produto: funcionário NEGADO", !permitido(() -> func.cadastrarProduto(CategoriaProduto.LANCHE, "X", dinheiro("9"), "y", 1)));
        verificar("cadastrar produto: administrador", permitido(() -> admin.cadastrarProduto(CategoriaProduto.LANCHE, "X", dinheiro("9"), "y", 1)));
        verificar("reabastecer: cliente NEGADO", !permitido(() -> maria.reabastecerEstoque(1, 1)));
        verificar("reabastecer: funcionário NEGADO", !permitido(() -> func.reabastecerEstoque(1, 1)));
        verificar("reabastecer: administrador", permitido(() -> admin.reabastecerEstoque(1, 1)));
        verificar("relatório: cliente NEGADO", !permitido(() -> maria.gerarRelatorioVendas()));
        verificar("relatório: funcionário NEGADO", !permitido(() -> func.gerarRelatorioVendas()));
        verificar("relatório: administrador", permitido(() -> admin.gerarRelatorioVendas()));
        verificar("log de auditoria: cliente NEGADO", !permitido(() -> maria.consultarLogAuditoria()));
        verificar("log de auditoria: funcionário NEGADO", !permitido(() -> func.consultarLogAuditoria()));
        verificar("log de auditoria: administrador", permitido(() -> admin.consultarLogAuditoria()));

        // O Proxy registra no log
        int antes = AuditLog.getInstancia().quantidade();
        permitido(() -> maria.gerarRelatorioVendas());
        boolean registrouNegado = false;
        for (int i = antes; i < AuditLog.getInstancia().quantidade(); i++) {
            String linha = AuditLog.getInstancia().getRegistros().get(i).toString();
            registrouNegado |= linha.contains("Proxy") && linha.contains("NEGADO");
        }
        verificar("acesso negado fica registrado no log de auditoria", registrouNegado);

        secao("Facade: a tela só enxerga a interface");
        verificar("o Proxy é um SistemaDelivery (mesma interface da fachada)", maria instanceof SistemaDelivery);
        boolean temAvancar = false;
        for (java.lang.reflect.Method m : OrderView.class.getMethods()) {
            temAvancar |= m.getName().equals("avancarStatus") || m.getName().equals("cancelar");
        }
        verificar("OrderView não expõe avancarStatus() nem cancelar()", !temAvancar);
    }

    // ================================================================== auxiliares

    private static SistemaDelivery novoSistema() {
        return MontadorSistema.montar(new ByteCaptura().stream()); // avisos dos observadores descartados
    }

    private static SistemaDelivery admin(SistemaDelivery s) {
        return perfil(s, "Roberto", Perfil.ADMINISTRADOR);
    }

    private static SistemaDelivery perfil(SistemaDelivery s, String nome, Perfil perfil) {
        return new DeliveryProxy(s, new Usuario(nome, perfil));
    }

    private static BigDecimal dinheiro(String valor) {
        return Moeda.arredondar(new BigDecimal(valor));
    }

    private static List<ItemSolicitado> itens(int... pares) {
        List<ItemSolicitado> lista = new ArrayList<ItemSolicitado>();
        for (int i = 0; i < pares.length; i += 2) {
            lista.add(new ItemSolicitado(pares[i], pares[i + 1]));
        }
        return lista;
    }

    private static int estoqueDe(SistemaDelivery s, int id) {
        for (ItemCardapio linha : s.verCardapio()) {
            if (linha.getProduto().getId() == id) {
                return linha.getDisponivel();
            }
        }
        return -1;
    }

    private static Produto umLanche() {
        return admin(novoSistema()).cadastrarProduto(CategoriaProduto.LANCHE, "Lanche Teste", dinheiro("10"), "pão", 1);
    }

    private static boolean aprovado(PaymentStrategy estrategia, BigDecimal total) {
        return estrategia.processar(total).isAprovado();
    }

    private static boolean todosDe(String cliente, List<OrderView> pedidos) {
        for (OrderView p : pedidos) {
            if (!p.getCliente().equalsIgnoreCase(cliente)) {
                return false;
            }
        }
        return true;
    }

    /** Verdadeiro se a ação passou pelo Proxy (mesmo que outra regra de negócio a tenha recusado depois). */
    private static boolean permitido(Runnable acao) {
        try {
            acao.run();
            return true;
        } catch (AccessDeniedException e) {
            return false;
        } catch (DeliveryException e) {
            return true;
        }
    }

    private static boolean lanca(Class<? extends DeliveryException> tipo, Runnable acao) {
        try {
            acao.run();
            return false;
        } catch (DeliveryException e) {
            return tipo.isInstance(e);
        }
    }

    private static void secao(String titulo) {
        System.out.println();
        System.out.println("--- " + titulo + " ---");
    }

    private static void verificar(String descricao, boolean condicao) {
        total++;
        if (!condicao) {
            falhas++;
        }
        System.out.println((condicao ? "  OK      " : "  FALHOU  ") + descricao);
    }

    /** Captura em memória o que os observadores escrevem na tela. */
    private static final class ByteCaptura {
        private final java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();

        private PrintStream stream() {
            try {
                return new PrintStream((OutputStream) bytes, true, "UTF-8");
            } catch (java.io.UnsupportedEncodingException e) {
                return new PrintStream((OutputStream) bytes, true);
            }
        }

        private String texto() {
            try {
                return bytes.toString("UTF-8");
            } catch (java.io.UnsupportedEncodingException e) {
                return bytes.toString();
            }
        }
    }
}
