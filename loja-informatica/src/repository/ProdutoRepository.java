package repository;

import model.Produto;
import util.JsonUtil;

import java.util.ArrayList;
import java.util.List;

/*
 * Classe responsável pela persistência dos dados.
 * 
 * Atua como camada de acesso a dados (DAO),
 * sendo responsável por:
 * - salvar informações no JSON
 * - carregar informações do JSON
 * 
 * IMPORTANTE:
 * Esta classe NÃO contém regras de negócio.
 * Apenas manipulação de dados.
 */
public class ProdutoRepository {

    // Caminho do arquivo JSON onde os produtos são armazenados
    private static final String FILE = "data/produtos.json";

    // Lista em memória dos produtos
    private List<Produto> produtos;

    /*
     * Ao criar o repositório, os dados são carregados automaticamente.
     * Isso garante que o sistema sempre comece com os dados persistidos.
     */
    public ProdutoRepository() {
        carregar();
    }

    /*
     * Carrega os dados do arquivo JSON para memória.
     * 
     * Caso o arquivo não exista ou esteja vazio,
     * inicializa uma lista vazia para evitar erros.
     */
    public void carregar() {
        produtos = JsonUtil.carregar(FILE, Produto[].class);

        if (produtos == null) {
            produtos = new ArrayList<>();
        }
    }

    /*
     * Salva a lista atual no arquivo JSON.
     * 
     * Esse método é chamado sempre que ocorre uma alteração,
     * garantindo persistência dos dados.
     */
    public void salvar() {
        JsonUtil.salvar(produtos, FILE);
    }

    /*
     * Adiciona um novo produto à lista e salva automaticamente.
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
     * Busca um produto pelo ID.
     * 
     * Utiliza Stream API para filtrar a lista de forma eficiente.
     */
    public Produto buscarPorId(String id) {
        return produtos.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}