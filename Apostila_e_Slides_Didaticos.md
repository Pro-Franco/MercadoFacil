# MATERIAL DIDÁTICO E SLIDES DE AULA
## PROJETO: LISTA DE COMPRAS PARA MERCADO (SQLite + Compose)
### Foco: Alunos em Programação Densenvolvimento para Dispositivos Moveis e Banco de Dados

Este documento completo foi preparado para auxiliar o professor na condução da aula, fornecendo uma **Apostila Didática Completa** e um **Roteiro Estruturado de Slides** prontos para apresentação na lousa ou projetor.

---

# PARTE 1: APOSTILA DIDÁTICA DO PROJETO
*Para leitura dos alunos e guia de estudo.*

## 1. INTRODUÇÃO: O QUE VAMOS CONSTRUIR?
Bem-vindas e bem-vindos ao desenvolvimento móvel! Hoje, você vai dar os primeiros passos no desenvolvimento de um aplicativo Android real de **Lista de Compras de Mercado**.

Imagine que você vai ao supermercado e precisa controlar o que está colocando no carrinho, o preço estimado de cada produto e o valor total para não estourar o orçamento no caixa. Esse aplicativo faz exatamente isso!

Para construí-lo, usaremos tecnologias modernas da indústria:
1. **Kotlin**: A linguagem de programação oficial recomendada pelo Google para Android.
2. **Jetpack Compose**: A ferramenta mais moderna do mundo para desenhar telas intuitivas e bonitas com pouquíssimo código.
3. **SQLite**: Um banco de dados local que roda dentro do aparelho do usuário e funciona perfeitamente sem internet (offline).

---

## 2. CONCEITOS BÁSICOS DO PROJETO (GLOSSÁRIO DIDÁTICO)

Para criar nosso aplicativo, você precisa entender algumas palavras mágicas que todo programador profissional usa no dia a dia:

*   **Variável:** Pense na variável como uma pequena caixa etiquetada na memória do celular. Guardamos informações dentro dela (como um texto ou um número) para usar mais tarde.
    *   *Exemplo:* `val nomeItem = "Arroz"` (Caixa do tipo texto)
    *   *Exemplo:* `val precoItem = 5.50` (Caixa do tipo número)
*   **Função:** É um bloco de código que realiza uma ação bem específica. É como ligar um liquidificador: você aperta o botão (chama a função) e ele processa o conteúdo.
    *   *Exemplo:* `cadastrarProduto()` ou `calcularTotal()`
*   **Classe:** É uma planta arquitetônica ou fôrma de bolo. Ela define as características e comportamentos de algo no mundo real.
    *   *Exemplo:* A classe `Produto` define que todo produto deve ter um nome, categoria e preço.
*   **Objeto:** É o "bolo" feito a partir da fôrma. É uma instância real da classe.
    *   *Exemplo:* O objeto `Arroz` é um produto real criado a partir da classe `Produto`.
*   **Banco de Dados:** Um armário super organizado onde as informações ficam guardadas de forma segura e permanente, mesmo que você desligue o celular ou feche o aplicativo.
*   **SQLite:** É o armário interno do próprio celular. Ele roda em um arquivo local e não precisa de internet para guardar os dados.

---

## 3. ENVOLVENDO O BANCO DE DADOS: O QUE É O "CRUD"?

A sigla **CRUD** representa as 4 operações básicas que fazemos em qualquer banco de dados no planeta. Veja como elas funcionam na nossa Lista de Compras:

```
    ┌────────────────────────────────────────────────────────┐
    │                       O FLUXO CRUD                     │
    ├───────────┬───────────────────┬────────────────────────┤
    │ OPERAÇÃO  │ SIGNIFICA...      │ NO NOSSO APLICATIVO    │
    ├───────────┼───────────────────┼────────────────────────┤
    │  C REATE  │ Criar / Inserir   │ "Salvar novo produto"  │
    │  R EAD    │ Ler / Consultar   │ "Mostrar itens na tela"│
    │  U PDATE  │ Atualizar/Alterar │ "Marcar como comprado" │
    │  D ELETE  │ Deletar / Excluir │ "Remover da lista"     │
    └───────────┴───────────────────┴────────────────────────┘
```

### Onde os dados ficam salvos?
*   **Banco Local (SQLite):** Fica gravado no disco rígido privado do próprio celular. É de graça, extremamente rápido e funciona 100% offline. Mas, se o usuário desinstalar o app, os dados são limpos.
*   **Banco Remoto (Nuvem):** Fica em servidores na internet. Permite sincronizar computadores e celulares, mas exige internet ativa e necessita de APIs robustas adicionais.

---

## 4. ESTRUTURA ORGANIZACIONAL DO NOSSO PROJETO
Para ensinar a organizar as pastas, dividimos o projeto em módulos simples:

```
/app/src/main/java/com/example
│
├── 📂 model           <-- Regra de dados básica do mundo real
│   └── Produto.kt     (Define o que é um produto: id, nome, preço, qtd, categoria)
│
├── 📂 db              <-- Código de persistência física no celular
│   └── DatabaseHelper.kt  (Comandos SQL puros: Criar Tabelas, Inserir, Atualizar)
│
├── 📂 viewmodel       <-- O cérebro dinâmico da aplicação
│   └── ListaComprasViewModel.kt  (Recebe comandos da tela e gerencia dados do SQLite)
│
└── 📂 ui/theme        <-- Aparência visual do aplicativo
    └── MainActivity.kt (Telas coloridas do usuário criadas em Jetpack Compose)
```

---

## 5. EXEMPLOS DE CÓDIGO COMENTADO DO BANCO

Aqui está como nosso `DatabaseHelper.kt` cria e insere dados. Perceba como a linguagem estruturada de banco (SQL) funciona lado a lado com nossa programação:

### Criando a Tabela do Banco de Dados
```sql
-- Este é o comando SQL oculto que colocamos em nosso código Kotlin para rodar no SQLite:
CREATE TABLE lista_compras (
    id INTEGER PRIMARY KEY AUTOINCREMENT, -- Gera um código único 1, 2, 3...
    nome_produto TEXT NOT NULL,           -- Nome do mantimento
    quantidade INTEGER NOT NULL,          -- Quantos itens comprar
    preco REAL NOT NULL,                  -- Preço unitário em centavos
    categoria TEXT NOT NULL,              -- Tipo (Ex: Alimentos, Bebidas)
    comprado INTEGER NOT NULL DEFAULT 0   -- 0 = Não comprado, 1 = Comprado
);
```

### Inserindo um Produto no Banco usando Kotlin
```kotlin
fun cadastrarProduto(produto: Produto): Long {
    // 1. Abre a porta do armário (banco de dados) para gravação
    val db = this.writableDatabase

    // 2. Coloca os dados nas gavetas certas usando chaves dadas pelo banco
    val valores = ContentValues().apply {
        put("nome_produto", produto.nomeProduto)
        put("quantidade", produto.quantidade)
        put("preco", produto.preco)
        put("categoria", produto.categoria)
        put("comprado", if (produto.comprado) 1 else 0)
    }

    // 3. Executa o comando de cadastro e fecha a gaveta
    val idGerado = db.insert("lista_compras", null, valores)
    db.close()
    return idGerado
}
```

---

## 6. SESSÃO DE EXERCÍCIOS E DESAFIOS ACADÊMICOS

### Exercícios de Fixação Teórica
1.  **O que significa a sigla CRUD? Identifique qual parte do nosso aplicativo corresponde a cada letra.**
2.  **Por que as operações com banco de dados devem ser executadas em uma linha paralela (Coroutine/Thread secundária) no aplicativo?**
3.  **Qual a diferença entre usar o SQLite no próprio celular e usar um banco na nuvem como o Firebase? Liste 2 vantagens e 2 desvantagens.**

### Desafios Práticos (Atividades Extras para os alunos evoluírem o app)
*   **Desafio 1 (Nível Fácil):** Mude a mensagem padrão do estado de lista vazia no arquivo `MainActivity.kt` na função `EstadoListaVazia()`. Faça com que a explicação de como adicionar itens seja escrita em letras maiúsculas ou mude o ícone para outro de sua preferência.
*   **Desafio 2 (Nível Médio):** Crie uma nova categoria fixa na lista de categorias do diálogo chamada "Açougue" ou "Padaria". Mapeie uma nova cor no método `obterAtributosCategoria(categoria)`.
*   **Desafio 3 (Nível Avançado/Para nota):** Adicione um botão de "Limpar Tudo" na barra superior que exclua todos os produtos da tabela SQLite de uma única vez. Dica: você precisará criar um método chamado `excluirTodosOsProdutos()` em seu `DatabaseHelper.kt` que execute o comando SQL `DELETE FROM lista_compras` e chamá-lo de forma reativa do seu ViewModel.

---

# PARTE 2: SLIDES E ROTEIRO DE APRESENTAÇÃO
*Material estruturado para o professor usar como slides de apoio de projeção ou lousa.*

---

## [SLIDE 1] INTRODUÇÃO: CRIANDO UM APP DE LISTA DE COMPRAS
*   **Título:** Desenvolvendo com Banco de Dados e Kotlin
*   **Subtítulo:** Lista de Mercado Inteligente e Prática
*   **Apoio Visual:** Ilustração de um carrinho de mercado colorido no centro e o celular de controle.
*   **Foco da Explicação:** Apresentar a aula aos alunos. Deixar claro que eles escreverão um aplicativo completo de ponta a ponta que funciona off-line utilizando o SQLite nativo do Android.
*   **Pergunta de Interação com a Classe:** *"Quem aqui já foi ao mercado e esqueceu o papelzinho de compras em casa?"*

---

## [SLIDE 2] O QUE É E POR QUE USAR O SQLITE?
*   **Conceito Chave:** Persistência Local
*   **Tópicos para Lousa:**
    *   **SQLite** é uma biblioteca de software que representa um banco de dados SQL completo embutido no aparelho.
    *   Sem complexidades: Sem IPs, sem configurações de servidor pesadas e sem senhas complicadas.
    *   **Local vs Nuvem:** Os dados ficam gravados em um arquivo seguro dentro do celular. Não consome saldo de dados telefônicos dos usuários!
*   **Analogia Didática:** *"O SQLite é como um caderninho de anotações privado que você carrega na sua mochila (celular). Outros aplicativos não conseguem lê-lo, e você não precisa pagar nenhuma conta de internet para ler ou escrever nele."*

---

## [SLIDE 3] O CONCEITO DO CRUD NO MUNDO REAL
*   **Conceito Chave:** Operações Básicas de Qualquer Software
*   **Estrutura do CRUD:**
    *   **C - CREATE:** Adicionar um novo produto na lista de mercado (Gravação).
    *   **R - READ:** Mostrar os mantimentos organizados em formato de cards na tela (Consulta).
    *   **U - UPDATE:** Mudar o status de ativo para "Comprado" (riscado) ou editar informações (Modificação).
    *   **D - DELETE:** Remover o item que não vamos mais comprar clicando na lixeirinha (Remoção).
*   **Mensagem Curta:** Toda aplicação comercial moderna (Instagram, Uber, Bancos) é basicamente um CRUD bem maquiado!

---

## [SLIDE 4] CRIANDO A TABELA DO MERCADO (SQL)
*   **Visual do Framework:** Como estruturamos nossa planilha interna de dados:
| Coluna | Tipo SQLite | Descrição para os alunos |
| :--- | :--- | :--- |
| `id` | INTEGER | Gerado por sequência automática (Ex: 1, 2, 3...). |
| `nome_produto` | TEXT | Letras contendo o nome digitado (Ex: "Leite de Soja"). |
| `quantidade` | INTEGER | Número inteiro correspondente à compra mínima desejada. |
| `preco` | REAL | Número com ponto decimal contendo o valor. |
| `categoria` | TEXT | Texto contendo o tipo (Ex: "Limpeza"). |
| `comprado` | INTEGER | Salva 0 para "Ainda não comprado" e 1 para "Comprado". |

*   **Dica do Professor:** SQLite não possui armazenador boleano (True/False) puro nativo, por isso convertemos booleans no Kotlin para 0 e 1 no banco!

---

## [SLIDE 5] CREATE: SALVANDO DADOS NO DISCO
*   **Como o Kotlin interage com o comando do banco:**
    1.  O usuário digita no campo de texto e clica em **"Salvar"**.
    2.  Nosso ViewModel captura os textos.
    3.  A classe `DatabaseHelper` traduz esses dados em um dicionário chamado `ContentValues`.
    4.  Rodamos a escrita: `db.insert("lista_compras", null, valores)` que grava permanentemente no arquivo interno do celular.
*   **Discussão com o Aluno:** *"Se o aplicativo fechar de repente por falta de bateria na hora da compra, o que acontece com os dados cadastrados?"* (Resposta: Continuam seguros guardados no SQLite).

---

## [SLIDE 6] READ: EXIBINDO OS PRODUTOS
*   **Como os dados retornam do arquivo para a tela:**
    *   A tela usa uma Lista Inteligente (`LazyColumn` no Compose) que só carrega o que de fato cabe na tela física para celular.
    *   Usamos uma ferramenta especial do Android chamada de `Cursor`. ele lê a tabela do banco do celular de cima para baixo.
    *   Convertemos cada registro do cursor de volta em um objeto Kotlin `Produto`.
*   **Fluxo de Dados:**
    `SQLite arquivo .db --> DatabaseHelper --> ViewModel (StateFlow) --> Compose UI (Desenha a Tela)`

---

## [SLIDE 7] UPDATE, TEXTO RISCADO E REGRA DE NEGÓCIOS
*   **Visual de Acessibilidade e Feedback de Tela:**
    *   Ao tocar no botão de Checkbox, o status muda na tela.
    *   O Kotlin atualiza a linha no SQLite marcando o código do banco como `comprado = 1`.
    *   Aplicamos o efeito `TextDecoration.LineThrough` no texto do produto para dar um efeito lúdico de papel riscado de mercado.
    *   Exclusão lógica: O preço subtotal do item é atualizado e o nosso rodapé flutuante mostra o somatório em tempo real de forma automática.

---

## [SLIDE 8] DELETE: EXCLUINDO DADOS DO BANCO
*   **Deletando de forma Segura:**
    *   Para deletar algo no SQL, usamos a instrução chave primária única `id`. Isso evita excluir itens parecidos com nomes iguais.
    *   SQL executado por debaixo do capô:
        `DELETE FROM lista_compras WHERE id = X`
    *   O método `excluirProduto(id)` limpa o registro físico, liberando espaço no celular.
*   **Atenção de Segurança Acadêmica:** *"Por que não é seguro deletar pelo Nome do Produto?"* (Explicar que se deletarmos por 'Sabão', poderíamos excluir o Sabão de Limpeza e o Sabão de Banho sem querer! Por isso, sempre deletamos usando o ID exclusivo).

---

## [SLIDE 9] O CABEÇALHO DO VIEWMODEL (A ARQUITETURA MVVM)
*   **Por que o ViewModel é o herói do app?**
    *   Se o usuário virar o celular de lado (mudar orientação), o Android reinicia a interface visual.
    *   Com o padrão **MVVM**, o ViewModel guarda de forma isolada nosso estado e dados em memória, impedindo carregamentos repetitivos ou perda desnecessária nos estados temporários.
    *   Utilizamos Coroutines (`Dispatchers.IO`) para que as tarefas lentas de leitura e escrita do banco de dados ocorram em "segundo plano", deixando o aplicativo livre, fluido e sem nenhum travamento na tela para o usuário final!

---

## [SLIDE 10] CONCLUSÃO E EXTRAS EDUCACIONAIS
*   **Resumo Teórico Consolidador:**
    *   O banco **SQLite** é a melhor forma de iniciar os estudos de banco de dados mobília por ser rápido, leve e robusto.
    *   O **CRUD** é o pilar sobre o qual se estruturam a imensa maioria das aplicações comerciais modernas.
    *   A separação de pastas de código (Entidades, Helpers, ViewModels e Interfaces) facilita a manutenção do código quando trabalhamos em equipes reais.
*   **Atividades de Casa Propostas:** Escolha um dos 3 desafios da nossa apostila e envie a imagem da tela rodando em seu celular na próxima aula!

---


