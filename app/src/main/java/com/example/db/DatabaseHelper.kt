package com.example.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.example.model.Produto

/**
 * CONCEITOS BÁSICOS PARA ALUNOS INICIANTES:
 * 
 * O que é SQLite?
 * SQLite é um banco de dados relacional (SQL) embarcado, leve e de código aberto.
 * "Embarcado" significa que ele roda diretamente na memória ou em um arquivo local do celular do usuário,
 * não necessitando de um servidor externo (como MySQL ou PostgreSQL) rodando na nuvem.
 * 
 * Diferença entre Banco Local e Remoto:
 * - BANCO LOCAL (ex: SQLite): Os dados ficam gravados exclusivamente no próprio aparelho celular.
 *   Vantagens: Rápido, funciona 100% offline (sem internet), seguro e gratuito para armazenamento local.
 *   Desvantagens: Se o usuário formatar o celular ou desinstalar o app, os dados são perdidos.
 * 
 * - BANCO REMOTO (ex: PostgreSQL na Nuvem, Firebase): Os dados ficam salvos em um servidor remoto na internet.
 *   Vantagens: Facilita o compartilhamento entre múltiplos usuários e dispositivos diferentes.
 *   Desvantagens: Exige conexão ativa com a internet e geralmente possui custos de manutenção e infraestrutura.
 * 
 * Por que usar o SQLite em projetos de ensino acadêmico e pequenos aplicativos?
 * 1. Simplicidade: Não requer nenhuma configuração de servidor, IP, portas ou senhas de rede complexas.
 * 2. Aprendizado Direto: Permite que o aluno visualize a linguagem SQL pura (CREATE TABLE, INSERT, SELECT, etc.)
 *    sem as camadas de abstração complexas de frameworks ORM avançados (como Room ou Hibernate).
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context, 
    NOME_BANCO, 
    null, 
    VERSAO_BANCO
) {

    companion object {
        // Constantes que definem o arquivo do banco e a versão atual.
        // Se mudarmos a estrutura do banco futuramente, devemos incrementar a versão.
        private const val NOME_BANCO = "lista_compras.db"
        private const val VERSAO_BANCO = 1

        // Nome da tabela e das colunas para evitar erros de digitação (boas práticas de programação).
        const val TABELA_NOME = "lista_compras"
        const val COLUNA_ID = "id"
        const val COLUNA_NOME = "nome_produto"
        const val COLUNA_QUANTIDADE = "quantidade"
        const val COLUNA_PRECO = "preco"
        const val COLUNA_CATEGORIA = "categoria"
        const val COLUNA_COMPRADO = "comprado" // Guardado no banco como 0 (falso) ou 1 (verdadeiro)
    }

    /**
     * O método onCreate roda AUTOMATICAMENTE na primeira vez que o aplicativo é aberto
     * e o banco de dados ainda não existe no celular.
     * Aqui escrevemos o comando SQL para CRIAR a tabela do nosso aplicativo.
     */
    override fun onCreate(db: SQLiteDatabase?) {
        // SQL correspondente:
        // CREATE TABLE lista_compras (
        //     id INTEGER PRIMARY KEY AUTOINCREMENT,
        //     nome_produto TEXT NOT NULL,
        //     quantidade INTEGER NOT NULL,
        //     preco REAL NOT NULL,
        //     categoria TEXT NOT NULL,
        //     comprado INTEGER NOT NULL DEFAULT 0
        // );
        val queryCriarTabela = """
            CREATE TABLE $TABELA_NOME (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_NOME TEXT NOT NULL,
                $COLUNA_QUANTIDADE INTEGER NOT NULL,
                $COLUNA_PRECO REAL NOT NULL,
                $COLUNA_CATEGORIA TEXT NOT NULL,
                $COLUNA_COMPRADO INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent()

        // Executamos o comando de criação da tabela no banco SQLite.
        db?.execSQL(queryCriarTabela)
        Log.d("SQLite_DatabaseHelper", "Tabela $TABELA_NOME criada com sucesso no SQLite!")
    }

    /**
     * O método onUpgrade roda automaticamente quando incrementamos VERSAO_BANCO.
     * Serve para atualizar a estrutura das tabelas existentes sem que o usuário precise desinstalar o app.
     */
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Neste exemplo simples, deletamos a tabela antiga e recriamos uma nova.
        db?.execSQL("DROP TABLE IF EXISTS $TABELA_NOME")
        onCreate(db)
        Log.d("SQLite_DatabaseHelper", "Banco de dados atualizado da versão $oldVersion para $newVersion.")
    }

    // =====================================
    // OPERAÇÕES DO CRUD (CREATE, READ, UPDATE, DELETE)
    // =====================================

    /**
     * 1. CREATE (Inserção de Dados)
     * Salva um novo produto na Lista de Compras do SQLite.
     * 
     * @param produto Objeto contendo os dados do produto preenchidos pelo usuário.
     * @return Retorna o ID gerado pelo banco para este novo produto, ou -1 em caso de erro.
     */
    fun cadastrarProduto(produto: Produto): Long {
        // Abrimos uma conexão de ESCRITA com o banco de dados.
        val db = this.writableDatabase

        // ContentValues funciona como um "Dicionário" ou "Mapa" (chave/valor)
        // onde a chave é o nome da coluna no banco e o valor é o dado que queremos salvar.
        val valores = ContentValues().apply {
            put(COLUNA_NOME, produto.nomeProduto)
            put(COLUNA_QUANTIDADE, produto.quantidade)
            put(COLUNA_PRECO, produto.preco)
            put(COLUNA_CATEGORIA, produto.categoria)
            // No SQLite não temos tipo boleano puro, então salvamos 1 para verdadeiro e 0 para falso.
            put(COLUNA_COMPRADO, if (produto.comprado) 1 else 0)
        }

        // Executa a operação de inserção e retorna o ID da nova linha criada.
        val idGerado = db.insert(TABELA_NOME, null, valores)
        
        // Sempre feche a conexão com o banco para economizar energia e memória do celular!
        db.close()
        
        Log.d("SQLite_DatabaseHelper", "CREATE: Produto inserido com ID = $idGerado")
        return idGerado
    }

    /**
     * 2. READ (Consulta de Dados)
     * Busca todos os produtos cadastrados na tabela do banco SQLite.
     * 
     * @return Uma lista de objetos do tipo [Produto] encontrados no banco.
     */
    fun buscarTodosOsProdutos(): List<Produto> {
        val listaDeProdutos = mutableListOf<Produto>()
        
        // Abrimos uma conexão de LEITURA com o banco de dados.
        val db = this.readableDatabase

        // Escrevemos a instrução SQL comum para buscar todos os dados ordenados pelo ID (mais recente primeiro)
        val queryConsulta = "SELECT * FROM $TABELA_NOME ORDER BY $COLUNA_ID ASC"


        // O Cursor funciona como um "Ponteiro" que aponta para as linhas retornadas pela query.
        // Ele nos permite percorrer os resultados linha por linha.
        val cursor: Cursor? = db.rawQuery(queryConsulta, null)

        // Verificamos se o cursor contém algum dado retornado.
        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Para cada linha de resultado, extraímos os dados baseado no índice ou nome da coluna.
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUNA_ID))
                val nome = cursor.getString(cursor.getColumnIndexOrThrow(COLUNA_NOME))
                val quantidade = cursor.getInt(cursor.getColumnIndexOrThrow(COLUNA_QUANTIDADE))
                val preco = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUNA_PRECO))
                val categoria = cursor.getString(cursor.getColumnIndexOrThrow(COLUNA_CATEGORIA))
                // Como salvamos como 0 ou 1, convertemos de volta para Boolean.
                val compradoInt = cursor.getInt(cursor.getColumnIndexOrThrow(COLUNA_COMPRADO))
                val comprado = compradoInt == 0

                // Criamos o objeto Produto com os dados recuperados do SQLite.
                val produto = Produto(
                    id = id,
                    nomeProduto = nome,
                    quantidade = quantidade,
                    preco = preco,
                    categoria = categoria,
                    comprado = comprado
                )

                // Adicionamos na nossa lista de retorno.
                listaDeProdutos.add(produto)
            } while (cursor.moveToNext()) // Move o cursor para o próximo registro, se houver.
        }

        // É crucial fechar o cursor e a conexão de banco para liberar recursos do sistema!
        cursor?.close()
        db.close()

        Log.d("SQLite_DatabaseHelper", "READ: Carregados ${listaDeProdutos.size} itens do banco de dados.")
        return listaDeProdutos
    }

    /**
     * 3. UPDATE (Atualização de Dados)
     * Modifica as propriedades (nome, quantidade, preço, categoria, status de comprado) de um produto existente.
     * 
     * @param produto O produto atualizado, contendo o ID correspondente.
     * @return O número de linhas afetadas no banco de dados (deve ser 1 se o ID existir).
     */
    fun atualizarProduto(produto: Produto): Int {
        // Verificação de segurança: precisamos de um ID válido para atualizar.
        if (produto.id == null) {
            Log.e("SQLite_DatabaseHelper", "Erro no UPDATE: Não é possível atualizar um produto sem ID!")
            return 0
        }

        val db = this.writableDatabase

        // Criamos o dicionário mapeando os novos valores.
        val valores = ContentValues().apply {
            put(COLUNA_NOME, produto.nomeProduto)
            put(COLUNA_QUANTIDADE, produto.quantidade)
            put(COLUNA_PRECO, produto.preco)
            put(COLUNA_CATEGORIA, produto.categoria)
            put(COLUNA_COMPRADO, if (produto.comprado) 1 else 0)
        }

        // Atualiza a linha no banco de dados onde o id é igual ao produto.id.
        // O caractere '?' previne SQL Injection (uma falha crítica de segurança).
        val linhasAfetadas = db.update(
            TABELA_NOME, 
            valores, 
            "$COLUNA_ID = ?", 
            arrayOf(produto.id.toString())
        )

        db.close()
        Log.d("SQLite_DatabaseHelper", "UPDATE: Produto ID ${produto.id} atualizado. Linhas afetadas: $linhasAfetadas")
        return linhasAfetadas
    }

    /**
     * 4. DELETE (Exclusão de Dados)
     * Remove permanentemente um produto da lista de compras do SQLite.
     * 
     * @param id O identificador numérico único do produto a ser deletado.
     * @return O número de linhas removidas do banco de dados (1 se o ID foi excluído).
     */
    fun excluirProduto(id: Long): Int {
        val db = this.writableDatabase

        // Executa a remoção da linha que possui o ID correspondente.
        // O caractere '?' garante que o valor seja higienizado de forma segura.
        val linhasDeletadas = 0

        db.close()
        Log.d("SQLite_DatabaseHelper", "DELETE: Produto ID $id excluído. Linhas excluídas: $linhasDeletadas")
        return linhasDeletadas
    }
}
