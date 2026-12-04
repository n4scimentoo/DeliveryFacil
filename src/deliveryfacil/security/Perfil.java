package deliveryfacil.security;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Perfis de acesso e o que cada um pode fazer (a tabela de permissões do sistema).
 *
 * <p>Concentrar a tabela aqui mantém o Proxy sem {@code if} por perfil: ele só pergunta
 * {@code perfil.permite(permissao)} (GRASP Protected Variations).</p>
 */
public enum Perfil {

    CLIENTE("Cliente", EnumSet.of(
            Permissao.VER_CARDAPIO,
            Permissao.FAZER_PEDIDO,
            Permissao.CONSULTAR_PEDIDOS_PROPRIOS,
            Permissao.CANCELAR_PEDIDOS_PROPRIOS)),

    FUNCIONARIO("Funcionário", EnumSet.of(
            Permissao.VER_CARDAPIO,
            Permissao.FAZER_PEDIDO,
            Permissao.FAZER_PEDIDO_PARA_OUTROS,
            Permissao.CONSULTAR_PEDIDOS_PROPRIOS,
            Permissao.CONSULTAR_PEDIDOS_DE_TODOS,
            Permissao.CANCELAR_PEDIDOS_PROPRIOS,
            Permissao.CANCELAR_QUALQUER_PEDIDO,
            Permissao.LISTAR_TODOS_PEDIDOS,
            Permissao.AVANCAR_STATUS)),

    ADMINISTRADOR("Administrador", EnumSet.allOf(Permissao.class));

    private final String rotulo;
    private final Set<Permissao> permissoes;

    Perfil(String rotulo, Set<Permissao> permissoes) {
        this.rotulo = rotulo;
        this.permissoes = Collections.unmodifiableSet(permissoes);
    }

    public String getRotulo() {
        return rotulo;
    }

    public boolean permite(Permissao permissao) {
        return permissoes.contains(permissao);
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
