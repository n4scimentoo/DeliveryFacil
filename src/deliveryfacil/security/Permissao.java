package deliveryfacil.security;

/** Cada operação protegida pelo Proxy corresponde a uma permissão. */
public enum Permissao {

    VER_CARDAPIO("ver o cardápio"),
    FAZER_PEDIDO("fazer pedido"),
    FAZER_PEDIDO_PARA_OUTROS("fazer pedido em nome de outro cliente"),
    CONSULTAR_PEDIDOS_PROPRIOS("consultar os próprios pedidos"),
    CONSULTAR_PEDIDOS_DE_TODOS("consultar pedidos de outros clientes"),
    CANCELAR_PEDIDOS_PROPRIOS("cancelar os próprios pedidos"),
    CANCELAR_QUALQUER_PEDIDO("cancelar pedido de outro cliente"),
    LISTAR_TODOS_PEDIDOS("listar todos os pedidos"),
    AVANCAR_STATUS("avançar o status de pedidos"),
    CADASTRAR_PRODUTO("cadastrar produto"),
    REABASTECER_ESTOQUE("reabastecer o estoque"),
    VER_RELATORIO_VENDAS("ver o relatório de vendas"),
    VER_LOG_AUDITORIA("ver o log de auditoria");

    private final String descricao;

    Permissao(String descricao) {
        this.descricao = descricao;
    }

    /** Texto usado na mensagem de acesso negado ("... não pode <descricao>"). */
    public String getDescricao() {
        return descricao;
    }
}
