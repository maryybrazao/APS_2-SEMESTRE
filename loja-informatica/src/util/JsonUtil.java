package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 * Classe utilitaria para persistencia em JSON.
 *
 * Centraliza a leitura e escrita dos arquivos para evitar codigo repetido
 * nos repositories.
 */
public class JsonUtil {

    // PrettyPrinting deixa o JSON mais facil de ler no arquivo.
    private static final Gson gson =
            new GsonBuilder().setPrettyPrinting().create();

    /*
     * Salva uma lista de objetos no arquivo informado.
     * A pasta do arquivo e criada automaticamente se nao existir.
     */
    public static <T> void salvar(List<T> lista, String arquivo) {
        try {
            File file = new File(arquivo);

            file.getParentFile().mkdirs();

            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(lista, writer);
            }

        } catch (Exception e) {
            System.out.println("Erro ao salvar JSON: " + e.getMessage());
        }
    }

    /*
     * Carrega um arquivo JSON e converte para lista.
     * Retorna lista vazia quando o arquivo nao existe ou esta vazio.
     */
    public static <T> List<T> carregar(String arquivo, Class<T[]> clazz) {
        try {
            File file = new File(arquivo);

            if (!file.exists()) {
                return new ArrayList<>();
            }

            try (FileReader reader = new FileReader(file)) {
                T[] array = gson.fromJson(reader, clazz);

                if (array == null) {
                    return new ArrayList<>();
                }

                return new ArrayList<>(Arrays.asList(array));
            }

        } catch (Exception e) {
            System.out.println("Erro ao carregar JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
