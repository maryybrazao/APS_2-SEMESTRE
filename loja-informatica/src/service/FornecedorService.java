package service;

import model.Fornecedor;
import repository.FornecedorRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/*
 * Camada de servico dos fornecedores.
 * Centraliza validacoes, buscas e ordenacao dessa entidade.
 */
public class FornecedorService {

    // Repositorio usado para acessar os dados persistidos.
    private final FornecedorRepository repo;

    // Prefixo usado nos IDs curtos de fornecedor: F001, F002...
    private static final String PREFIXO_ID = "F";

    /*
     * Recebe o repositorio por injecao de dependencia.
     */
    public FornecedorService(FornecedorRepository repo) {
        this.repo = repo;
    }

    /*
     * Valida e cadastra um fornecedor.
     * O nome nao pode repetir para evitar ambiguidade nas buscas por nome.
     */
    public void cadastrar(Fornecedor f) {
        if (f.getId() == null || f.getId().isBlank()) {
            throw new IllegalArgumentException("ID do fornecedor invalido");
        }

        if (f.getNome() == null || f.getNome().isBlank()) {
            throw new IllegalArgumentException("Nome do fornecedor obrigatorio");
        }

        if (f.getCnpj() == null || f.getCnpj().isBlank()) {
            throw new IllegalArgumentException("CNPJ obrigatorio");
        }

        if (f.getTelefone() == null || f.getTelefone().isBlank()) {
            throw new IllegalArgumentException("Telefone obrigatorio");
        }

        if (repo.buscarPorId(f.getId()) != null) {
            throw new IllegalArgumentException("Ja existe fornecedor com este ID");
        }

        if (existeNomeCadastrado(f.getNome())) {
            throw new IllegalArgumentException("Ja existe fornecedor com este nome");
        }

        repo.adicionar(f);
    }

    /*
     * Gera IDs curtos para novos fornecedores: F001, F002, F003...
     */
    public String gerarProximoId() {
        int maior = 0;

        for (Fornecedor f : repo.listar()) {
            String id = f.getId();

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
     * Retorna todos os fornecedores.
     */
    public List<Fornecedor> listar() {
        return repo.listar();
    }

    /*
     * Busca fornecedor diretamente pelo ID.
     */
    public Fornecedor buscarPorId(String id) {
        return repo.buscarPorId(id);
    }

    /*
     * Aceita ID ou nome do fornecedor.
     * Se uma busca parcial encontrar mais de um resultado, o usuario precisa ser mais especifico.
     */
    public Fornecedor buscarPorIdOuNome(String valor) {
        String filtro = normalizar(valor);

        if (filtro.isEmpty()) {
            throw new IllegalArgumentException("Informe ID ou nome do fornecedor");
        }

        Fornecedor porId = repo.listar().stream()
                .filter(f -> normalizar(f.getId()).equals(filtro))
                .findFirst()
                .orElse(null);

        if (porId != null) {
            return porId;
        }

        List<Fornecedor> exatos = repo.listar().stream()
                .filter(f -> normalizar(f.getNome()).equals(filtro))
                .collect(Collectors.toList());

        if (exatos.size() == 1) {
            return exatos.get(0);
        }

        if (exatos.size() > 1) {
            throw new IllegalArgumentException("Mais de um fornecedor com este nome. Use o ID");
        }

        List<Fornecedor> parciais = repo.listar().stream()
                .filter(f -> normalizar(f.getNome()).contains(filtro))
                .collect(Collectors.toList());

        if (parciais.size() == 1) {
            return parciais.get(0);
        }

        if (parciais.size() > 1) {
            throw new IllegalArgumentException("Mais de um fornecedor encontrado. Digite o nome completo ou ID");
        }

        return null;
    }

    /*
     * Busca fornecedores que contenham o texto digitado no nome.
     */
    public List<Fornecedor> buscarPorNome(String nome) {
        String filtro = normalizar(nome);

        return repo.listar().stream()
                .filter(f -> normalizar(f.getNome()).contains(filtro))
                .collect(Collectors.toList());
    }

    /*
     * Ordena por nome e depois por CNPJ.
     */
    public List<Fornecedor> ordenar() {
        return repo.listar().stream()
                .sorted(Comparator.comparing((Fornecedor f) -> normalizar(f.getNome()))
                        .thenComparing(f -> normalizar(f.getCnpj())))
                .collect(Collectors.toList());
    }

    /*
     * Verifica duplicidade de nome ignorando maiusculas e minusculas.
     */
    private boolean existeNomeCadastrado(String nome) {
        String nomeNormalizado = normalizar(nome);

        return repo.listar().stream()
                .anyMatch(f -> normalizar(f.getNome()).equals(nomeNormalizado));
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
