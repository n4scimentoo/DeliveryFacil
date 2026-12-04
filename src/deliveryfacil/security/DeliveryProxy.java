package deliveryfacil.security;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.audit.AuditRecord;
import deliveryfacil.domain.OrderView;
import deliveryfacil.exception.AccessDeniedException;
import deliveryfacil.facade.ItemCardapio;
import deliveryfacil.facade.ItemSolicitado;
import deliveryfacil.facade.SistemaDelivery;
import deliveryfacil.payment.PaymentStrategy;
import deliveryfacil.product.CategoriaProduto;
import deliveryfacil.product.Produto;

/**
 * ============================================================
 *  PADRÃO: PROXY  (estrutural) - Proxy de Proteção
 * ============================================================
 * ONDE: entre a interface de console e a {@code DeliveryFacade}.
 *
 * POR QUÊ: o sistema precisa controlar quem pode fazer o quê (um cliente não pode cancelar
 *       o pedido de outro nem ver o relatório de vendas). Colocar esses {@code if}s dentro
 *       da fachada misturaria segurança com regras de negócio, e colocá-los na tela os
 *       espalharia. O Proxy tem a MESMA interface da fachada, confere a permissão do usuário
 *       e só então repassa a chamada ao objeto real.
 *
 * PAPÉIS:
 *   Subject     -> SistemaDelivery (interface)
 *   RealSubject -> DeliveryFacade
 *   Proxy       -> DeliveryProxy (esta classe: guarda uma referência ao real + o usuário logado)
 *
 * Toda decisão (permitida ou negada) é registrada no {@link AuditLog}.
 */
public class DeliveryProxy implements SistemaDelivery {

    private static final String ORIGEM = "Proxy";

    private final SistemaDelivery real;   // [PROXY] referência ao objeto real
    private final Usuario usuario;        // quem está usando o sistema
    private final AuditLog log = AuditLog.getInstancia();

    public DeliveryProxy(SistemaDelivery real, Usuario usuario) {
        this.real = real;
        this.usuario = usuario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    // ------------------------------------------------------------------ cardápio

    @Override
    public List<ItemCardapio> verCardapio() {
        exigir(Permissao.VER_CARDAPIO, false);
        return real.verCardapio();
    }

    // ------------------------------------------------------------------- pedidos

    @Override
    public OrderView fazerPedido(String cliente, String endereco, List<ItemSolicitado> itens,
                                      PaymentStrategy pagamento) {
        exigir(Permissao.FAZER_PEDIDO, false);
        if (usuario.ehDono(cliente)) {
            log.registrar(ORIGEM, "PERMITIDO | " + usuario + " -> " + Permissao.FAZER_PEDIDO.getDescricao());
        } else {
            // cliente só pode pedir em seu próprio nome; funcionário e administrador podem pedir por outros
            exigir(Permissao.FAZER_PEDIDO_PARA_OUTROS, true);
        }
        return real.fazerPedido(cliente, endereco, itens, pagamento);
    }

    @Override
    public OrderView consultarPedido(int idPedido) {
        OrderView pedido = real.consultarPedido(idPedido);
        exigirDono(Permissao.CONSULTAR_PEDIDOS_PROPRIOS, Permissao.CONSULTAR_PEDIDOS_DE_TODOS,
                pedido.getCliente(), "consultar o pedido #" + idPedido);
        return pedido;
    }

    @Override
    public List<OrderView> listarPedidosDoCliente(String cliente) {
        exigirDono(Permissao.CONSULTAR_PEDIDOS_PROPRIOS, Permissao.CONSULTAR_PEDIDOS_DE_TODOS,
                cliente, "consultar os pedidos de " + cliente);
        return real.listarPedidosDoCliente(cliente);
    }

    @Override
    public List<OrderView> listarTodosOsPedidos() {
        exigir(Permissao.LISTAR_TODOS_PEDIDOS, true);
        return real.listarTodosOsPedidos();
    }

    @Override
    public OrderView cancelarPedido(int idPedido) {
        OrderView pedido = real.consultarPedido(idPedido);
        exigirDono(Permissao.CANCELAR_PEDIDOS_PROPRIOS, Permissao.CANCELAR_QUALQUER_PEDIDO,
                pedido.getCliente(), "cancelar o pedido #" + idPedido);
        return real.cancelarPedido(idPedido);
    }

    @Override
    public OrderView avancarStatus(int idPedido) {
        exigir(Permissao.AVANCAR_STATUS, true);
        return real.avancarStatus(idPedido);
    }

    // ------------------------------------------------------- administração

    @Override
    public Produto cadastrarProduto(CategoriaProduto categoria, String nome, BigDecimal preco, String detalhe,
                                    int estoqueInicial) {
        exigir(Permissao.CADASTRAR_PRODUTO, true);
        return real.cadastrarProduto(categoria, nome, preco, detalhe, estoqueInicial);
    }

    @Override
    public void reabastecerEstoque(int idProduto, int quantidade) {
        exigir(Permissao.REABASTECER_ESTOQUE, true);
        real.reabastecerEstoque(idProduto, quantidade);
    }

    @Override
    public String gerarRelatorioVendas() {
        exigir(Permissao.VER_RELATORIO_VENDAS, true);
        return real.gerarRelatorioVendas();
    }

    @Override
    public List<AuditRecord> consultarLogAuditoria() {
        exigir(Permissao.VER_LOG_AUDITORIA, true);
        return new ArrayList<AuditRecord>(real.consultarLogAuditoria());
    }

    // ------------------------------------------------------ verificação de acesso

    /** Exige que o perfil tenha a permissão; caso contrário, nega e registra no log. */
    private void exigir(Permissao permissao, boolean registrarPermitido) {
        if (usuario.getPerfil().permite(permissao)) {
            if (registrarPermitido) {
                log.registrar(ORIGEM, "PERMITIDO | " + usuario + " -> " + permissao.getDescricao());
            }
            return;
        }
        negar(permissao.getDescricao());
    }

    /**
     * Regra "só os seus": quem tem a permissão {@code qualquer} pode agir sobre qualquer recurso;
     * quem só tem a {@code propria} pode agir apenas se for o dono.
     */
    private void exigirDono(Permissao propria, Permissao qualquer, String donoDoRecurso, String acao) {
        if (usuario.getPerfil().permite(qualquer)
                || (usuario.getPerfil().permite(propria) && usuario.ehDono(donoDoRecurso))) {
            log.registrar(ORIGEM, "PERMITIDO | " + usuario + " -> " + acao);
            return;
        }
        negar(acao);
    }

    private void negar(String acao) {
        log.registrar(ORIGEM, "NEGADO    | " + usuario + " tentou " + acao);
        throw new AccessDeniedException("O perfil " + usuario.getPerfil().getRotulo() + " (" + usuario.getNome()
                + ") não tem permissão para " + acao + ".");
    }
}
