package repository;

import model.Produto;
import util.JsonUtil;

import java.util.ArrayList;
import java.util.List;

/*
 * Repositorio de Produto.
 *
 * Responsavel somente por salvar e carregar produtos.
 * Regras de negocio ficam no ProdutoService.
 */
public class ProdutoRepository {

    // Arquivo JSON usado para persistir os produtos.
    private static final String FILE = "data/produtos.json";

    // Lista mantida em memoria enquanto o sistema esta aberto.
    private List<Produto> produtos;

    /*
     * Carrega os dados assim que o repositorio e criado.
     */
    public ProdutoRepository() {
        carregar();
    }

    /*
     * Le o JSON e preenche a lista em memoria.
     * Se o arquivo nao existir, a lista comeca vazia.
     */
    public void carregar() {
        produtos = JsonUtil.carregar(FILE, Produto[].class);

        if (produtos == null) {
            produtos = new ArrayList<>();
        }
    }

    /*
     * Salva o estado atual da lista no JSON.
     */
    public void salvar() {
        JsonUtil.salvar(produtos, FILE);
    }

    /*
     * Adiciona um produto e salva automaticamente.
     */
    public void adicionar(Produto p) {
        produtos.add(p);
        salvar();
    }

    /*
     * Retorna todos os produtos cadastrados.
     */
    public List<Produto> listar() {
        return produtos;
    }

    /*
     * Busca pela chave unica do produto.
     */
    public Produto buscarPorId(String id) {
        return produtos.stream()
                .filter(p -> p.getId() != null && p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
