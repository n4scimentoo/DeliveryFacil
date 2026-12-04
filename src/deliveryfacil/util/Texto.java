package deliveryfacil.util;

/** Pequenos auxiliares de texto para a interface de console. */
public final class Texto {

    private Texto() {
        // classe utilitária
    }

    /** Repete um caractere {@code vezes} vezes (ex.: linhas separadoras). */
    public static String linha(char caractere, int vezes) {
        StringBuilder sb = new StringBuilder(vezes);
        for (int i = 0; i < vezes; i++) {
            sb.append(caractere);
        }
        return sb.toString();
    }

    /** Verdadeiro se o texto é nulo ou só tem espaços. */
    public static boolean vazio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
