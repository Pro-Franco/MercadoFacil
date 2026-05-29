````markdown
# MATERIAL DIDÁTICO E SLIDES DE AULA

## PROJETO: LISTA DE COMPRAS PARA MERCADO (SQLite + Compose)

### Foco: Programação, Desenvolvimento para Dispositivos Móveis e Banco de Dados

Este documento completo foi preparado para auxiliar o professor na condução da aula, fornecendo uma
**Apostila Didática Completa** e um **Roteiro Estruturado de Slides** prontos para apresentação na lousa ou projetor.

---

# PARTE 1: APOSTILA DIDÁTICA DO PROJETO

*Leitura guia de estudo.*

---

## 1. INTRODUÇÃO: O QUE VAMOS CONSTRUIR?

Bem-vindas e bem-vindos ao desenvolvimento móvel! Hoje, você vai dar os primeiros passos no desenvolvimento de um aplicativo
 Android real de **Lista de Compras de Mercado**.

Imagine que você vai ao supermercado e precisa controlar o que está colocando no carrinho, o preço estimado de cada produto
 e o valor total para não estourar o orçamento no caixa. Esse aplicativo faz exatamente isso!

Para construí-lo, usaremos tecnologias modernas da indústria:

1. **Kotlin**: A linguagem de programação oficial recomendada pelo Google para Android.
2. **Jetpack Compose**: A ferramenta mais moderna do mundo para desenhar telas intuitivas e bonitas com pouquíssimo código.
3. **SQLite**: Um banco de dados local que roda dentro do aparelho do usuário e funciona perfeitamente sem internet (offline).

---

## 2. CONCEITOS BÁSICOS DO PROJETO (GLOSSÁRIO DIDÁTICO)

Para criar nosso aplicativo, você precisa entender algumas palavras mágicas que todo programador profissional usa no dia a dia.

### Variável

Pense na variável como uma pequena caixa etiquetada na memória do celular. Guardamos informações dentro dela (como um texto
ou um número) para usar mais tarde.

### Exemplos

```kotlin
val nomeItem = "Arroz"
val precoItem = 5.50
```

---

### Função

É um bloco de código que realiza uma ação bem específica. É como ligar um liquidificador: você aperta o botão (chama a função)
 e ele processa o conteúdo.

### Exemplos

```kotlin
cadastrarProduto()
calcularTotal()
```

---

### Classe

É uma planta arquitetônica ou forma de bolo. Ela define as características e comportamentos de algo no mundo real.

**Exemplo:**  
A classe `Produto` define que todo produto deve ter um nome, categoria e preço.

---

### Objeto

É o “bolo” feito a partir da forma. É uma instância real da classe.

**Exemplo:**  
O objeto `Arroz` é um produto real criado a partir da classe `Produto`.

---

### Banco de Dados

Um armário super organizado onde as informações ficam guardadas de forma segura e permanente, mesmo que você desligue
o celular ou feche o aplicativo.

---

### SQLite

É o armário interno do próprio celular. Ele roda em um arquivo local e não precisa de internet para guardar os dados.

---

## 3. ENVOLVENDO O BANCO DE DADOS: O QUE É O CRUD?

A sigla **CRUD** representa as 4 operações básicas que fazemos em qualquer banco de dados.

| Operação | Significa | No Aplicativo |
|---|---|---|
| CREATE | Criar / Inserir | Salvar novo produto |
| READ | Ler / Consultar | Mostrar itens na tela |
| UPDATE | Atualizar / Alterar | Marcar como comprado |
| DELETE | Deletar / Excluir | Remover da lista |

---

### Onde os dados ficam salvos?

#### Banco Local (SQLite)

- Fica gravado no armazenamento do próprio celular.
- Funciona 100% offline.
- Extremamente rápido e gratuito.
- Os dados são removidos se o app for desinstalado.

#### Banco Remoto (Nuvem)

- Fica em servidores na internet.
- Permite sincronização entre dispositivos.
- Necessita internet ativa.
- Requer APIs e infraestrutura adicional.

---

## 4. ESTRUTURA ORGANIZACIONAL DO PROJETO

```text
/app/src/main/java/com/example
│
├── 📂 model
│   └── Produto.kt
│
├── 📂 db
│   └── DatabaseHelper.kt
│
├── 📂 viewmodel
│   └── ListaComprasViewModel.kt
│
└── 📂 ui/theme
    └── MainActivity.kt
```

### Explicação das Pastas

| Pasta | Função |
|---|---|
| `model` | Representa os dados do mundo real |
| `db` | Responsável pelo SQLite e comandos SQL |
| `viewmodel` | Faz a ligação entre interface e dados |
| `ui/theme` | Contém a interface visual do aplicativo |

---

## 5. EXEMPLOS DE CÓDIGO COMENTADO DO BANCO

### Criando a Tabela do Banco de Dados

```sql
CREATE TABLE lista_compras (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome_produto TEXT NOT NULL,
    quantidade INTEGER NOT NULL,
    preco REAL NOT NULL,
    categoria TEXT NOT NULL,
    comprado INTEGER NOT NULL DEFAULT 0
);
```

---

### Inserindo um Produto no Banco usando Kotlin

```kotlin
fun cadastrarProduto(produto: Produto): Long {

    val db = this.writableDatabase

    val valores = ContentValues().apply {
        put("nome_produto", produto.nomeProduto)
        put("quantidade", produto.quantidade)
        put("preco", produto.preco)
        put("categoria", produto.categoria)
        put("comprado", if (produto.comprado) 1 else 0)
    }

    val idGerado = db.insert("lista_compras", null, valores)

    db.close()

    return idGerado
}
```

---

## 6. SESSÃO DE EXERCÍCIOS E DESAFIOS ACADÊMICOS

### Exercícios de Fixação Teórica

1. O que significa a sigla CRUD? Identifique qual parte do aplicativo corresponde a cada letra.
2. Por que operações de banco de dados devem ser executadas em uma Thread secundária ou Coroutine?
3. Qual a diferença entre SQLite e Firebase? Liste vantagens e desvantagens.

---

### Desafios Práticos

#### Desafio 1 — Nível Fácil

Modifique a mensagem da função `EstadoListaVazia()`.

Sugestões:

- alterar o texto para letras maiúsculas;
- trocar o ícone padrão.

---

#### Desafio 2 — Nível Médio

Adicione uma nova categoria chamada:

- Açougue;
- Padaria.

Também crie uma nova cor no método:

```kotlin
obterAtributosCategoria(categoria)
```

---

#### Desafio 3 — Nível Avançado

Adicionar um botão **Limpar Tudo** que exclua todos os produtos do SQLite.

Criar método:

```kotlin
excluirTodosOsProdutos()
```

Executando:

```sql
DELETE FROM lista_compras
```

---

# PARTE 2: SLIDES E ROTEIRO DE APRESENTAÇÃO

*Material estruturado para apresentação.*

---

# [SLIDE 1] INTRODUÇÃO

## Desenvolvendo um App com Banco de Dados e Kotlin

### Lista de Mercado Inteligente

- Aplicativo Android moderno
- Persistência de dados local
- Interface feita com Jetpack Compose

---

# [SLIDE 2] O QUE É SQLITE?

## Persistência Local

### Características

- Banco de dados embutido no celular
- Não necessita internet
- Sem servidores externos
- Leve e rápido

### Analogia Didática

> SQLite é como um caderno privado dentro do celular.

---

# [SLIDE 3] O CRUD NO MUNDO REAL

| Letra | Operação | Exemplo |
|---|---|---|
| C | CREATE | Adicionar produto |
| R | READ | Mostrar produtos |
| U | UPDATE | Marcar comprado |
| D | DELETE | Remover item |

### Observação

Grande parte dos sistemas comerciais do mundo são CRUDs.

---

# [SLIDE 4] CRIANDO A TABELA SQL

| Coluna | Tipo | Descrição |
|---|---|---|
| id | INTEGER | Identificador automático |
| nome_produto | TEXT | Nome do produto |
| quantidade | INTEGER | Quantidade |
| preco | REAL | Valor |
| categoria | TEXT | Categoria |
| comprado | INTEGER | 0 ou 1 |

### Observação

SQLite não possui tipo booleano nativo.

---

# [SLIDE 5] CREATE — SALVANDO DADOS

### Fluxo

1. Usuário digita informações
2. ViewModel recebe dados
3. DatabaseHelper cria `ContentValues`
4. SQLite grava permanentemente

### Código

```kotlin
db.insert("lista_compras", null, valores)
```

---

# [SLIDE 6] READ — EXIBINDO DADOS

### Fluxo de Dados

```text
SQLite → DatabaseHelper → ViewModel → Compose UI
```

### Conceitos

- `LazyColumn`
- `Cursor`
- Conversão de registros em objetos Kotlin

---

# [SLIDE 7] UPDATE — MARCAR COMO COMPRADO

### Funcionalidades

- Checkbox atualiza status
- SQLite salva alteração
- Texto recebe efeito riscado

### Código Visual

```kotlin
TextDecoration.LineThrough
```

---

# [SLIDE 8] DELETE — EXCLUINDO PRODUTOS

### Segurança

Excluir usando `id` evita apagar registros incorretos.

### SQL

```sql
DELETE FROM lista_compras WHERE id = X
```

---

# [SLIDE 9] VIEWMODEL E MVVM

## Arquitetura Moderna

### Benefícios

- Mantém estado da tela
- Evita perda de dados temporários
- Organização profissional do código

### Threads e Coroutines

Operações do banco rodam em segundo plano usando:

```kotlin
Dispatchers.IO
```

---

# [SLIDE 10] CONCLUSÃO

## Resumo Final

- SQLite é leve e eficiente
- CRUD é base da maioria dos sistemas
- MVVM melhora organização
- Compose moderniza a interface

---

## Atividade de Casa

Escolha um desafio e envie uma captura do aplicativo funcionando na próxima aula.
````
