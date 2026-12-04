package deliveryfacil.app;

import java.io.PrintStream;
import java.util.EnumMap;
import java.util.Map;

import deliveryfacil.facade.SistemaDelivery;
import deliveryfacil.security.DeliveryProxy;
import deliveryfacil.security.Perfil;
import deliveryfacil.security.Usuario;
import deliveryfacil.util.Texto;

/**
 * Tela inicial: escolher o perfil de acesso (Cliente, Funcionário ou Administrador)
 * ou executar a demonstração automática dos seis padrões.
 */
public class TelaInicial {

    private final LeitorConsole leitor;
    private final PrintStream saida;
    private final Map<Perfil, String> nomesSugeridos = new EnumMap<>(Perfil.class);

    public TelaInicial(LeitorConsole leitor, PrintStream saida) {
        this.leitor = leitor;
        this.saida = saida;
        nomesSugeridos.put(Perfil.CLIENTE, "Maria");
        nomesSugeridos.put(Perfil.FUNCIONARIO, "Carla");
        nomesSugeridos.put(Perfil.ADMINISTRADOR, "Roberto");
    }

    public void executar() {
        // um único sistema para todas as sessões manuais; a demonstração monta o seu próprio
        SistemaDelivery sistema = MontadorSistema.montar(saida);
        Perfil[] perfis = Perfil.values();
        int opcaoDemonstracao = perfis.length + 1;

        while (true) {
            imprimirMenu(perfis, opcaoDemonstracao);
            int escolha = leitor.lerInteiro("Escolha uma opção: ");
            if (escolha == 0) {
                saida.println("\nAté logo!");
                return;
            }
            if (escolha == opcaoDemonstracao) {
                new Demonstracao(leitor, saida).executar();
            } else if (escolha >= 1 && escolha <= perfis.length) {
                entrar(sistema, perfis[escolha - 1]);
            } else {
                saida.println("\n   Opção inválida.");
            }
        }
    }

    private void imprimirMenu(Perfil[] perfis, int opcaoDemonstracao) {
        saida.println();
        saida.println(Texto.linha('=', 56));
        saida.println(" DELIVERYFÁCIL - Pedidos de delivery de comida");
        saida.println(Texto.linha('=', 56));
        for (int i = 0; i < perfis.length; i++) {
            saida.println("   " + (i + 1) + " - Entrar como " + perfis[i].getRotulo());
        }
        saida.println("   " + opcaoDemonstracao + " - Demonstração automática dos 6 padrões");
        saida.println("   0 - Sair");
        saida.println(Texto.linha('-', 56));
    }

    private void entrar(SistemaDelivery sistema, Perfil perfil) {
        String nome = leitor.lerTexto("Seu nome", nomesSugeridos.get(perfil));
        Usuario usuario = new Usuario(nome, perfil);
        // [PROXY] a partir daqui, tudo o que o usuário fizer passa pela verificação de permissão
        SistemaDelivery acesso = new DeliveryProxy(sistema, usuario);
        new MenuSistema(acesso, usuario, leitor, saida).executar();
    }
}
