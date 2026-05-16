package model;

/*
 * Entidade Produto.
 *
 * Representa um item vendido pela loja de informatica.
 * Cada produto tem uma chave unica (id) e se relaciona com Fornecedor
 * pelo campo fornecedorId.
 */
public class Produto {

    // Identificador unico do produto. Exemplo: P001.
    private String id;

    // Nome comercial do produto.
    private String nome;

    // Categoria usada para filtros e organizacao.
    private String categoria;

    // Preco usado nas vendas.
    private double precoVenda;

    // Quantidade disponivel para venda.
    private int estoque;

    // ID do fornecedor vinculado ao produto.
    // Pode ser null em produtos antigos salvos antes dessa relacao existir.
    private String fornecedorId;

    /*
     * Construtor vazio obrigatorio para o Gson recriar objetos a partir do JSON.
     */
    public Produto() {}

    /*
     * Construtor completo usado nos novos cadastros.
     */
    public Produto(String id, String nome, String categoria,
                   double precoVenda, int estoque, String fornecedorId) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.precoVenda = precoVenda;
        this.estoque = estoque;
        this.fornecedorId = fornecedorId;
    }

    /*
     * Construtor mantido para compatibilidade com codigo antigo.
     */
    public Produto(String id, String nome, String categoria,
                   double precoVenda, int estoque) {
        this(id, nome, categoria, precoVenda, estoque, null);
    }

    public String getId() { return id; }

    public String getNome() { return nome; }

    public String getCategoria() { return categoria; }

    public double getPrecoVenda() { return precoVenda; }

    public int getEstoque() { return estoque; }

    public String getFornecedorId() { return fornecedorId; }

    /*
     * Reduz o estoque apos uma venda.
     * Protege contra quantidade invalida e estoque negativo.
     */
    public void reduzirEstoque(int qtd) {

        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade invalida");
        }

        if (this.estoque < qtd) {
            throw new IllegalArgumentException("Estoque insuficiente");
        }

        this.estoque -= qtd;
    }

    /*
     * Aumenta o estoque quando a loja recebe mais unidades.
     */
    public void aumentarEstoque(int qtd) {

        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade invalida");
        }

        this.estoque += qtd;
    }

    /*
     * Facilita a visualizacao do objeto durante testes no terminal.
     */
    @Override
    public String toString() {
        return "Produto{" +
                "id='" + id + '\'' +
                ", nome='" + nome + '\'' +
                ", categoria='" + categoria + '\'' +
                ", precoVenda=" + precoVenda +
                ", estoque=" + estoque +
                ", fornecedorId='" + fornecedorId + '\'' +
                '}';
    }
}
