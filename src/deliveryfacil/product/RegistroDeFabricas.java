package deliveryfacil.product;

import java.util.EnumMap;
import java.util.Map;

import deliveryfacil.exception.InvalidDataException;

/**
 * Guarda a fábrica de cada categoria e entrega a certa quando alguém pede.
 *
 * <p>É um {@code Map}: trocar o {@code switch (categoria)} por uma busca na tabela
 * é o que mantém o resto do sistema livre de condicionais por tipo de produto.</p>
 *
 * <p>GRASP: Fabricação Pura (não existe no domínio do restaurante, existe para
 * manter baixo acoplamento e alta coesão).</p>
 */
public class RegistroDeFabricas {

    private final Map<CategoriaProduto, ProductFactory> fabricas = new EnumMap<>(CategoriaProduto.class);

    public void registrar(ProductFactory fabrica) {
        fabricas.put(fabrica.getCategoria(), fabrica);
    }

    public ProductFactory obter(CategoriaProduto categoria) {
        ProductFactory fabrica = fabricas.get(categoria);
        if (fabrica == null) {
            throw new InvalidDataException("Não há fábrica registrada para a categoria " + categoria + ".");
        }
        return fabrica;
    }
}
