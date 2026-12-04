package deliveryfacil.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import deliveryfacil.exception.ResourceNotFoundException;
import deliveryfacil.product.Produto;

/** Lista de produtos à venda. Responsabilidade única: saber quais produtos existem. */
public class Cardapio {

    private final Map<Integer, Produto> produtos = new LinkedHashMap<>();

    public void adicionar(Produto produto) {
        produtos.put(produto.getId(), produto);
    }

    public Produto buscar(int id) {
        Produto produto = produtos.get(id);
        if (produto == null) {
            throw new ResourceNotFoundException("Produto de código " + id + " não encontrado no cardápio.");
        }
        return produto;
    }

    public List<Produto> listar() {
        return Collections.unmodifiableList(new ArrayList<>(produtos.values()));
    }
}
