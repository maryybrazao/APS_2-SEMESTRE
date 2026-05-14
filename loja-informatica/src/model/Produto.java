package model;

/*
 * Classe de modelo (Model) que representa a entidade Produto.
 *
 * Responsabilidade:
 * - Armazenar os dados do produto
 * - Garantir pequenas regras de consistência do próprio objeto
 *
 * Faz parte da camada de domínio do sistema e é usada por todas as outras camadas
 * (service, repository e front).
 */
public class Produto {

    // Identificador único do produto (usado para buscas e controle)
    private String id;

    // Nome do produto
    private String nome;

    // Categoria do produto (ex: hardware, periféricos, acessórios)
    // Agora está sendo utilizada no sistema para organização e exibição
    private String categoria;

    // Preço de venda do produto
    private double precoVenda;

    // Quantidade disponível em estoque
    private int estoque;

    /*
     * Construtor vazio necessário para a biblioteca Gson.
     * Ele permite que o objeto seja reconstruído a partir do JSON.
     */
    public Produto() {}

    /*
     * Construtor completo usado na criação de novos produtos no sistema.
     */
    public Produto(String id, String nome, String categoria,
                   double precoVenda, int estoque) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.precoVenda = precoVenda;
        this.estoque = estoque;
    }

    /*
     * Getters (encapsulamento)
     * Permitem acesso controlado aos atributos privados.
     */
    public String getId() { return id; }

    public String getNome() { return nome; }

    public String getCategoria() { return categoria; }

    public double getPrecoVenda() { return precoVenda; }

    public int getEstoque() { return estoque; }

    /*
     * Regra de negócio simples:
     * reduz o estoque após uma venda.
     *
     * Proteção aplicada:
     * - impede valores inválidos (quantidade <= 0)
     * - evita estoque negativo
     */
    public void reduzirEstoque(int qtd) {

        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade inválida");
        }

        if (this.estoque < qtd) {
            throw new IllegalArgumentException("Estoque insuficiente");
        }

        this.estoque -= qtd;
    }

    /*
     * Método auxiliar opcional para aumentar estoque (compra de fornecedor)
     */
    public void aumentarEstoque(int qtd) {

        if (qtd <= 0) {
            throw new IllegalArgumentException("Quantidade inválida");
        }

        this.estoque += qtd;
    }

    /*
     * Método opcional para facilitar exibição no terminal.
     * Ajuda no front e melhora leitura dos dados.
     */
    @Override
    public String toString() {
        return "Produto{" +
                "id='" + id + '\'' +
                ", nome='" + nome + '\'' +
                ", categoria='" + categoria + '\'' +
                ", precoVenda=" + precoVenda +
                ", estoque=" + estoque +
                '}';
    }
}