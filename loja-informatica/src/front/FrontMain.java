package front;

import model.Fornecedor;
import model.Produto;
import repository.FornecedorRepository;
import repository.ProdutoRepository;
import service.FornecedorService;
import service.ProdutoService;

import java.util.List;
import java.util.Scanner;

/*
 * Interface via terminal.
 *
 * O front apenas le dados, chama services e exibe resultados.
 * Persistencia e regras de negocio ficam fora daqui.
 */
public class FrontMain {

    // Scanner unico para ler todas as entradas do terminal.
    static Scanner sc = new Scanner(System.in);

    // Repositories guardam o acesso aos arquivos JSON.
    static ProdutoRepository produtoRepo = new ProdutoRepository();
    static FornecedorRepository fornecedorRepo = new FornecedorRepository();

    // Services concentram validacoes e regras de negocio.
    static ProdutoService produtoService = new ProdutoService(produtoRepo, fornecedorRepo);
    static FornecedorService fornecedorService = new FornecedorService(fornecedorRepo);

    /*
     * Ponto de entrada do programa.
     * Mantem o menu aberto ate o usuario escolher a opcao 0.
     */
    public static void main(String[] args) {
        while (true) {
            exibirMenu();

            int op = lerInt();

            try {
                switch (op) {
                    case 1 -> cadastrarFornecedor();
                    case 2 -> listarFornecedores();
                    case 3 -> buscarFornecedorPorNome();
                    case 4 -> cadastrarProduto();
                    case 5 -> listarProdutos();
                    case 6 -> listarProdutosOrdenados();
                    case 7 -> buscarProdutoPorNome();
                    case 8 -> filtrarProdutoPorCategoria();
                    case 9 -> vender();
                    case 0 -> {
                        linha();
                        System.out.println("  Encerrando o sistema.");
                        linha();
                        return;
                    }
                    default -> System.out.println("  Opcao invalida.");
                }
            } catch (Exception e) {
                System.out.println("\n  Erro: " + e.getMessage());
            }
        }
    }

    /*
     * Mostra o menu principal do sistema.
     */
    static void exibirMenu() {
        System.out.println();
        linha();
        System.out.println("       LOJA DE INFORMATICA");
        linha();
        System.out.println("  [1] Cadastrar fornecedor");
        System.out.println("  [2] Listar fornecedores");
        System.out.println("  [3] Buscar fornecedor por nome");
        System.out.println("  [4] Cadastrar produto");
        System.out.println("  [5] Listar produtos");
        System.out.println("  [6] Listar produtos ordenados");
        System.out.println("  [7] Buscar produto por nome");
        System.out.println("  [8] Filtrar produto por categoria");
        System.out.println("  [9] Realizar venda");
        System.out.println("  [0] Sair");
        linha();
        prompt("  Opcao: ");
    }

    /*
     * Cadastra fornecedor, que e a segunda entidade de dados da APS.
     */
    static void cadastrarFornecedor() {
        titulo("CADASTRAR FORNECEDOR");

        prompt("  Nome: ");
        String nome = sc.nextLine();

        prompt("  CNPJ: ");
        String cnpj = sc.nextLine();

        prompt("  Telefone: ");
        String telefone = sc.nextLine();

        Fornecedor fornecedor = new Fornecedor(
                fornecedorService.gerarProximoId(),
                nome,
                cnpj,
                telefone
        );

        fornecedorService.cadastrar(fornecedor);

        System.out.println("\n  Fornecedor cadastrado com sucesso!");
        System.out.println("  ID gerado: " + fornecedor.getId());
    }

    /*
     * Lista fornecedores ja ordenados pelo service.
     */
    static void listarFornecedores() {
        titulo("FORNECEDORES CADASTRADOS");
        imprimirFornecedores(fornecedorService.ordenar());
    }

    /*
     * Busca fornecedores por parte do nome.
     */
    static void buscarFornecedorPorNome() {
        titulo("BUSCAR FORNECEDOR POR NOME");

        prompt("  Nome: ");
        String nome = sc.nextLine();

        List<Fornecedor> resultado = fornecedorService.buscarPorNome(nome);

        if (resultado.isEmpty()) {
            System.out.println("\n  Nenhum fornecedor encontrado para \"" + nome + "\".");
            return;
        }

        imprimirFornecedores(resultado);
    }

    /*
     * Produto novo precisa estar vinculado a um fornecedor existente.
     */
    static void cadastrarProduto() {
        titulo("CADASTRAR PRODUTO");

        List<Fornecedor> fornecedores = fornecedorService.ordenar();
        if (fornecedores.isEmpty()) {
            System.out.println("  Cadastre um fornecedor antes de cadastrar produtos.");
            return;
        }

        System.out.println("  Fornecedores disponiveis:");
        imprimirFornecedores(fornecedores);

        prompt("  Nome: ");
        String nome = sc.nextLine();

        prompt("  Categoria: ");
        String categoria = sc.nextLine();

        prompt("  Preco de venda: R$ ");
        double preco = lerDouble();

        prompt("  Estoque inicial: ");
        int estoque = lerInt();

        prompt("  ID ou nome do fornecedor: ");
        String fornecedorBusca = sc.nextLine();

        Fornecedor fornecedor = fornecedorService.buscarPorIdOuNome(fornecedorBusca);
        if (fornecedor == null) {
            throw new IllegalArgumentException("Fornecedor nao encontrado");
        }

        Produto produto = new Produto(
                produtoService.gerarProximoId(),
                nome,
                categoria,
                preco,
                estoque,
                fornecedor.getId()
        );

        produtoService.cadastrar(produto);

        System.out.println("\n  Produto cadastrado com sucesso!");
        System.out.println("  ID gerado: " + produto.getId());
    }

    /*
     * Lista produtos na ordem em que estao salvos.
     */
    static void listarProdutos() {
        titulo("PRODUTOS CADASTRADOS");
        imprimirProdutosCompletos(produtoService.listar());
    }

    /*
     * Lista produtos ordenados por nome e preco.
     */
    static void listarProdutosOrdenados() {
        titulo("PRODUTOS ORDENADOS");
        imprimirProdutosCompletos(produtoService.ordenar());
    }

    /*
     * Busca produtos por parte do nome.
     */
    static void buscarProdutoPorNome() {
        titulo("BUSCAR PRODUTO POR NOME");

        prompt("  Nome: ");
        String nome = sc.nextLine();

        List<Produto> resultado = produtoService.buscarPorNome(nome);

        if (resultado.isEmpty()) {
            System.out.println("\n  Nenhum produto encontrado para \"" + nome + "\".");
            return;
        }

        imprimirProdutosCompletos(resultado);
    }

    /*
     * Filtra produtos pela categoria digitada.
     */
    static void filtrarProdutoPorCategoria() {
        titulo("FILTRAR PRODUTO POR CATEGORIA");

        prompt("  Categoria: ");
        String categoria = sc.nextLine();

        List<Produto> resultado = produtoService.filtrarPorCategoria(categoria);

        if (resultado.isEmpty()) {
            System.out.println("\n  Nenhum produto encontrado na categoria \"" + categoria + "\".");
            return;
        }

        imprimirProdutosCompletos(resultado);
    }

    /*
     * Realiza uma venda usando ID ou nome do produto.
     */
    static void vender() {
        titulo("REALIZAR VENDA");

        List<Produto> produtos = produtoService.listar();
        if (produtos.isEmpty()) {
            System.out.println("  Nenhum produto cadastrado.");
            return;
        }

        System.out.println("  Produtos disponiveis:");
        imprimirProdutosParaVenda(produtos);

        prompt("  ID ou nome do produto: ");
        String produtoBusca = sc.nextLine();

        Produto produto = produtoService.buscarPorIdOuNome(produtoBusca);
        if (produto == null) {
            System.out.println("\n  Produto nao encontrado.");
            return;
        }

        prompt("  Quantidade: ");
        int qtd = lerInt();

        produtoService.vender(produto.getId(), qtd);

        double total = produto.getPrecoVenda() * qtd;

        System.out.println("\n  Venda realizada com sucesso!");
        separador();
        System.out.println("  Produto   : " + produto.getNome());
        System.out.println("  Quantidade: " + qtd + " un.");
        System.out.println("  Preco unit: R$ " + String.format("%.2f", produto.getPrecoVenda()));
        System.out.println("  Total     : R$ " + String.format("%.2f", total));
        separador();
    }

    /*
     * Exibe fornecedores em formato amigavel para o terminal.
     */
    static void imprimirFornecedores(List<Fornecedor> fornecedores) {
        if (fornecedores.isEmpty()) {
            System.out.println("  Nenhum fornecedor cadastrado.");
            return;
        }

        for (Fornecedor f : fornecedores) {
            System.out.println();
            System.out.println("  ID      : " + f.getId());
            System.out.println("  Nome    : " + f.getNome());
            System.out.println("  CNPJ    : " + f.getCnpj());
            System.out.println("  Telefone: " + f.getTelefone());
            separador();
        }

        System.out.println("  Total: " + fornecedores.size() + " fornecedor(es).");
    }

    /*
     * Exibe todos os dados importantes do produto.
     */
    static void imprimirProdutosCompletos(List<Produto> produtos) {
        if (produtos.isEmpty()) {
            System.out.println("  Nenhum produto cadastrado.");
            return;
        }

        for (Produto p : produtos) {
            System.out.println();
            System.out.println("  ID           : " + p.getId());
            System.out.println("  Nome         : " + p.getNome());
            System.out.println("  Categoria    : " + p.getCategoria());
            System.out.println("  Preco        : R$ " + String.format("%.2f", p.getPrecoVenda()));
            System.out.println("  Estoque      : " + p.getEstoque() + " un.");
            System.out.println("  Fornecedor ID: " + mostrarFornecedorId(p.getFornecedorId()));
            separador();
        }

        System.out.println("  Total: " + produtos.size() + " produto(s).");
    }

    /*
     * Exibe somente os campos necessarios para escolher um produto na venda.
     */
    static void imprimirProdutosParaVenda(List<Produto> produtos) {
        for (Produto p : produtos) {
            System.out.println();
            System.out.println("  ID     : " + p.getId());
            System.out.println("  Nome   : " + p.getNome());
            System.out.println("  Preco  : R$ " + String.format("%.2f", p.getPrecoVenda()));
            System.out.println("  Estoque: " + p.getEstoque() + " un.");
            separador();
        }
    }

    /*
     * Trata produtos antigos que ainda nao tinham fornecedorId.
     */
    static String mostrarFornecedorId(String fornecedorId) {
        if (fornecedorId == null || fornecedorId.isBlank()) {
            return "Nao informado";
        }

        return fornecedorId;
    }

    /*
     * Linha visual usada no menu e nos titulos.
     */
    static void linha() {
        System.out.println("  ================================");
    }

    /*
     * Separador usado entre itens listados.
     */
    static void separador() {
        System.out.println("  --------------------------------");
    }

    /*
     * Imprime um titulo padronizado para cada tela.
     */
    static void titulo(String texto) {
        System.out.println();
        linha();
        System.out.println("  " + texto);
        linha();
    }

    /*
     * Mostra uma pergunta e forca o texto a aparecer antes da leitura.
     * Isso ajuda em consoles que demoram para atualizar a tela.
     */
    static void prompt(String texto) {
        System.out.print(texto);
        System.out.flush();
    }

    /*
     * Le numeros inteiros sem deixar o programa travar com texto invalido.
     */
    static int lerInt() {
        while (true) {
            String entrada = sc.nextLine().trim();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                prompt("  Digite um numero valido: ");
            }
        }
    }

    /*
     * Le numeros decimais sem deixar o programa travar com texto invalido.
     * Aceita ponto ou virgula como separador decimal.
     */
    static double lerDouble() {
        while (true) {
            String entrada = sc.nextLine().trim().replace(",", ".");

            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                prompt("  Digite um valor valido (ex: 99.90 ou 99,90): ");
            }
        }
    }
}
