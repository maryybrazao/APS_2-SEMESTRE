package front;

import model.Produto;
import repository.ProdutoRepository;
import service.ProdutoService;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/*
 * Classe responsável pela interface com o usuário via terminal.
 *
 * Essa camada NÃO contém regras de negócio nem manipulação de JSON.
 * Apenas:
 * - coleta dados do usuário
 * - chama o service para processar
 * - exibe os resultados na tela
 *
 * Fluxo geral:
 * FrontMain → ProdutoService → ProdutoRepository → JsonUtil → arquivo .json
 */
public class FrontMain {

    /*
     * Scanner fica ouvindo o teclado o tempo todo.
     * Tudo que o usuário digita passa por ele.
     *
     * "static" significa que pertence à classe toda,
     * então todos os métodos conseguem usar sem precisar passar por parâmetro.
     */
    static Scanner sc = new Scanner(System.in);

    /*
     * Service é quem vai processar todas as ações do sistema.
     * Passamos um ProdutoRepository dentro dele porque o service
     * precisa do repositório para salvar e carregar dados.
     *
     * Isso se chama injeção de dependência.
     */
    static ProdutoService service = new ProdutoService(new ProdutoRepository());

    /*
     * Ponto de entrada do programa.
     * Quando o usuário clica em executar, começa aqui. teste
     */
    public static void main(String[] args) {

        /*
         * Loop infinito — o menu aparece de novo toda vez que
         * uma ação termina, até o usuário digitar 0.
         */
        while (true) {
            exibirMenu();

            // Lê o número digitado de forma segura
            int op = lerInt();

            /*
             * Limpa o Enter que sobra no teclado após digitar o número.
             * Sem isso, a próxima leitura de texto pularia automaticamente.
             */
            sc.nextLine();

            /*
             * try/catch envolve o switch inteiro.
             * Se qualquer erro acontecer dentro de uma ação
             * (ex: "Estoque insuficiente", "Produto não encontrado"),
             * ele captura e mostra a mensagem em vez de travar o programa.
             */
            try {
                /*
                 * Direciona para o método certo conforme a opção digitada.
                 * "default" trata qualquer número que não está no menu.
                 */
                switch (op) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> vender();
                    case 4 -> buscar();
                    case 0 -> {
                        linha();
                        System.out.println("  Encerrando o sistema. Até logo!");
                        linha();
                        return; // encerra o programa
                    }
                    default -> System.out.println("  ❌ Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("\n  ❌ Erro: " + e.getMessage());
            }
        }
    }

    // ─────────────────────────────────────────
    //  MENU
    // ─────────────────────────────────────────

    /*
     * Exibe o menu de opções na tela.
     *
     * System.out.println → imprime e pula linha
     * System.out.print   → imprime sem pular linha
     *                      (cursor fica na frente de "Opção:")
     */
    static void exibirMenu() {
        System.out.println();
        linha();
        System.out.println("       LOJA DE INFORMÁTICA");
        linha();
        System.out.println("  [1] Cadastrar produto");
        System.out.println("  [2] Listar produtos");
        System.out.println("  [3] Realizar venda");
        System.out.println("  [4] Buscar por nome");
        System.out.println("  [0] Sair");
        linha();
        System.out.print("  Opção: ");
    }

    // ─────────────────────────────────────────
    //  CADASTRAR
    // ─────────────────────────────────────────

    /*
     * Coleta os dados do novo produto e envia para o service cadastrar.
     *
     * O front NÃO valida nada aqui — essa responsabilidade é do service.
     * Se algo estiver errado, o service vai lançar um erro
     * que o try/catch do main vai capturar.
     */
    static void cadastrar() {
        titulo("CADASTRAR PRODUTO");

        // Coleta cada campo do produto um por um
        System.out.print("  Nome: ");
        String nome = sc.nextLine();

        System.out.print("  Categoria: ");
        String categoria = sc.nextLine();

        System.out.print("  Preço de venda: R$ ");
        double preco = lerDouble();
        sc.nextLine(); // limpa o Enter após número decimal

        System.out.print("  Estoque inicial: ");
        int estoque = lerInt();
        sc.nextLine(); // limpa o Enter após número inteiro

        /*
         * Cria o objeto Produto com todos os dados coletados.
         *
         * UUID.randomUUID().toString() gera um ID único automático
         * para cada produto, tipo: "bd64a0a0-4d9f-419b-bcc5-ed4a9f6f5f41"
         * Nunca vai se repetir.
         */
        Produto p = new Produto(
                UUID.randomUUID().toString(),
                nome,
                categoria,
                preco,
                estoque
        );

        // Envia para o service validar e salvar no JSON
        service.cadastrar(p);

        System.out.println("\n  ✔ Produto cadastrado com sucesso!");
        System.out.println("  ID gerado: " + p.getId());
    }

    // ─────────────────────────────────────────
    //  LISTAR
    // ─────────────────────────────────────────

    /*
     * Busca todos os produtos cadastrados e exibe na tela.
     *
     * O service busca do JSON via repository e retorna a lista.
     */
    static void listar() {
        titulo("PRODUTOS CADASTRADOS");

        // Pede a lista de produtos para o service
        List<Produto> lista = service.listar();

        /*
         * Verifica se a lista está vazia antes de tentar exibir.
         * "return" sai do método imediatamente.
         */
        if (lista.isEmpty()) {
            System.out.println("  Nenhum produto cadastrado.");
            return;
        }

        /*
         * Percorre cada produto da lista um por um.
         * "p" representa o produto atual em cada volta do loop.
         *
         * String.format("%.2f", valor) formata o número com
         * sempre 2 casas decimais. Ex: 100.0 vira 100,00
         */
        for (Produto p : lista) {
            System.out.println();
            System.out.println("  Nome     : " + p.getNome());
            System.out.println("  Categoria: " + p.getCategoria());
            System.out.println("  Preço    : R$ " + String.format("%.2f", p.getPrecoVenda()));
            System.out.println("  Estoque  : " + p.getEstoque() + " un.");
            System.out.println("  ID       : " + p.getId());
            separador();
        }

        // Exibe o total de produtos encontrados
        System.out.println("  Total: " + lista.size() + " produto(s).");
    }

    // ─────────────────────────────────────────
    //  VENDER
    // ─────────────────────────────────────────

    /*
     * Realiza a venda de um produto e exibe o resumo da transação.
     *
     * IMPORTANTE: buscamos o produto ANTES de executar a venda
     * para guardar o preço original. Depois da venda, o estoque
     * já foi reduzido — então é mais seguro pegar os dados antes.
     */
    static void vender() {
        titulo("REALIZAR VENDA");

        System.out.print("  ID do produto: ");
        String id = sc.nextLine();

        /*
         * Busca o produto pelo ID antes de vender.
         * Precisamos do preço para calcular o total da transação.
         *
         * Se retornar null, significa que nenhum produto
         * foi encontrado com esse ID.
         */
        Produto produto = service.buscarPorId(id);
        if (produto == null) {
            System.out.println("\n  ❌ Produto não encontrado.");
            return;
        }

        System.out.print("  Quantidade: ");
        int qtd = lerInt();
        sc.nextLine(); // limpa o Enter após número inteiro

        // Executa a venda — o service vai reduzir o estoque e salvar
        service.vender(id, qtd);

        /*
         * Calcula o total da transação.
         * Fórmula: preço de venda × quantidade vendida
         * Ex: R$ 100,00 × 3 unidades = R$ 300,00
         */
        double total = produto.getPrecoVenda() * qtd;

        // Exibe o resumo completo da venda
        System.out.println("\n  ✔ Venda realizada com sucesso!");
        separador();
        System.out.println("  Produto   : " + produto.getNome());
        System.out.println("  Quantidade: " + qtd + " un.");
        System.out.println("  Preço unit: R$ " + String.format("%.2f", produto.getPrecoVenda()));
        System.out.println("  Total     : R$ " + String.format("%.2f", total));
        separador();
    }

    // ─────────────────────────────────────────
    //  BUSCAR POR NOME
    // ─────────────────────────────────────────

    /*
     * Busca produtos pelo nome e exibe os resultados.
     *
     * A busca não diferencia maiúsculas de minúsculas
     * e não precisa digitar o nome completo.
     * Ex: digitar "mou" encontra "Mouse Gamer".
     */
    static void buscar() {
        titulo("BUSCAR POR NOME");

        System.out.print("  Nome: ");
        String nome = sc.nextLine();

        // O service filtra os produtos que contém o texto digitado
        List<Produto> resultado = service.buscarPorNome(nome);

        // Se não encontrou nenhum, avisa e sai do método
        if (resultado.isEmpty()) {
            System.out.println("\n  Nenhum produto encontrado para \"" + nome + "\".");
            return;
        }

        System.out.println("\n  " + resultado.size() + " produto(s) encontrado(s):\n");

        // Exibe cada produto encontrado
        for (Produto p : resultado) {
            System.out.println("  Nome     : " + p.getNome());
            System.out.println("  Categoria: " + p.getCategoria());
            System.out.println("  Preço    : R$ " + String.format("%.2f", p.getPrecoVenda()));
            System.out.println("  Estoque  : " + p.getEstoque() + " un.");
            System.out.println("  ID       : " + p.getId());
            separador();
        }
    }

    // ─────────────────────────────────────────
    //  UTILITÁRIOS DE EXIBIÇÃO
    // ─────────────────────────────────────────

    /*
     * Métodos auxiliares de formatação.
     *
     * Em vez de repetir as linhas de separação em todo lugar,
     * criamos métodos e chamamos eles onde precisar.
     * Isso evita duplicação de código.
     */

    // Linha grossa — usada no menu e títulos
    static void linha() {
        System.out.println("  ================================");
    }

    // Linha fina — usada para separar produtos na listagem
    static void separador() {
        System.out.println("  --------------------------------");
    }

    // Título de seção — usa linha() internamente
    static void titulo(String texto) {
        System.out.println();
        linha();
        System.out.println("  " + texto);
        linha();
    }

    // ─────────────────────────────────────────
    //  UTILITÁRIOS DE LEITURA SEGURA
    // ─────────────────────────────────────────

    /*
     * Lê um número inteiro de forma segura.
     *
     * sc.hasNextInt() verifica se o que foi digitado é um número inteiro
     * ANTES de tentar ler. Se não for (ex: usuário digitou "abc"),
     * o while descarta com sc.next() e pede de novo.
     *
     * Sem isso, o programa travaria se o usuário digitasse errado.
     */
    static int lerInt() {
        while (!sc.hasNextInt()) {
            System.out.print("  ❌ Digite um número válido: ");
            sc.next(); // descarta o valor inválido
        }
        return sc.nextInt();
    }

    /*
     * Lê um número decimal de forma segura.
     *
     * Funciona igual ao lerInt(), mas para números com casas decimais.
     * Ex: 99.90, 150.00
     */
    static double lerDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("  ❌ Digite um valor válido (ex: 99.90): ");
            sc.next(); // descarta o valor inválido
        }
        return sc.nextDouble();
    }
}