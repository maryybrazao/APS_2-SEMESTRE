package repository;

import model.Fornecedor;
import util.JsonUtil;

import java.util.ArrayList;
import java.util.List;

/*
 * Repositorio responsavel apenas pela persistencia dos fornecedores.
 * Regras de negocio ficam no FornecedorService.
 */
public class FornecedorRepository {

    // Caminho do arquivo JSON onde os fornecedores sao armazenados.
    private static final String FILE = "data/fornecedores.json";

    // Lista mantida em memoria enquanto o programa esta aberto.
    private List<Fornecedor> fornecedores;

    /*
     * Carrega os fornecedores assim que o repositorio e criado.
     */
    public FornecedorRepository() {
        carregar();
    }

    /*
     * Le o JSON e preenche a lista em memoria.
     * Se o arquivo nao existir, a lista comeca vazia.
     */
    public void carregar() {
        fornecedores = JsonUtil.carregar(FILE, Fornecedor[].class);

        if (fornecedores == null) {
            fornecedores = new ArrayList<>();
        }
    }

    /*
     * Salva a lista atual no arquivo fornecedores.json.
     */
    public void salvar() {
        JsonUtil.salvar(fornecedores, FILE);
    }

    /*
     * Adiciona um fornecedor e persiste a alteracao.
     */
    public void adicionar(Fornecedor f) {
        fornecedores.add(f);
        salvar();
    }

    /*
     * Retorna todos os fornecedores cadastrados.
     */
    public List<Fornecedor> listar() {
        return fornecedores;
    }

    /*
     * Busca fornecedor pela chave unica.
     */
    public Fornecedor buscarPorId(String id) {
        return fornecedores.stream()
                .filter(f -> f.getId() != null && f.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
