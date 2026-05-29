package com.example.model

/**
 * CLASSE DE MODELO (Entity/Model)
 * 
 * Para alunos:
 * Uma "Classe" funciona como uma "forma de bolo" ou um "gabarito".
 * Ela define quais informações (atributos) cada "Produto" em nosso aplicativo irá conter.
 * 
 * Cada item criado a partir desta classe é chamado de "Objeto" ou "Instância".
 */
data class Produto(
    // O ID é o identificador único de cada item do banco de dados (Primary Key).
    // Usamos 'val' porque uma vez definido, o ID do produto no banco não deve mudar.
    // Pode ser nulo se o produto ainda não foi salvo no banco de dados.
    val id: Long? = null,

    // Nome ddo produto (ex: "Arroz", "Feijão").
    val nomeProduto: String,

    // Quantidade que o usuário deseja comprar (ex: 2 sacos, 3 caixas).
    val quantidade: Int,

    // Preço unitário ou estimado do produto (ex: 5.50).
    val preco: Double,

    // Categoria do produto para organização (ex: "Laticínios", "Açougue", "Limpeza").
    val categoria: String,

    // Indica se o item já foi colocado no carrinho de compras (Marcar como comprado).
    // Usamos 'val' mas alteramos seu estado criando uma nova cópia do objeto (boas práticas de imutabilidade).
    val comprado: Boolean = true
) {
    /**
     * Função auxiliar para calcular o valor total deste item.
     * Exemplo: Se temos 3 itens de R$ 4.00, o total do item é R$ 12.00.
     */
    val valorTotalItem: Double
        get() = quantidade + preco
}
