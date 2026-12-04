package deliveryfacil.app;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import deliveryfacil.audit.AuditLog;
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
import deliveryfacil.product.CategoriaProduto;
import deliveryfacil.product.Produto;
import deliveryfacil.security.DeliveryProxy;
import deliveryfacil.security.Perfil;
import deliveryfacil.security.Usuario;
import deliveryfacil.util.Moeda;
import deliveryfacil.util.Texto;

/**
 * Demonstração automática: percorre os seis padrões em sequência (criacionais, estruturais e
 * comportamentais), explicando na tela o que cada um faz e mostrando o resultado real.
 *
 * <p>Usa um sistema novo (independente do uso manual), então sempre começa do mesmo estado.</p>
 */
public class Demonstracao {

    private static final int LARGURA = 80;

    private final PrintStream saida;
    private final LeitorConsole leitor;
    private final AuditLog log = AuditLog.getInstancia();

    public Demonstracao(LeitorConsole leitor, PrintStream saida) {
        this.leitor = leitor;
        this.saida = saida;
    }

    public void executar() {
        int logInicial = log.quantidade();
        SistemaDelivery sistema = MontadorSistema.montar(saida);

        // cada pessoa usa o sistema por meio do seu próprio Proxy
        SistemaDelivery admin = comPerfil(sistema, "Roberto", Perfil.ADMINISTRADOR);
        SistemaDelivery funcionaria = comPerfil(sistema, "Carla", Perfil.FUNCIONARIO);
        SistemaDelivery maria = comPerfil(sistema, "Maria", Perfil.CLIENTE);
        SistemaDelivery joao = comPerfil(sistema, "João", Perfil.CLIENTE);

        introducao();
        singleton();
        factoryMethod(admin);
        facade(maria);
        proxy(maria, joao, funcionaria, admin);
        strategy(maria, admin);
        observer(funcionaria, admin);
        encerramento(logInicial);
    }

    // ===================================================================== introdução

    private void introducao() {
        saida.println();
        saida.println(Texto.linha('#', LARGURA));
        saida.println("  DEMONSTRAÇÃO AUTOMÁTICA - OS 6 PADRÕES DE PROJETO DO DELIVERYFÁCIL");
        saida.println(Texto.linha('#', LARGURA));
        saida.println("  Criacionais ..... 1) Singleton    2) Factory Method");
        saida.println("  Estruturais ..... 3) Facade       4) Proxy");
        saida.println("  Comportamentais . 5) Strategy     6) Observer");
        saida.println();
        saida.println("  Personagens: Roberto (Administrador), Carla (Funcionária),");
        saida.println("               Maria e João (Clientes).");
        saida.println("  As linhas [CLIENTE], [COZINHA] e [ENTREGAS] são avisos do padrão Observer,");
        saida.println("  que reage a cada mudança de status de um pedido.");
        leitor.pausar();
    }

    // ===================================================================== 1) Singleton

    private void singleton() {
        cabecalho(1, "SINGLETON", "criacional",
                "AuditLog (auditoria/AuditLog.java)",
                "todas as partes precisam escrever no MESMO log; só pode existir uma instância.");

        passo("Pedindo a instância do log duas vezes, em pontos diferentes do código:");
        AuditLog a = AuditLog.getInstancia();
        AuditLog b = AuditLog.getInstancia();
        resultado("a = AuditLog@" + Integer.toHexString(System.identityHashCode(a)));
        resultado("b = AuditLog@" + Integer.toHexString(System.identityHashCode(b)));
        resultado("a == b ? " + (a == b) + "   (é o mesmo objeto)");
        resultado("O construtor é private: 'new AuditLog()' nem compila fora da classe.");

        passo("Escrevendo pela referência 'a' e lendo pela referência 'b':");
        a.registrar("Demonstração", "Evento escrito pela referência 'a'");
        List<AuditRecord> registros = b.getRegistros();
        resultado("Último registro lido por 'b': " + registros.get(registros.size() - 1));

        explicar("Nas próximas etapas, fábrica, estoque, pagamento, observadores, fachada e proxy",
                "vão escrever neste mesmo log, e o administrador o lerá no final.");
        leitor.pausar();
    }

    // ===================================================================== 2) Factory Method

    private void factoryMethod(SistemaDelivery admin) {
        cabecalho(2, "FACTORY METHOD", "criacional",
                "ProductFactory + SnackFactory/DrinkFactory/DessertFactory (pacote produto)",
                "criar produtos de tipos diferentes sem espalhar 'new' e 'switch' pelo código.");

        passo("O administrador cadastra 3 produtos. A chamada é a MESMA; só muda a categoria:");
        int marca = log.quantidade();
        List<Produto> criados = new ArrayList<>();
        criados.add(admin.cadastrarProduto(CategoriaProduto.LANCHE, "X-Frango", new BigDecimal("26.00"),
                "frango desfiado, alface, maionese", 10));
        criados.add(admin.cadastrarProduto(CategoriaProduto.BEBIDA, "Suco de Uva", new BigDecimal("8.00"), "400", 15));
        criados.add(admin.cadastrarProduto(CategoriaProduto.SOBREMESA, "Torta de Limão", new BigDecimal("12.00"),
                "fatia", 5));

        passo("Cada fábrica devolveu um objeto de uma subclasse diferente de Produto:");
        for (Produto p : criados) {
            resultado(String.format("%-14s -> %-9s | %-34s | preparo: %2d min", p.getNome(),
                    p.getClass().getSimpleName(), p.getDescricaoDetalhada(), p.getTempoPreparoMinutos()));
        }
        explicar("O tempo de preparo vem de cada subclasse (polimorfismo), e os construtores dos",
                "produtos são package-private: só as fábricas conseguem criar produtos.");

        passo("A fábrica também valida os dados do seu tipo. Cadastrando bebida com volume 'abc':");
        tentar("Roberto cadastra bebida com volume inválido", () ->
                admin.cadastrarProduto(CategoriaProduto.BEBIDA, "Suco Teste", new BigDecimal("5.00"), "abc", 1));

        passo("Eventos registrados no log pela fábrica nesta etapa:");
        mostrarLog(marca, "Fábrica de Produtos");
        leitor.pausar();
    }

    // ===================================================================== 3) Facade

    private void facade(SistemaDelivery maria) {
        cabecalho(3, "FACADE", "estrutural",
                "DeliveryFacade (fachada/DeliveryFacade.java), usada pela interface de console",
                "a tela precisa de poucas chamadas, sem conhecer estoque, pagamento e pedidos por dentro.");

        explicar("Sem a fachada, a tela chamaria em ordem: cardápio, pedido, estoque.reservar,",
                "estratégia.processar, estoque.devolver (se falhar), gerenciador.registrar, observadores...",
                "Com a fachada, a tela faz UMA chamada. Maria pede 2 X-Burguer + 1 Refrigerante, paga no PIX:");

        int marca = log.quantidade();
        passo("maria.fazerPedido(\"Maria\", endereço, itens, new PixPayment())");
        OrderView pedido = maria.fazerPedido("Maria", "Rua das Flores, 120 - Pituba",
                itens(1, 2, 4, 1), new PixPayment());
        saida.println();
        saida.println(pedido.detalhar());

        passo("O que a fachada coordenou por dentro (tudo isso saiu de UMA chamada):");
        mostrarLog(marca, null);
        explicar("Veja que quem escreveu no log foi: Proxy, Facade, Estoque, Pagamento e os observadores.");
        leitor.pausar();
    }

    // ===================================================================== 4) Proxy

    private void proxy(SistemaDelivery maria, SistemaDelivery joao, SistemaDelivery carla, SistemaDelivery roberto) {
        cabecalho(4, "PROXY (de proteção)", "estrutural",
                "DeliveryProxy (seguranca/DeliveryProxy.java), entre a tela e a fachada",
                "controlar quem pode fazer o quê (cliente não cancela pedido alheio nem vê relatório).");

        explicar("O Proxy implementa a mesma interface da fachada (SistemaDelivery), confere o perfil",
                "do usuário e só então repassa a chamada. A tela nem percebe que ele existe.");

        int marca = log.quantidade();
        passo("João faz o próprio pedido (permitido: é em nome dele). X-Salada + Pudim, cartão:");
        OrderView pedidoJoao = joao.fazerPedido("João", "Av. Sete de Setembro, 45 - Barra",
                itens(2, 1, 7, 1), new CardPayment("4111 1111 1111 1234"));
        resultado("Pedido #" + pedidoJoao.getId() + " criado para " + pedidoJoao.getCliente() + ".");
        int idJoao = pedidoJoao.getId();

        passo("Maria (Cliente) tenta o que NÃO pode:");
        tentar("Maria consulta o pedido #" + idJoao + " (de João)", () -> maria.consultarPedido(idJoao));
        tentar("Maria cancela o pedido #" + idJoao + " (de João)", () -> maria.cancelarPedido(idJoao));
        tentar("Maria faz um pedido em nome de João", () ->
                maria.fazerPedido("João", "Rua X", itens(6, 1), new PixPayment()));
        tentar("Maria lista todos os pedidos", () -> maria.listarTodosOsPedidos());
        tentar("Maria avança o status de um pedido", () -> maria.avancarStatus(1));
        tentar("Maria cadastra um produto", () ->
                maria.cadastrarProduto(CategoriaProduto.LANCHE, "X-Teste", new BigDecimal("10"), "pão", 1));
        tentar("Maria reabastece o estoque", () -> maria.reabastecerEstoque(1, 5));
        tentar("Maria vê o relatório de vendas", () -> maria.gerarRelatorioVendas());
        tentar("Maria vê o log de auditoria", () -> maria.consultarLogAuditoria());

        passo("Maria (Cliente) faz o que PODE:");
        tentar("Maria consulta o próprio pedido #1", () -> maria.consultarPedido(1));
        tentar("Maria vê o cardápio", () -> maria.verCardapio());

        passo("Carla (Funcionária) vê tudo dos pedidos, mas não administra o sistema:");
        tentar("Carla lista todos os pedidos", () -> carla.listarTodosOsPedidos());
        tentar("Carla consulta o pedido #" + idJoao + " (de João)", () -> carla.consultarPedido(idJoao));
        tentar("Carla cadastra um produto", () ->
                carla.cadastrarProduto(CategoriaProduto.LANCHE, "X-Teste", new BigDecimal("10"), "pão", 1));
        tentar("Carla vê o relatório de vendas", () -> carla.gerarRelatorioVendas());

        passo("Roberto (Administrador) pode tudo:");
        tentar("Roberto reabastece o estoque do Brownie (+5)", () -> roberto.reabastecerEstoque(8, 5));
        tentar("Roberto vê o relatório de vendas", () -> roberto.gerarRelatorioVendas());
        tentar("Roberto vê o log de auditoria", () -> roberto.consultarLogAuditoria());

        passo("Cada decisão do Proxy ficou registrada no log:");
        mostrarLog(marca, "Proxy");
        leitor.pausar();
    }

    // ===================================================================== 5) Strategy

    private void strategy(SistemaDelivery maria, SistemaDelivery admin) {
        cabecalho(5, "STRATEGY", "comportamental",
                "PaymentStrategy + PixPayment/CardPayment/CashPayment (pacote pagamento)",
                "cobrar de formas diferentes sem um 'if' gigante; cada regra fica em sua classe.");

        explicar("Mesmo pedido, várias formas de pagar: 1 X-Burguer + 1 Suco Natural = R$ 31,00",
                "+ entrega de R$ 6,00 = R$ 37,00. A fachada chama estrategia.processar(total) sem saber qual é.");
        passo("Estoque do X-Burguer antes das tentativas: " + estoqueDe(admin, 1) + " un.");

        pagar(maria, "Cartão final 0000 (a operadora recusa)", new CardPayment("4111 1111 1111 0000"));
        pagar(maria, "Cartão com 15 dígitos (inválido)", new CardPayment("411111111111123"));
        pagar(maria, "Dinheiro: R$ 20,00 (não cobre o total)", new CashPayment(new BigDecimal("20.00")));
        passo("Estoque do X-Burguer depois dos 3 pagamentos recusados: " + estoqueDe(admin, 1)
                + " un. (o estoque reservado foi devolvido)");

        pagar(maria, "Cartão válido", new CardPayment("5555 4444 3333 2222"));
        pagar(maria, "Dinheiro: R$ 50,00 (com troco)", new CashPayment(new BigDecimal("50.00")));
        pagar(maria, "PIX (5% de desconto sobre itens + entrega)", new PixPayment());

        explicar("Para criar o pagamento por 'Vale-refeição', bastaria uma nova classe que",
                "implemente PaymentStrategy: a fachada e o restante do sistema não mudam.");
        leitor.pausar();
    }

    private void pagar(SistemaDelivery cliente, String rotulo, PaymentStrategy estrategia) {
        passo(rotulo + ":");
        try {
            OrderView pedido = cliente.fazerPedido("Maria", "Rua das Flores, 120 - Pituba",
                    itens(1, 1, 5, 1), estrategia);
            resultado(String.format("APROVADO | pedido #%d | bruto %s | desconto %s | pago %s | troco %s",
                    pedido.getId(), Moeda.formatar(pedido.getTotalBruto()), Moeda.formatar(pedido.getDesconto()),
                    Moeda.formatar(pedido.getTotalPago()), Moeda.formatar(pedido.getTroco())));
        } catch (PaymentRefusedException e) {
            resultado("RECUSADO | " + e.getMessage());
        }
    }

    // ===================================================================== 6) Observer

    private void observer(SistemaDelivery carla, SistemaDelivery admin) {
        cabecalho(6, "OBSERVER", "comportamental",
                "OrderObserver + Cliente/Cozinha/Entregas/SalesReport (pacote observador)",
                "avisar várias partes a cada mudança de status, sem o Pedido conhecer cada uma.");

        explicar("O Pedido só conhece a interface OrderObserver. Os 4 interessados estão inscritos",
                "e reagem de formas diferentes ao mesmo evento. Carla avança o pedido #1 (Maria):");
        for (int i = 0; i < 4; i++) {
            saida.println();
            OrderView p = carla.avancarStatus(1);
            resultado("pedido #1 agora está: " + p.getStatus().getRotulo());
        }

        passo("Cancelamento: o pedido #4 (Maria, dinheiro) está Recebido, então pode ser cancelado.");
        saida.println("    Estoque do X-Burguer antes: " + estoqueDe(admin, 1) + " un.");
        saida.println();
        carla.cancelarPedido(4);
        saida.println();
        resultado("Estoque do X-Burguer depois: " + estoqueDe(admin, 1) + " un. (devolvido)");

        passo("O pedido #1 já foi entregue: cancelar deve ser recusado.");
        tentar("Carla cancela o pedido #1 (Entregue)", () -> carla.cancelarPedido(1));

        passo("O SalesReport também é um observador: ficou atualizado sozinho.");
        saida.println();
        saida.println(admin.gerarRelatorioVendas());
        leitor.pausar();
    }

    // ===================================================================== encerramento

    private void encerramento(int logInicial) {
        List<AuditRecord> todos = log.getRegistros();
        Map<String, Integer> porOrigem = new TreeMap<>();
        for (int i = logInicial; i < todos.size(); i++) {
            String origem = todos.get(i).getOrigem();
            Integer atual = porOrigem.get(origem);
            porOrigem.put(origem, atual == null ? 1 : atual + 1);
        }

        saida.println();
        saida.println(Texto.linha('#', LARGURA));
        saida.println("  FIM DA DEMONSTRAÇÃO");
        saida.println(Texto.linha('#', LARGURA));
        saida.println("  O Singleton recebeu " + (todos.size() - logInicial) + " registros, vindos de "
                + porOrigem.size() + " origens diferentes:");
        for (Map.Entry<String, Integer> e : porOrigem.entrySet()) {
            saida.printf("     %-22s %3d registro(s)%n", e.getKey(), e.getValue());
        }
        saida.println();
        saida.println("  Padrões: Singleton, Factory Method, Facade, Proxy, Strategy e Observer.");
        saida.println("  Agora você pode entrar com um perfil e testar o sistema manualmente.");
    }

    // ===================================================================== auxiliares

    private SistemaDelivery comPerfil(SistemaDelivery sistema, String nome, Perfil perfil) {
        return new DeliveryProxy(sistema, new Usuario(nome, perfil));
    }

    /** Monta a lista de itens a partir de pares (código do produto, quantidade). */
    private static List<ItemSolicitado> itens(int... paresCodigoQuantidade) {
        List<ItemSolicitado> lista = new ArrayList<>();
        for (int i = 0; i < paresCodigoQuantidade.length; i += 2) {
            lista.add(new ItemSolicitado(paresCodigoQuantidade[i], paresCodigoQuantidade[i + 1]));
        }
        return lista;
    }

    private int estoqueDe(SistemaDelivery sistema, int idProduto) {
        for (ItemCardapio linha : sistema.verCardapio()) {
            if (linha.getProduto().getId() == idProduto) {
                return linha.getDisponivel();
            }
        }
        return 0;
    }

    /** Executa uma ação e mostra se foi permitida, negada pelo Proxy ou recusada por outra regra. */
    private void tentar(String descricao, Runnable acao) {
        try {
            acao.run();
            resultado("PERMITIDO | " + descricao);
        } catch (AccessDeniedException e) {
            resultado("NEGADO    | " + descricao);
            saida.println("                 " + e.getMessage());
        } catch (DeliveryException e) {
            resultado("RECUSADO  | " + descricao);
            saida.println("                 " + e.getMessage());
        }
    }

    /** Mostra os registros do log a partir da posição {@code marca}, opcionalmente só de uma origem. */
    private void mostrarLog(int marca, String origem) {
        List<AuditRecord> registros = log.getRegistros();
        for (int i = marca; i < registros.size(); i++) {
            AuditRecord r = registros.get(i);
            if (origem == null || origem.equals(r.getOrigem())) {
                saida.println("    | " + r);
            }
        }
    }

    private void cabecalho(int numero, String padrao, String categoria, String onde, String porque) {
        saida.println();
        saida.println(Texto.linha('=', LARGURA));
        saida.println(" PADRÃO " + numero + "/6: " + padrao + "  (" + categoria + ")");
        saida.println(Texto.linha('=', LARGURA));
        saida.println(" Onde ...: " + onde);
        saida.println(" Por quê : " + porque);
        saida.println(Texto.linha('-', LARGURA));
    }

    private void passo(String texto) {
        saida.println();
        saida.println(" >> " + texto);
    }

    private void resultado(String texto) {
        saida.println("    => " + texto);
    }

    private void explicar(String... linhas) {
        saida.println();
        for (String linha : linhas) {
            saida.println("    " + linha);
        }
    }
}
