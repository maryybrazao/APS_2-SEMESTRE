package service;
import model.Produto;
import repository.ProdutoRepository;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
/*
 * Camada de serviço responsável pelas regras de negócio do sistema.
 * 
 * Atua como intermediária entre:
 * - o FRONT (interface)
 * - o REPOSITORY (persistência)
 * 
 * Aqui ficam:
 * - validações
 * - regras de funcionamento
 * - lógica das operações
 * 
 * Segue o princípio SRP (Single Responsibility Principle).
 */
public class ProdutoService {
    private final ProdutoRepository repo;
    /*
     * Injeção de dependência do repositório.
     * 
     * Permite reutilizar a mesma instância e evita inconsistência de dados.
     */
    public ProdutoService(ProdutoRepository repo) {
        this.repo = repo;
    }
    /*
     * Método responsável pelo cadastro de produtos.
     * 
     * Aplica validações antes de persistir.
     */
    public void cadastrar(Produto p) {
        // Validação: nome não pode ser vazio
        if (p.getNome() == null || p.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome inválido");
        }
        // Validação: estoque não pode ser negativo
        if (p.getEstoque() < 0) {
            throw new IllegalArgumentException("Estoque inválido");
        }
        // Encaminha para persistência
        repo.adicionar(p);
    }
    /*
     * Retorna todos os produtos.
     */
    public List<Produto> listar() {
        return repo.listar();
    }
    /*
     * Ordena produtos por múltiplos critérios:
     * - nome (ordem alfabética)
     * - preço (ordem crescente)
     */
    public List<Produto> ordenar() {
        return repo.listar().stream()
                .sorted(Comparator.comparing(Produto::getNome)
                        .thenComparing(Produto::getPrecoVenda))
                .collect(Collectors.toList());
    }
    /*
     * Busca produtos pelo nome.
     * 
     * A busca ignora letras maiúsculas/minúsculas.
     */
    public List<Produto> buscarPorNome(String nome) {
        String filtro = nome.trim().toLowerCase();
        return repo.listar().stream()
                .filter(p -> p.getNome().toLowerCase().contains(filtro))
                .collect(Collectors.toList());
    }
    /*
     * Busca um produto pelo ID.
     * 
     * Utilizado pelo front para consultar o produto
     * antes de realizar a venda e exibir o resumo da transação.
     */
    public Produto buscarPorId(String id) {
        return repo.buscarPorId(id);
    }
    /*
     * Realiza a venda de um produto.
     * 
     * Regras aplicadas:
     * - produto deve existir
     * - quantidade deve ser válida
     * - estoque deve ser suficiente
     */
    public void vender(String id, int qtd) {
        Produto p = repo.buscarPorId(id);
        if (p == null) {
            throw new RuntimeException("Produto não encontrado");
        }
        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade inválida");
        }
        if (p.getEstoque() < qtd) {
            throw new RuntimeException("Estoque insuficiente");
        }
        // Atualiza o estado do produto
        p.reduzirEstoque(qtd);
        // Persiste alteração
        repo.salvar();
    }
}