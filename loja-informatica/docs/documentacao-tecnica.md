# Documentacao Tecnica - Loja de Informatica

Este documento explica o projeto de forma simples para ajudar o grupo a entender o codigo e se preparar para apresentar.

## 1. Objetivo do projeto

O sistema e uma loja de informatica feita em Java.

Ele permite:

- Cadastrar fornecedores.
- Listar fornecedores.
- Buscar fornecedor por nome.
- Cadastrar produtos vinculados a um fornecedor.
- Listar produtos.
- Listar produtos ordenados.
- Buscar produto por nome.
- Filtrar produto por categoria.
- Realizar venda e reduzir o estoque.
- Salvar e carregar dados em arquivos JSON.

O projeto atende a APS porque possui duas classes de dados relacionadas:

- `Fornecedor`
- `Produto`

O relacionamento acontece porque o produto guarda o ID do fornecedor no campo `fornecedorId`.

## 2. Estrutura de pastas

```text
src/
  front/
    FrontMain.java
  model/
    Fornecedor.java
    Produto.java
  repository/
    FornecedorRepository.java
    ProdutoRepository.java
  service/
    FornecedorService.java
    ProdutoService.java
  util/
    JsonUtil.java

data/
  fornecedores.json
  produtos.json
```

## 3. Como as camadas se comunicam

O fluxo do sistema e:

```text
FrontMain -> Service -> Repository -> JsonUtil -> arquivo JSON
```

Cada camada tem uma responsabilidade:

- `front`: conversa com o usuario pelo terminal.
- `service`: valida regras do sistema.
- `repository`: salva e carrega dados.
- `util`: possui codigo reutilizavel para JSON.
- `model`: representa os dados principais.

Essa separacao evita que uma classe fique grande demais e facilita explicar o projeto.

## 4. Pacote model

### Produto.java

Representa um produto da loja.

Campos principais:

- `id`: chave unica do produto.
- `nome`: nome do produto.
- `categoria`: categoria do produto.
- `precoVenda`: preco de venda.
- `estoque`: quantidade em estoque.
- `fornecedorId`: ID do fornecedor que fornece esse produto.

Metodos importantes:

- `reduzirEstoque(int qtd)`: reduz o estoque apos uma venda.
- `aumentarEstoque(int qtd)`: aumenta o estoque.
- `getFornecedorId()`: retorna o fornecedor vinculado.

Exemplo:

```json
{
  "id": "P001",
  "nome": "Mouse Gamer",
  "categoria": "Perifericos",
  "precoVenda": 149.9,
  "estoque": 10,
  "fornecedorId": "F001"
}
```

### Fornecedor.java

Representa a segunda entidade de dados do sistema.

Campos principais:

- `id`: chave unica do fornecedor.
- `nome`: nome do fornecedor.
- `cnpj`: CNPJ do fornecedor.
- `telefone`: telefone do fornecedor.

Exemplo:

```json
{
  "id": "F001",
  "nome": "Tech Distribuidora",
  "cnpj": "12.345.678/0001-90",
  "telefone": "(19) 99999-0001"
}
```

## 5. Pacote repository

Repository e a camada que cuida dos arquivos.

Ela nao deve ter regra de negocio. Ela apenas:

- carrega dados do JSON;
- salva dados no JSON;
- adiciona objetos na lista;
- busca por ID.

### ProdutoRepository.java

Usa o arquivo:

```text
data/produtos.json
```

Metodos principais:

- `carregar()`
- `salvar()`
- `adicionar(Produto p)`
- `listar()`
- `buscarPorId(String id)`

### FornecedorRepository.java

Usa o arquivo:

```text
data/fornecedores.json
```

Metodos principais:

- `carregar()`
- `salvar()`
- `adicionar(Fornecedor f)`
- `listar()`
- `buscarPorId(String id)`

## 6. Pacote service

Service e a camada das regras do sistema.

Aqui ficam as validacoes, buscas e ordenacoes.

### ProdutoService.java

Responsabilidades:

- Validar cadastro de produto.
- Verificar se o fornecedor existe.
- Bloquear produto com nome repetido.
- Gerar ID curto, como `P001`.
- Listar produtos.
- Ordenar produtos por nome e preco.
- Buscar produto por nome.
- Filtrar produto por categoria.
- Vender produto e reduzir estoque.

Validacoes no cadastro:

- nome obrigatorio;
- categoria obrigatoria;
- preco maior que zero;
- estoque maior ou igual a zero;
- fornecedor obrigatorio;
- fornecedor precisa existir;
- nome do produto nao pode repetir.

### FornecedorService.java

Responsabilidades:

- Validar cadastro de fornecedor.
- Bloquear fornecedor com nome repetido.
- Gerar ID curto, como `F001`.
- Listar fornecedores.
- Buscar fornecedor por nome.
- Buscar fornecedor por ID ou nome.
- Ordenar fornecedores por nome e CNPJ.

Validacoes no cadastro:

- nome obrigatorio;
- CNPJ obrigatorio;
- telefone obrigatorio;
- nome do fornecedor nao pode repetir.

## 7. Pacote util

### JsonUtil.java

Classe auxiliar para trabalhar com JSON usando Gson.

Ela possui dois metodos principais:

- `salvar(List<T> lista, String arquivo)`
- `carregar(String arquivo, Class<T[]> clazz)`

Ela tambem cria a pasta `data` automaticamente se ela nao existir.

## 8. Pacote front

### FrontMain.java

E a classe que mostra o menu no terminal.

Menu atual:

```text
[1] Cadastrar fornecedor
[2] Listar fornecedores
[3] Buscar fornecedor por nome
[4] Cadastrar produto
[5] Listar produtos
[6] Listar produtos ordenados
[7] Buscar produto por nome
[8] Filtrar produto por categoria
[9] Realizar venda
[0] Sair
```

O front nao acessa o JSON diretamente.

Ele chama os services:

- `FornecedorService`
- `ProdutoService`

Isso deixa o codigo mais organizado.

O `FrontMain` tambem possui metodos auxiliares de leitura:

- `lerInt()`: le numeros inteiros com seguranca.
- `lerDouble()`: le valores decimais com ponto ou virgula, como `149.90` ou `149,90`.
- `prompt()`: mostra a pergunta no terminal antes de esperar a digitacao.

## 9. Como funciona o cadastro de produto

1. O sistema lista os fornecedores disponiveis.
2. O usuario digita os dados do produto.
3. O usuario informa o ID ou nome do fornecedor.
4. O `FornecedorService` procura o fornecedor.
5. O `ProdutoService` valida o produto.
6. O `ProdutoRepository` salva no JSON.

O produto fica vinculado ao fornecedor por `fornecedorId`.

## 10. Como funciona a venda

1. O sistema lista os produtos disponiveis.
2. O usuario digita o ID ou nome do produto.
3. O sistema pede a quantidade.
4. O `ProdutoService` verifica se o estoque e suficiente.
5. O metodo `reduzirEstoque()` altera o estoque.
6. O `ProdutoRepository` salva a lista atualizada em `produtos.json`.

## 11. O que falar na apresentacao

Uma explicacao simples:

> Nosso sistema e uma loja de informatica. Ele possui duas entidades principais: Produto e Fornecedor. Cada Produto tem um fornecedor vinculado pelo campo fornecedorId. Os dados sao salvos em JSON com a biblioteca Gson. O menu no terminal chama os services, os services validam as regras, e os repositories salvam ou carregam os arquivos.

Pontos importantes para destacar:

- Existem duas classes de dados relacionadas.
- Cada entidade tem ID unico.
- A persistencia e feita em JSON.
- O sistema possui listagem, ordenacao, busca, filtro e insercao.
- O codigo foi separado em camadas para ficar mais facil de manter.

## 12. Cuidados ao usar

- Sempre cadastre fornecedor antes de cadastrar produto.
- No cadastro de produto, pode digitar ID ou nome do fornecedor.
- Na venda, pode digitar ID ou nome do produto.
- Para precos, pode digitar com ponto ou virgula.
- Se houver mais de um resultado parecido, o sistema pede um nome mais completo.
- Nomes repetidos de produtos e fornecedores nao sao permitidos.

## 13. Resumo final

O projeto esta organizado em camadas simples:

```text
Usuario
  -> FrontMain
    -> ProdutoService / FornecedorService
      -> ProdutoRepository / FornecedorRepository
        -> JsonUtil
          -> arquivos JSON
```

Essa estrutura ajuda o grupo a explicar que o projeto usa orientacao a objetos, persistencia em arquivos e separacao de responsabilidades.
