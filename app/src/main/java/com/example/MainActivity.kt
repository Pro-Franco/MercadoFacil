package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Produto
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ListaComprasViewModel
import java.util.Locale
import androidx.compose.foundation.border
import androidx.compose.ui.unit.dp

/**
 * CLASSE PRINCIPAL (MainActivity)
 * 
 * Para alunos:
 * A MainActivity é a "porta de entrada" física do aplicativo Android.
 * Quando o usuário clica no ícone do aplicativo, o Android inicializa esta classe.
 * 
 * Utilizamos o Jetpack Compose como nossa ferramenta moderna para desenhar a interface gráfica do app.
 * O Jetpack Compose é "declarativo", ou seja, nós apenas descrevemos como a tela deve se parecer,
 * e o framework cuida de repintar tudo automaticamente quando nosso "Estado de Dados" (State) muda.
 */
class MainActivity : ComponentActivity() {

    // Instanciamos o nosso "Gerente de Dados" (ViewModel).
    // O Kotlin utiliza "by viewModels()" por debaixo dos panos para gerenciar o ciclo de vida do ViewModel 
    // e associá-lo automaticamente a esta Activity.
    private val viewModel: ListaComprasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Habilita o suporte de borda a borda (Edge-to-Edge). 
        // Isso faz com que a interface gráfica ocupe as partes traslúcidas do topo (Notch/Status Bar) e base da tela.
        enableEdgeToEdge()

        setContent {
            // Aplicamos o Tema personalizado de cores M3 do nosso aplicativo.
            MyApplicationTheme {
                // Renderiza o nosso Composable principal que monta toda a tela. (viewModel = viewModel)
                TelaIncial()
            }
        }
    }
}


@Composable
fun TelaIncial() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .border(
                    width = 2.dp,
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(20.dp)
        ) {

            Text(
                text = "Aqui você precisa encontrar a função correta da tela inicial.",
                color = Color.White,
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )

        }

    }
}


/**
 * COMPOSABLE PRINCIPAL: TelaListaCompras
 * 
 * Esta função desenha o esqueleto completo da tela (Barra Superior, Lista de Produtos, Total e o Botão Flutuante).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaListaCompras(viewModel: ListaComprasViewModel) {
    // Coleta o estado reativo de produtos diretamente do ViewModel.
    // Usamos 'collectAsStateWithLifecycle' para garantir que os dados deixem de ser processados quando o celular estiver desligado, economizando bateria.
    val produtos by viewModel.produtosState.collectAsStateWithLifecycle()
    
    // Coleta a soma monetária atualizada instantaneamente.
    val totalGeral by viewModel.totalCompra.collectAsStateWithLifecycle()

    // Controladores de estado (Variáveis mutáveis em memória do Compose) para controlar a exibição dos Diálogos.
    // O 'remember' faz com que a variável mantenha seu valor entre as recomposições (re-desenho) da tela.
    var mostrarDialogoNovoProduto by remember { mutableStateOf(false) }
    var produtoParaEditar by remember { mutableStateOf<Produto?>(null) }

    // Scaffold é um componente do Material Design 3 que fornece slots prontos para as áreas comuns de telas em celulares,
    // garantindo facilidade para colocar cabeçalhos, botões flutuantes e barramentos respeitando o tamanho de tela.
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // Cabeçalho da tela principal (AppBar)
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Ícone de Mercado",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Lista de Mercado",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
                )
            )
        },
        // Botão Flutuante Circular de Cadastro (Floating Action Button - FAB)
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogoNovoProduto = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding() // Garante que o botão não seja coberto pela barra flutuante de gestos do Android
                    .testTag("add_item_fab"),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add, 
                    contentDescription = "Botão para Adicionar Novo Produto"
                )
            }
        }
    ) { paddingDoMenu ->
        // Box serve para empilhar componentes verticalmente/horizontalmente ou por coordenadas de sobreposição.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingDoMenu)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Banner Explicativo/Apoio para reforço didático dos alunos
                BannerDidatico()

                // Se não houver nenhum item cadastrado no banco SQLite local, exibimos uma linda ilustração instrucional do carrinho vazio.
                if (produtos.isEmpty()) {
                    EstadoListaVazia()
                } else {
                    // Exibe a lista de itens de forma performática e fluida
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f) // Ocupa todo o espaço vertical livre restante
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp) // Espaçamento fixo uniforme de 8dp entre os cards
                    ) {
                        // A função 'items' cria componentes dinamicamente a partir dos produtos gravados no SQLite
                        items(
                            items = produtos,
                            key = { it.id ?: 0L } // Chave única para acelerar renderização ao mover itens na tela
                        ) { produto ->
                            ItemProdutoCard(
                                produto = produto,
                                onToggleComprado = { viewModel.alternarStatusComprado(produto) },
                                onExcluir = { produto.id?.let { id -> viewModel.excluirProdutoItem(id) } },
                                onEditar = { produtoParaEditar = produto }
                            )
                        }
                    }
                }

                // Rodapé fixo exibindo o somatório acumulado aproximado da compra em tempo real
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars), // Deixa visível mesmo com gesture bar na base
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TOTAL ESTIMADO DA COMPRA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "R$ ${String.format(Locale.getDefault(), "%.2f", totalGeral)}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (totalGeral > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("total_compra_text")
                            )
                        }
                        
                        Divider(
                            modifier = Modifier
                                .height(40.dp)
                                .width(1.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        )
                        
                        Column(horizontalAlignment = Alignment.End) {
                            val compradosTotal = produtos.count { it.comprado }
                            Text(
                                text = "DENTRO DO CARRINHO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "$compradosTotal de ${produtos.size} itens",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    // =====================================
    // DIÁLOGOS DE ENTRADA (CADASTRO E EDIÇÃO)
    // =====================================

    // Diálogo acionado ao tocar no botão circular "+"
    if (mostrarDialogoNovoProduto) {
        DialogoSalvarEditarProduto(
            titulo = "Adicionar Produto",
            onSalvar = { nome, quantidade, preco, categoria ->
                viewModel.cadastrarNovoProduto(nome, quantidade, preco, categoria)
                mostrarDialogoNovoProduto = false
            },
            onDismiss = { mostrarDialogoNovoProduto = false }
        )
    }

    // Diálogo acionado ao tocar no botão de lápis (Editar) no card do produto
    if (produtoParaEditar != null) {
        DialogoSalvarEditarProduto(
            titulo = "Editar Produto",
            produtoExistente = produtoParaEditar,
            onSalvar = { nome, quantidade, preco, categoria ->
                produtoParaEditar?.let { prodAnterior ->
                    viewModel.atualizarProdutoCadastrado(
                        id = prodAnterior.id ?: 0L,
                        nome = nome,
                        qtd = quantidade,
                        preco = preco,
                        categoria = categoria,
                        comprado = prodAnterior.comprado
                    )
                }
                produtoParaEditar = null
            },
            onDismiss = { produtoParaEditar = null }
        )
    }
}

/**
 * COMPOSABLE: BannerDidatico
 * 
 * Pequeno cabeçalho instrutivo na tela para motivar os alunos na leitura dos códigos locais do SQLite.
 */
@Composable
fun BannerDidatico() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Suporte de Ensino Acadêmico",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Apoio Acadêmico • Prática CRUD & SQLite",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Este aplicativo lê e salva dados no SQLite em tempo real. Veja o código em DatabaseHelper.kt - ProFranco ",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }
    }
}

/**
 * COMPOSABLE: EstadoListaVazia
 * 
 * Componente amigável e explicativo de tela vazia para quando o aluno/usuário está executando o app pela primeira vez.
 */
@Composable
fun EstadoListaVazia() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 60.dp, start = 32.dp, end = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Círculo colorido com o ícone de lista para visual chamativo
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.List,
                contentDescription = "Nenhum Produto Cadastrado",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(18.dp))
        
        Text(
            text = "Sua compras estão vazias",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(6.dp))
        
        Text(
            text = "Toque no botão circular '+' na ponta inferior direita para inserir um novo mantimento em sua tabela local SQLite.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

/**
 * COMPOSABLE: ItemProdutoCard
 * 
 * Componente que exibe e organiza as informações de um único produto em forma de Card interativo.
 */
@Composable
fun ItemProdutoCard(
    produto: Produto,
    onToggleComprado: () -> Unit,
    onExcluir: () -> Unit,
    onEditar: () -> Unit
) {
    // Muda suavemente as cores de fundo conforme o checkbox é marcado (Comprado vs Não comprado)
    val corFundoCard by animateColorAsState(
        targetValue = if (produto.comprado) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "transicao_cor_card"
    )

    // Detalhe visual de categorização rápida
    val (corCategoria, iconeCategoria) = obterAtributosCategoria(produto.categoria)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = corFundoCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .minimumInteractiveComponentSize(), // Garante acessibilidade no toque
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox interativo didaticamente conectado com a função alternar status de comprado
            Checkbox(
                checked = produto.comprado,
                onCheckedChange = { onToggleComprado() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("checkbox_${produto.id}")
            )
            
            Spacer(modifier = Modifier.width(6.dp))

            // Informações Internas do Produto
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Texto do produto (aplica estilo "Riscado" - LineThrough quando já estiver mercado comprado)
                    Text(
                        text = produto.nomeProduto,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (produto.comprado) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (produto.comprado) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("item_nome_${produto.id ?: 0L}")
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Chip visual indicando a categoria selecionada do SQLite
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(corCategoria.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = iconeCategoria,
                                contentDescription = null,
                                tint = corCategoria,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = produto.categoria,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = corCategoria
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Exibe Quantidade e Preços de forma bem visual
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Qtd: ${produto.quantidade}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "Un: R$ ${String.format(Locale.getDefault(), "%.2f", produto.preco)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "Subtotal: R$ ${String.format(Locale.getDefault(), "%.2f", produto.valorTotalItem)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = if (produto.comprado) 0.5f else 1.0f)
                    )
                }
            }

            // Ações do Card (Editar e Deletar)
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Botão de Editar
                IconButton(
                    onClick = onEditar,
                    modifier = Modifier.size(40.dp).testTag("edit_button_${produto.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar produto no SQLite",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                
                // Botão de Excluir
                IconButton(
                    onClick = onExcluir,
                    modifier = Modifier.size(40.dp).testTag("delete_button_${produto.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Excluir dados do SQLite",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * COMPOSABLE DIALOGO: DialogoSalvarEditarProduto
 * 
 * Diálogo unificado que renderiza as caixas de texto estruturadas para preencher Nome, Quantidade, Preço e Categorias de itens.
 */
@Composable
fun DialogoSalvarEditarProduto(
    titulo: String,
    produtoExistente: Produto? = null,
    onSalvar: (nome: String, quantidade: Int, preco: Double, categoria: String) -> Unit,
    onDismiss: () -> Unit
) {
    // Inicializa os campos baseado no produto escolhido para editar, ou vazios para caso seja um cadastro novo
    var campoNome by remember { mutableStateOf(produtoExistente?.nomeProduto ?: "") }
    var campoQtd by remember { mutableStateOf(produtoExistente?.quantidade?.toString() ?: "1") }
    var campoPreco by remember { mutableStateOf(produtoExistente?.preco?.toString() ?: "") }
    var categoriaSelecionada by remember { mutableStateOf(produtoExistente?.categoria ?: "Alimentos") }

    // Controladores de erro
    var erroNome by remember { mutableStateOf(false) }
    var erroPreco by remember { mutableStateOf(false) }

    // Categorias padrão para demonstração acadêmica
    val listaCategorias = listOf("Alimentos", "Bebidas", "Limpeza", "Higiene", "Outros")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = titulo, 
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        },
        // O corpo do diálogo renderiza as entradas e instruções
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Caixa do Nome do Produto
                OutlinedTextField(
                    value = campoNome,
                    onValueChange = { 
                        campoNome = it
                        erroNome = false
                    },
                    label = { Text("Nome do Produto (ex: Leite)") },
                    placeholder = { Text("Ex: Feijão, Arroz, Detergente") },
                    isError = erroNome,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("product_name_input")
                )
                if (erroNome) {
                    Text("Preencha o nome do item para salvar", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                }

                // Linha dupla: Quantidade e Preço unitário
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Entrada de quantidade (Focado em Inteiros)
                    OutlinedTextField(
                        value = campoQtd,
                        onValueChange = { text ->
                            // Permite apenas digitação numérica simples de inteiros
                            if (text.isEmpty() || text.all { it.isDigit() }) {
                                campoQtd = text
                            }
                        },
                        label = { Text("Qtd") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("product_qty_input")
                    )

                    // Entrada de preço unitário (Focado em valores do tipo monetário/Double)
                    OutlinedTextField(
                        value = campoPreco,
                        onValueChange = { text ->
                            // Validação simples para aceitar pontos decimais
                            if (text.isEmpty() || text.all { it.isDigit() || it == '.' }) {
                                campoPreco = text
                            }
                            erroPreco = false
                        },
                        label = { Text("Preço Unitário R$") },
                        placeholder = { Text("Ex: 4.50") },
                        isError = erroPreco,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.5f).testTag("product_price_input")
                    )
                }
                if (erroPreco) {
                    Text("Informe um preço válido (use '.' para centavos)", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Seletor Didático Horizontal de Categorias em Chips
                Text(
                    text = "Escolha a Categoria do Produto:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listaCategorias.forEach { categoria ->
                        val selecionada = (categoria == categoriaSelecionada)
                        val (corCat, _) = obterAtributosCategoria(categoria)
                        
                        // Custom Chip de visual altamente interativo
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selecionada) corCat else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { categoriaSelecionada = categoria }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .minimumInteractiveComponentSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = categoria,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selecionada) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        // Botões de Ação do Diálogo
        confirmButton = {
            Button(
                onClick = {
                    // Validação simplificada para alunos:
                    val nomeLongoSemEspacos = campoNome.trim()
                    val quantidadeInt = campoQtd.toIntOrNull() ?: 1
                    val precoDouble = campoPreco.toDoubleOrNull() ?: 0.0

                    if (nomeLongoSemEspacos.isEmpty()) {
                        erroNome = true
                        return@Button
                    }
                    if (campoPreco.isEmpty() || precoDouble <= 0.0) {
                        erroPreco = true
                        return@Button
                    }

                    // Se passou nas validações, salva de fato no SQLite e fecha o diálogo
                    onSalvar(nomeLongoSemEspacos, quantidadeInt, precoDouble, categoriaSelecionada)
                },
                modifier = Modifier.testTag("save_product_button")
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

/**
 * FUNÇÃO DE APOIO DIDÁTICO: obterAtributosCategoria
 * 
 * Retorna cores contrastantes e ícones de mercado específicos para cada tipo de produto, 
 * melhorando a identificação rápida e o design limpo.
 */
@Composable
fun obterAtributosCategoria(categoria: String): Pair<Color, ImageVector> {
    return when (categoria) {
        "Alimentos" -> Pair(Color(0xFF2E7D32), Icons.Default.AddCircle) // Verde
        "Bebidas" -> Pair(Color(0xFF1565C0), Icons.Default.Star) // Azul
        "Limpeza" -> Pair(Color(0xFFE65100), Icons.Default.Refresh) // Laranja
        "Higiene" -> Pair(Color(0xFF6A1B9A), Icons.Default.Person) // Roxo
        else -> Pair(Color(0xFF455A64), Icons.Default.Info) // Cinza escuro (Outros)
    }
}


