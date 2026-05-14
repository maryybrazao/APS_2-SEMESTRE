package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.*;

/*
 * Classe utilitária responsável pela manipulação de arquivos JSON.
 * 
 * Centraliza operações de:
 * - leitura
 * - escrita
 * 
 * Isso evita duplicação de código e melhora a organização do sistema.
 */
public class JsonUtil {

    private static final Gson gson =
            new GsonBuilder().setPrettyPrinting().create();

    /*
     * Salva uma lista de objetos no arquivo JSON.
     * 
     * Cria automaticamente o diretório caso não exista,
     * tornando o sistema independente de configuração manual.
     */
    public static <T> void salvar(List<T> lista, String arquivo) {
        try {
            File file = new File(arquivo);

            // Garante que a pasta exista
            file.getParentFile().mkdirs();

            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(lista, writer);
            }

        } catch (Exception e) {
            System.out.println("Erro ao salvar JSON: " + e.getMessage());
        }
    }

    /*
     * Carrega dados do JSON e converte para lista.
     * 
     * Caso o arquivo não exista, retorna lista vazia.
     * Isso evita falhas no sistema.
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