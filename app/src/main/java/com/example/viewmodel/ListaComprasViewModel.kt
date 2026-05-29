package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.db.DatabaseHelper
import com.example.model.Produto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * CONCEITOS BÁSICOS:
 * 
 * O que é um ViewModel?
 * Em aplicativos modernos (padrão arquitetural MVVM - Model-View-ViewModel),
 * o ViewModel age como um "Gerente de Dados" ou intermediário entre a tela (Interface Grafica)
 * e os dados (Banco de Dados).
 * 
 * Por que usar o ViewModel?
 * 1. Sobrevivência à Rotação de Tela: Se o usuário gira o celular, o Android recria a tela inteira.
 *    O ViewModel continua vivo na memória, impedindo que os dados digitados ou carregados se percam.
 * 2. Separação de Código: A tela só desenha coisas na tela. O controle dos dados e chamadas SQL
 *    ficam isolados no ViewModel. Isso torna o código fácil de testar, organizar e explicar.
 * 3. Reatividade: O ViewModel emite novos dados e a tela reagrupa e de atualiza automaticamente (Recomposição).
 */
class ListaComprasViewModel(application: Application) : AndroidViewModel(application) {

    // Criamos uma instância do nosso DatabaseHelper para comunicar diretamente com o SQLite.
    // Usamos o 'application' context para inicializar o helper com segurança contra memory leaks.
    private val dbHelper = DatabaseHelper(application)

    // _produtos é o fluxo interno mutável (segredo nosso). Só nós aqui dentro podemos alterar.
    private val _produtos = MutableStateFlow<List<Produto>>(emptyList())
    // produtosState é exposto publicamente como IMUTÁVEL (StateFlow). A tela apenas escuta/lê o fluxo.
    val produtosState: StateFlow<List<Produto>> = _produtos.asStateFlow()

    // Guardará a soma total calculada dos produtos cadastrados
    private val _totalCompra = MutableStateFlow(0.0)
    val totalCompra: StateFlow<Double> = _totalCompra.asStateFlow()

    // Inicializador do ViewModel. Roda logo que o ViewModel é instanciado.
    init {
        //carregarProdutos()
    }

    /**
     * READ (Célula de busca)
     * Busca os dados gravados no banco de dados local (SQLite)
     * e atualiza o fluxo reativo do StateFlow para repintar a tela do usuário.
     */
    fun carregarProdutos() {
        // Inicializamos uma "Coroutine" (Thread secundária/Corotina).
        // Consultar banco de dados na Thread Principal do celular pode causar travamento (ANR).
        // Usamos Dispatchers.IO para operações de entrada e saída de dados de forma assíncrona.
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Executa a busca direta de itens na tabela do SQLite.
                val listaCompleta = dbHelper.buscarTodosOsProdutos()
                
                // Emite o novo resultado para atualizar o estado observado pela tela.
                //_produtos.value = listaCompleta
                
                // Atualiza o valor monetário total somado de todos os bens adicionados.
                //calcularTotal(listaCompleta)


            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * CREATE (Célula de inserção)
     * Cadastra um novo produto na lista e atualiza a interface gráfica.
     */
    fun cadastrarNovoProduto(nome: String, qtd: Int, preco: Double, categoria: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // Cria um objeto Produto a partir do que foi digitado nas caixas de texto.
            val novoProduto = Produto(
                nomeProduto = nome,
                quantidade = qtd,
                preco = preco,
                categoria = categoria,
                comprado = false // Itens iniciam sempre como não comprados por padrão.
            )
            // Salva no SQLite
            dbHelper.cadastrarProduto(novoProduto)
            
            // Recarrega todos os produtos atualizando a tela logo em seguida.
            carregarProdutos()
        }
    }

    /**
     * UPDATE (Célula de modificação de dados cadastrados)
     * Altera detalhes como nome, preço, quantidade ou categoria de um produto existente.
     */
    fun atualizarProdutoCadastrado(id: Long, nome: String, qtd: Int, preco: Double, categoria: String, comprado: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val produtoParaAtualizar = Produto(
                id = id,
                nomeProduto = nome,
                quantidade = qtd,
                preco = preco,
                categoria = categoria,
                comprado = comprado
            )
            // Atualiza de fato no SQLite
            dbHelper.atualizarProduto(produtoParaAtualizar)
            
            // Recarrega para refletir na tela
            carregarProdutos()
        }
    }

    /**
     * UPDATE (Alterna o status de COMPRADO)
     * Quando marcamos o checkbox da lista, chamamos este método prático.
     */
    fun alternarStatusComprado(produtoOld: Produto) {
        viewModelScope.launch(Dispatchers.IO) {
            // Cria uma nova instância do produto invertendo o boolean de comprado (boas práticas).
            val produtoModificado = produtoOld.copy(comprado = !produtoOld.comprado)
            
            // Salva a alteração de status na tabela SQLite
            dbHelper.atualizarProduto(produtoModificado)
            
            // Recarrega dados e recalcula totais
            carregarProdutos()
        }
    }

    /**
     * DELETE (Célula de remoção de dados)
     * Exclui permanentemente o item do banco de dados local.
     */
    fun excluirProdutoItem(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            // Exclui no SQLite
            //dbHelper.excluirProduto(id)
            
            // Atualiza o estado da tela removendo o item excluído
            carregarProdutos()
        }
    }

    /**
     * Regra de Negócio Didática:
     * Calcula o total acumulado que o usuário terá que pagar no caixa do mercado.
     * Soma apenas itens *multiplicados por sua respectiva quantidade*.
     */
    private fun calcularTotal(produtosList: List<Produto>) {
        var somaAcumulada = _totalCompra.value
        for (item in produtosList) {
            // Se o item já foi marcado como comprado ou desejado, 
            // somamos seu valor total calculando (quantidade * preço).
            somaAcumulada += item.preco

        }
        // Atualiza a variável observada
        _totalCompra.value = somaAcumulada
    }
}
