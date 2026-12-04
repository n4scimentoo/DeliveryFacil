package deliveryfacil.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

import deliveryfacil.exception.InvalidDataException;

/**
 * Utilitário para valores monetários.
 *
 * <p>Todo dinheiro do sistema usa {@link BigDecimal} com 2 casas decimais
 * (arredondamento HALF_UP), evitando os erros de precisão do {@code double}.</p>
 */
public final class Moeda {

    private static final Locale PT_BR = new Locale("pt", "BR");

    private Moeda() {
        // classe utilitária: não deve ser instanciada
    }

    /** Arredonda para 2 casas decimais. */
    public static BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    /** Formata como "R$ 1.234,56". */
    public static String formatar(BigDecimal valor) {
        return String.format(PT_BR, "R$ %,.2f", valor);
    }

    /** Converte texto digitado ("12,50", "12.50", "R$ 1.234,56") em valor monetário. */
    public static BigDecimal converter(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new InvalidDataException("Valor monetário não informado.");
        }
        String limpo = texto.trim().replace("R$", "").replace(" ", "");
        if (limpo.contains(",")) {
            // formato brasileiro: ponto separa milhar e vírgula separa os centavos
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            return arredondar(new BigDecimal(limpo));
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Valor inválido: \"" + texto + "\".");
        }
    }
}
