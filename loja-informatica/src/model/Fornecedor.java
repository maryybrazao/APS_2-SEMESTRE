package model;

/*
 * Segunda entidade de dados do sistema.
 *
 * Fornecedor representa a empresa que fornece produtos para a loja.
 * Produto se relaciona com Fornecedor por meio do campo fornecedorId.
 */
public class Fornecedor {

    // Identificador unico do fornecedor.
    private String id;

    // Nome da empresa fornecedora.
    private String nome;

    // Documento usado para identificar a empresa.
    private String cnpj;

    // Telefone para contato com o fornecedor.
    private String telefone;

    /*
     * Construtor vazio necessario para o Gson recriar objetos do JSON.
     */
    public Fornecedor() {}

    /*
     * Construtor completo usado no cadastro de fornecedores.
     */
    public Fornecedor(String id, String nome, String cnpj, String telefone) {
        this.id = id;
        this.nome = nome;
        this.cnpj = cnpj;
        this.telefone = telefone;
    }

    public String getId() { return id; }

    public String getNome() { return nome; }

    public String getCnpj() { return cnpj; }

    public String getTelefone() { return telefone; }

    /*
     * Facilita a visualizacao do fornecedor durante testes no terminal.
     */
    @Override
    public String toString() {
        return "Fornecedor{" +
                "id='" + id + '\'' +
                ", nome='" + nome + '\'' +
                ", cnpj='" + cnpj + '\'' +
                ", telefone='" + telefone + '\'' +
                '}';
    }
}
