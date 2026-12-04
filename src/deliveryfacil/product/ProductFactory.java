package deliveryfacil.product;

import java.math.BigDecimal;

import deliveryfacil.audit.AuditLog;
import deliveryfacil.exception.InvalidDataException;
import deliveryfacil.util.SequenciaId;
import deliveryfacil.util.Texto;

/**
 * ============================================================
 *  PADRÃO: FACTORY METHOD  (criacional)
 * ============================================================
 * ONDE: criação dos produtos do cardápio (Lanche, Bebida, Sobremesa).
 *
 * POR QUÊ: o sistema precisa criar produtos de tipos diferentes, cada um com
 *       dados próprios, sem espalhar {@code new} e {@code switch} pelo código.
 *       Quem pede um produto só conhece esta classe abstrata; a subclasse
 *       decide qual objeto concreto instanciar.
 *
 * PAPÉIS:
 *   Creator          -> ProductFactory (esta classe abstrata)
 *   Concrete Creator -> SnackFactory, DrinkFactory, DessertFactory
 *   Product          -> Produto
 *   Concrete Product -> Lanche, Bebida, Sobremesa
 *
 * Para criar uma nova categoria basta uma nova subclasse + registrá-la em
 * {@link RegistroDeFabricas}: nada do que já existe precisa ser alterado (Aberto/Fechado).
 */
public abstract class ProductFactory {

    private final SequenciaId sequencia;

    protected ProductFactory(SequenciaId sequencia) {
        this.sequencia = sequencia;
    }

    /** Categoria que esta fábrica produz (usada pelo registro de fábricas). */
    public abstract CategoriaProduto getCategoria();

    /**
     * [FACTORY METHOD] método de fábrica: cada subclasse decide qual Produto concreto criar.
     *
     * @param detalhe dado específico da categoria (ingredientes, volume em ml, porção)
     */
    protected abstract Produto instanciar(int id, String nome, BigDecimal preco, String detalhe);

    /**
     * Operação pública usada pelo resto do sistema. Valida os dados comuns, chama o
     * método de fábrica e registra o evento no log (Template Method simples).
     */
    public final Produto criarProduto(String nome, BigDecimal preco, String detalhe) {
        if (Texto.vazio(nome)) {
            throw new InvalidDataException("O nome do produto é obrigatório.");
        }
        if (preco == null || preco.signum() <= 0) {
            throw new InvalidDataException("O preço do produto deve ser maior que zero.");
        }
        if (Texto.vazio(detalhe)) {
            throw new InvalidDataException(
                    "Informe o campo \"" + getCategoria().getRotuloDetalhe() + "\" do produto.");
        }

        Produto produto = instanciar(sequencia.proximo(), nome.trim(), preco, detalhe.trim());

        AuditLog.getInstancia().registrar("Fábrica de Produtos",
                "Criado " + produto.getClass().getSimpleName() + " -> " + produto);
        return produto;
    }
}
