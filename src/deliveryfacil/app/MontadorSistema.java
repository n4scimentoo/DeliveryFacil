package deliveryfacil.app;

import java.io.PrintStream;
import java.math.BigDecimal;

import deliveryfacil.domain.GerenciadorPedidos;
import deliveryfacil.facade.DeliveryFacade;
import deliveryfacil.facade.SistemaDelivery;
import deliveryfacil.observer.CustomerObserver;
import deliveryfacil.observer.KitchenObserver;
import deliveryfacil.observer.DeliveryObserver;
import deliveryfacil.observer.SalesReport;
import deliveryfacil.product.DrinkFactory;
import deliveryfacil.product.CategoriaProduto;
import deliveryfacil.product.SnackFactory;
import deliveryfacil.product.RegistroDeFabricas;
import deliveryfacil.product.DessertFactory;
import deliveryfacil.service.Cardapio;
import deliveryfacil.service.Estoque;
import deliveryfacil.util.SequenciaId;

/**
 * "Raiz de composição": o único lugar que conhece as classes concretas e liga tudo
 * (fábricas, estoque, observadores, fachada). As demais classes só recebem o que precisam
 * pelo construtor, o que dá baixo acoplamento e facilita testes.
 */
public final class MontadorSistema {

    private MontadorSistema() {
        // classe utilitária
    }

    /**
     * Monta um sistema novo e já com o cardápio inicial.
     *
     * @param saida onde os observadores (cliente, cozinha, entregas) escrevem os avisos
     */
    public static SistemaDelivery montar(PrintStream saida) {
        // [FACTORY METHOD] uma fábrica por categoria, todas compartilhando a mesma numeração de produtos
        SequenciaId idsDeProduto = new SequenciaId();
        RegistroDeFabricas fabricas = new RegistroDeFabricas();
        fabricas.registrar(new SnackFactory(idsDeProduto));
        fabricas.registrar(new DrinkFactory(idsDeProduto));
        fabricas.registrar(new DessertFactory(idsDeProduto));

        // [OBSERVER] quem será avisado a cada mudança de status de qualquer pedido
        SalesReport relatorio = new SalesReport();
        GerenciadorPedidos pedidos = new GerenciadorPedidos();
        pedidos.adicionarObservador(new CustomerObserver(saida));
        pedidos.adicionarObservador(new KitchenObserver(saida));
        pedidos.adicionarObservador(new DeliveryObserver(saida));
        pedidos.adicionarObservador(relatorio);

        // [FACADE] a fachada recebe os subsistemas prontos
        SistemaDelivery sistema = new DeliveryFacade(new Cardapio(), new Estoque(), pedidos, fabricas, relatorio);
        popularCardapio(sistema);
        return sistema;
    }

    /** Cardápio inicial, criado pelas próprias fábricas (via fachada). */
    private static void popularCardapio(SistemaDelivery sistema) {
        sistema.cadastrarProduto(CategoriaProduto.LANCHE, "X-Burguer", preco("22.00"),
                "pão, hambúrguer, queijo, alface, tomate", 10);
        sistema.cadastrarProduto(CategoriaProduto.LANCHE, "X-Salada", preco("24.50"),
                "pão, hambúrguer, queijo, alface, tomate, cenoura", 10);
        sistema.cadastrarProduto(CategoriaProduto.LANCHE, "X-Bacon", preco("28.00"),
                "pão, hambúrguer, queijo, bacon crocante", 8);
        sistema.cadastrarProduto(CategoriaProduto.BEBIDA, "Refrigerante Lata", preco("6.00"), "350", 20);
        sistema.cadastrarProduto(CategoriaProduto.BEBIDA, "Suco Natural", preco("9.00"), "500", 12);
        sistema.cadastrarProduto(CategoriaProduto.BEBIDA, "Água Mineral", preco("4.00"), "500", 25);
        sistema.cadastrarProduto(CategoriaProduto.SOBREMESA, "Pudim", preco("8.50"), "fatia", 6);
        sistema.cadastrarProduto(CategoriaProduto.SOBREMESA, "Brownie", preco("10.00"), "porção individual", 3);
    }

    private static BigDecimal preco(String valor) {
        return new BigDecimal(valor);
    }
}
