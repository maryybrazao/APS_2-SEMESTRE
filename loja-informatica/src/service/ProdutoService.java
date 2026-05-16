package service;

import model.Produto;
import repository.FornecedorRepository;
import repository.ProdutoRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/*
 * Camada de servico responsavel pelas regras de negocio dos produtos.
 *
 * O service valida dados, consulta o fornecedor vinculado e so entao
 * encaminha a persistencia para o repository.
 */
public class ProdutoService {

    // Repositorio principal dos produtos.
    private final ProdutoRepository repo;

    // Usado para validar se o fornecedor informado existe.
    private final FornecedorRepository fornecedorRepo;

    // Prefixo usado nos IDs curtos de produto: P001, P002...
    private static final String PREFIXO_ID = "P";

    /*
     * Injecao de dependencia.
     * ProdutoService depende do ProdutoRepository para persistir produtos
     * e do FornecedorRepository para validar o relacionamento Produto -> Fornecedor.
     */
    public ProdutoService(ProdutoRepository repo, FornecedorRepository fornecedorRepo) {
        this.repo = repo;
        this.fornecedorRepo = fornecedorRepo;
    }

    /*
     * Cadastra produto novo somente se os dados basicos forem validos
     * e o fornecedor informado existir.
     */
    public void cadastrar(Produto p) {
        if (p.getNome() == null || p.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome invalido");
        }

        if (p.getCategoria() == null || p.getCategoria().isBlank()) {
            throw new IllegalArgumentException("Categoria invalida");
        }

        if (p.getPrecoVenda() <= 0) {
            throw new IllegalArgumentException("Preco invalido");
        }

        if (p.getEstoque() < 0) {
            throw new IllegalArgumentException("Estoque invalido");
        }

        if (p.getFornecedorId() == null || p.getFornecedorId().isBlank()) {
            throw new IllegalArgumentException("Fornecedor obrigatorio");
        }

        if (fornecedorRepo.buscarPorId(p.getFornecedorId()) == null) {
            throw new IllegalArgumentException("Fornecedor nao encontrado");
        }

        if (existeNomeCadastrado(p.getNome())) {
            throw new IllegalArgumentException("Ja existe produto com este nome");
        }

        repo.adicionar(p);
    }

    /*
     * Gera IDs curtos para novos produtos: P001, P002, P003...
     */
    public String gerarProximoId() {
        int maior = 0;

        for (Produto p : repo.listar()) {
            String id = p.getId();

            if (id != null && id.matches(PREFIXO_ID + "\\d+")) {
                int numero = Integer.parseInt(id.substring(1));

                if (numero > maior) {
                    maior = numero;
                }
            }
        }

        return String.format(PREFIXO_ID + "%03d", maior + 1);
    }

    /*
     * Retorna todos os produtos cadastrados.
     */
    public List<Produto> listar() {
        return repo.listar();
    }

    /*
     * Ordena por nome e depois por preco de venda.
     */
    public List<Produto> ordenar() {
        return repo.listar().stream()
                .sorted(Comparator.comparing((Produto p) -> normalizar(p.getNome()))
                        .thenComparing(Produto::getPrecoVenda))
                .collect(Collectors.toList());
    }

    /*
     * Busca produtos pelo nome, sem diferenciar maiusculas/minusculas.
     */
    public List<Produto> buscarPorNome(String nome) {
        String filtro = normalizar(nome);

        return repo.listar().stream()
                .filter(p -> normalizar(p.getNome()).contains(filtro))
                .collect(Collectors.toList());
    }

    /*
     * Busca um produto pelo ID.
     */
    public Produto buscarPorId(String id) {
        return repo.buscarPorId(id);
    }

    /*
     * Aceita ID ou nome do produto.
     * Se uma busca parcial encontrar mais de um resultado, evita escolher o produto errado.
     */
    public Produto buscarPorIdOuNome(String valor) {
        String filtro = normalizar(valor);

        if (filtro.isEmpty()) {
            throw new IllegalArgumentException("Informe ID ou nome do produto");
        }

        Produto porId = repo.listar().stream()
                .filter(p -> normalizar(p.getId()).equals(filtro))
                .findFirst()
                .orElse(null);

        if (porId != null) {
            return porId;
        }

        List<Produto> exatos = repo.listar().stream()
                .filter(p -> normalizar(p.getNome()).equals(filtro))
                .collect(Collectors.toList());

        if (exatos.size() == 1) {
            return exatos.get(0);
        }

        if (exatos.size() > 1) {
            throw new IllegalArgumentException("Mais de um produto com este nome. Use o ID");
        }

        List<Produto> parciais = repo.listar().stream()
                .filter(p -> normalizar(p.getNome()).contains(filtro))
                .collect(Collectors.toList());

        if (parciais.size() == 1) {
            return parciais.get(0);
        }

        if (parciais.size() > 1) {
            throw new IllegalArgumentException("Mais de um produto encontrado. Digite o nome completo ou ID");
        }

        return null;
    }

    /*
     * Filtra produtos por categoria.
     */
    public List<Produto> filtrarPorCategoria(String categoria) {
        String filtro = normalizar(categoria);

        return repo.listar().stream()
                .filter(p -> normalizar(p.getCategoria()).contains(filtro))
                .collect(Collectors.toList());
    }

    /*
     * Realiza a venda, reduz o estoque e salva a alteracao no JSON.
     */
    public void vender(String id, int qtd) {
        Produto p = repo.buscarPorId(id);

        if (p == null) {
            throw new RuntimeException("Produto nao encontrado");
        }

        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade invalida");
        }

        if (p.getEstoque() < qtd) {
            throw new RuntimeException("Estoque insuficiente");
        }

        p.reduzirEstoque(qtd);
        repo.salvar();
    }

    /*
     * Evita produto com nome repetido.
     * Isso torna a busca por nome mais segura para o usuario.
     */
    private boolean existeNomeCadastrado(String nome) {
        String nomeNormalizado = normalizar(nome);

        return repo.listar().stream()
                .anyMatch(p -> normalizar(p.getNome()).equals(nomeNormalizado));
    }

    /*
     * Padroniza textos antes de comparar ou buscar.
     */
    private String normalizar(String valor) {
        if (valor == null) {
            return "";
        }

        return valor.trim().toLowerCase();
    }
}
