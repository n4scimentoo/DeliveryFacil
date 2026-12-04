package deliveryfacil.app;

import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Scanner;

import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.util.Moeda;

/**
 * Leitura de dados digitados pelo usuário. Responsabilidade única: ler e validar o formato
 * básico (número, valor, sim/não), repetindo a pergunta até receber algo válido.
 */
public class LeitorConsole {

    private final Scanner scanner;
    private final PrintStream saida;

    public LeitorConsole(InputStream entrada, PrintStream saida) {
        this.scanner = new Scanner(entrada);
        this.saida = saida;
    }

    /** Lê uma linha de texto (sem espaços nas pontas). */
    public String lerTexto(String pergunta) {
        saida.print(pergunta);
        if (!scanner.hasNextLine()) {
            throw new EntradaEncerradaException();
        }
        return scanner.nextLine().trim();
    }

    /** Sobrecarga: se o usuário só apertar ENTER, devolve o valor padrão. */
    public String lerTexto(String pergunta, String padrao) {
        String texto = lerTexto(pergunta + " [" + padrao + "]: ");
        return texto.isEmpty() ? padrao : texto;
    }

    /** Lê um número inteiro; repete a pergunta se o texto não for um número. */
    public int lerInteiro(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                saida.println("   Digite apenas números inteiros.");
            }
        }
    }

    /** Lê um valor em reais ("12,50" ou "12.50"); repete a pergunta se for inválido. */
    public BigDecimal lerValor(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta);
            try {
                return Moeda.converter(texto);
            } catch (InvalidDataException e) {
                saida.println("   " + e.getMessage());
            }
        }
    }

    /** Pergunta sim/não (aceita s, sim, n, não). */
    public boolean confirmar(String pergunta) {
        while (true) {
            String texto = lerTexto(pergunta + " (s/n): ").toLowerCase();
            if (texto.equals("s") || texto.equals("sim")) {
                return true;
            }
            if (texto.equals("n") || texto.equals("nao") || texto.equals("não")) {
                return false;
            }
            saida.println("   Responda com s ou n.");
        }
    }

    /** Espera o ENTER. Se a entrada acabou, simplesmente continua. */
    public void pausar() {
        try {
            lerTexto("\n   [ENTER para continuar] ");
        } catch (EntradaEncerradaException e) {
            saida.println();
        }
    }
}
