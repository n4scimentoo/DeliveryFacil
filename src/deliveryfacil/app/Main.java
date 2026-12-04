package deliveryfacil.app;

import java.io.PrintStream;

/**
 * Ponto de entrada do DeliveryFácil.
 *
 * <p>No Eclipse: botão direito nesta classe -> Run As -> Java Application.</p>
 */
public final class Main {

    private Main() {
        // classe de inicialização: não deve ser instanciada
    }

    public static void main(String[] args) {
        PrintStream saida = System.out;
        LeitorConsole leitor = new LeitorConsole(System.in, saida);
        try {
            new TelaInicial(leitor, saida).executar();
        } catch (EntradaEncerradaException e) {
            saida.println("\nEntrada encerrada. Até logo!");
        }
    }
}
