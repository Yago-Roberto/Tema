// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.amostra

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tema.yrrc.Abas
import com.tema.yrrc.Acao
import com.tema.yrrc.AcaoTopo
import com.tema.yrrc.BarraAcoes
import com.tema.yrrc.BarraPilula
import com.tema.yrrc.acimaDaBarra
import com.tema.yrrc.BotaoVoltarAoTopo
import com.tema.yrrc.BarraTopo
import com.tema.yrrc.BotaoPilula
import com.tema.yrrc.BotaoTexto
import com.tema.yrrc.Busca
import com.tema.yrrc.CabecalhoTitulo
import com.tema.yrrc.Cartao
import com.tema.yrrc.Dialogo
import com.tema.yrrc.Divisoria
import com.tema.yrrc.EspacoRolagem
import com.tema.yrrc.Folha
import com.tema.yrrc.Icone
import com.tema.yrrc.Icones
import com.tema.yrrc.JanelaDeProgresso
import com.tema.yrrc.ItemBarra
import com.tema.yrrc.ItemDeMenu
import com.tema.yrrc.ItemFolha
import com.tema.yrrc.ItemMenu
import com.tema.yrrc.Licenca
import com.tema.yrrc.Linha
import com.tema.yrrc.LinhaChave
import com.tema.yrrc.LocalVidro
import com.tema.yrrc.Marca
import com.tema.yrrc.Menu
import com.tema.yrrc.OpcoesDaLista
import com.tema.yrrc.Pilula
import com.tema.yrrc.Pontilhado
import com.tema.yrrc.RotuloSecao
import com.tema.yrrc.TelaLicencas
import com.tema.yrrc.TelaPesquisa
import com.tema.yrrc.TelaSobre
import com.tema.yrrc.TituloGrupo
import com.tema.yrrc.TopoSelecao
import com.tema.yrrc.Vazio
import com.tema.yrrc.GrupoOpcoes
import com.tema.yrrc.detalhe
import com.tema.yrrc.espacoDaBarra
import com.tema.yrrc.fonteVidro
import com.tema.yrrc.margemLateral
import com.tema.yrrc.noPe
import com.tema.yrrc.rememberHistoricoBusca
import com.tema.yrrc.rememberListaComCabecalho
import com.tema.yrrc.valores.Medidas
import dev.chrisbanes.haze.rememberHazeState

private val ABAS = listOf(
    ItemBarra(Icones.Lista, "Listas"),
    ItemBarra(Icones.Configuracoes, "Controles"),
    ItemBarra(Icones.Copiar, "Janelas"),
    ItemBarra(Icones.Grade, "Ícones"),
)

@Composable
fun Amostra(e: Estado) {
    when (e.tela) {
        Tela.Inicio -> Inicio(e)
        Tela.Pesquisa -> Pesquisa(e)
        Tela.Sobre -> {
            BackHandler { e.tela = Tela.Inicio }
            TelaSobre("Tema", "0.1.0", "Peças comuns dos apps Android, no estilo da One UI.",
                aoVoltar = { e.tela = Tela.Inicio }, aoLicencas = { e.tela = Tela.Licencas },
                aoInformacoes = {}, aoCodigo = {})
        }
        Tela.Licencas -> {
            val ctx = LocalContext.current
            val texto = remember { runCatching { ctx.assets.open("apache-2.0.txt").bufferedReader().use { it.readText() } }.getOrDefault("") }
            BackHandler { e.tela = Tela.Sobre }
            TelaLicencas(listOf(
                Licenca("Tema", "Yago Roberto Reis Costa", "Apache 2.0", texto),
                Licenca("AndroidX e Jetpack Compose", "The Android Open Source Project", "Apache 2.0", texto),
                Licenca("Haze", "Chris Banes", "Apache 2.0", texto),
            ), aoVoltar = { e.tela = Tela.Sobre })
        }
    }
}

@Composable
private fun Inicio(e: Estado) {
    val haze = rememberHazeState()
    BackHandler(e.selecionando) { e.sairDaSelecao() }
    CompositionLocalProvider(LocalVidro provides haze) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            when (e.aba) {
                0 -> Listas(e)
                1 -> Controles(e)
                2 -> Janelas(e)
                else -> IconesDoTema(e)
            }
            Box(Modifier.align(Alignment.BottomCenter).noPe()) {
                if (e.selecionando) {
                    BarraAcoes(listOf(
                        Acao(Icones.Compartilhar, "Compartilhar") {},
                        Acao(Icones.Copiar, "Copiar") {},
                        Acao(Icones.Pasta, "Mover") {},
                        Acao(Icones.Excluir, "Excluir") {},
                        Acao(Icones.Informacoes, "Detalhes") {},
                        Acao(Icones.Coracao, "Favoritar") {},
                    ), visivel = e.selecao.isNotEmpty())
                } else BarraPilula(ABAS, e.aba, { e.aba = it })
            }
        }
    }
    when (e.janela) {
        Janela.Folha -> Folha({ e.janela = Janela.Nenhuma }, "Compartilhar") {
            ItemFolha(Icones.Compartilhar, "Enviar arquivo", { e.janela = Janela.Nenhuma })
            ItemFolha(Icones.Copiar, "Copiar link", { e.janela = Janela.Nenhuma })
            ItemFolha(Icones.Salvar, "Salvar uma cópia", { e.janela = Janela.Nenhuma })
        }
        Janela.Opcoes -> OpcoesDaLista({ e.janela = Janela.Nenhuma },
            listOf(Campo.Nome to "Nome", Campo.Data to "Data", Campo.Tamanho to "Tamanho"), e.ordem, { e.ordem = it },
            exibicao = e.exibicao, aoExibir = { e.exibicao = it })
        Janela.Dialogo -> Dialogo({ e.janela = Janela.Nenhuma }, "Excluir 2 itens?", "Excluir", { e.janela = Janela.Nenhuma },
            texto = "Eles saem do aparelho e não dá para desfazer.", perigo = true)
        Janela.Progresso -> JanelaDeProgresso("Copiando 3 de 8 arquivos", 0.375f) { e.janela = Janela.Nenhuma }
        else -> {}
    }
}

@Composable
private fun Listas(e: Estado) {
    val estado = rememberListaComCabecalho("amostra.listas")
    val itens = ITENS.sortedWith(when (e.ordem.campo) {
        Campo.Nome -> compareBy<Item> { Busca.normal(it.nome) }
        Campo.Data -> compareBy<Item> { it.id }
        Campo.Tamanho -> compareBy<Item> { it.tamanho.length }
    }).let { if (e.ordem.crescente) it else it.reversed() }
    LazyColumn(Modifier.fillMaxSize().fonteVidro(), state = estado,
        contentPadding = PaddingValues(start = margemLateral(), end = margemLateral(), bottom = espacoDaBarra())) {
        item { CabecalhoTitulo() }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp)) {
                items(listOf("Todos", "Documentos", "Imagens", "Planilhas").size) { i ->
                    Pilula(listOf("Todos", "Documentos", "Imagens", "Planilhas")[i], e.filtro == i) { e.filtro = i }
                }
            }
        }
        for (grupo in listOf("Hoje", "Ontem")) {
            val doGrupo = itens.filter { it.grupo == grupo }
            item(key = "g$grupo") { TituloGrupo(com.tema.yrrc.valores.Regras.tituloGrupo(grupo, doGrupo.size), true, {}) }
            item(key = "c$grupo") { CartaoDeItens(e, doGrupo) }
        }
        item { EspacoRolagem(estado) }
    }
    // Voltar ao topo: na amostra a lista é curta, então aparece assim que o cabeçalho sai
    if (!e.selecionando) Box(Modifier.fillMaxSize()) {
        BotaoVoltarAoTopo(estado, Modifier.align(Alignment.BottomCenter).acimaDaBarra(), aPartirDe = 2)
    }
    if (e.selecionando) TopoSelecao(e.selecao.size, e.selecao.size == ITENS.size, {
        if (e.selecao.size == ITENS.size) e.selecao.clear() else { e.selecao.clear(); e.selecao.addAll(ITENS.map { it.id }) }
    }, estado)
    else BarraTopo("Listas", "${ITENS.size} itens", estado,
        acoes = listOf(AcaoTopo(Icones.Ordenar, { e.janela = Janela.Opcoes })),
        aoBuscar = { e.tela = Tela.Pesquisa },
        menu = listOf(ItemDeMenu("Selecionar") { e.selecionando = true }, ItemDeMenu("Criar pasta") {}),
        fimDoMenu = ItemDeMenu("Sobre o Tema") { e.tela = Tela.Sobre })
}

@Composable
private fun CartaoDeItens(e: Estado, itens: List<Item>) {
    Cartao {
        Column(Modifier.padding(vertical = 4.dp)) {
            itens.forEachIndexed { i, it ->
                if (i > 0) Divisoria(80.dp)
                val marcado = it.id in e.selecao
                Linha(it.nome, detalhe(it.tipo, it.tamanho, it.grupo),
                    aoTocar = { if (e.selecionando) { if (marcado) e.selecao.remove(it.id) else e.selecao.add(it.id) } },
                    aoSegurar = { e.selecionando = true; if (!marcado) e.selecao.add(it.id) },
                    inicio = {
                        if (e.selecionando) Marca(marcado, Modifier.padding(end = 4.dp))
                        Miniatura(it.tipo)
                    })
            }
        }
    }
}

@Composable
private fun Miniatura(tipo: String) {
    val cs = MaterialTheme.colorScheme
    Box(Modifier.size(Medidas.MINIATURA.dp).clip(RoundedCornerShape(Medidas.CANTO_MINIATURA.dp)).background(cs.surfaceContainerHigh),
        contentAlignment = Alignment.Center) {
        Text(tipo, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurfaceVariant)
    }
}

/** Tela de aba com cabeçalho que recolhe e conteúdo livre, para as abas que não são listas. */
@Composable
private fun TelaDeAba(nome: String, apoio: String?, conteudo: LazyListScope.() -> Unit) {
    val estado = rememberListaComCabecalho("amostra.$nome")
    LazyColumn(Modifier.fillMaxSize().fonteVidro(), state = estado,
        contentPadding = PaddingValues(start = margemLateral(), end = margemLateral(), bottom = espacoDaBarra())) {
        item { CabecalhoTitulo() }
        conteudo()
        item { EspacoRolagem(estado) }
    }
    BarraTopo(nome, apoio, estado, fimDoMenu = ItemDeMenu("Sobre o Tema") {})
}

@Composable
private fun Controles(e: Estado) = TelaDeAba("Controles", "Chaves, escolhas e botões") {
    item { RotuloSecao("Chaves") }
    item {
        Cartao {
            Column {
                LinhaChave("Sincronizar", "Liga e desliga na cor de destaque", e.chaveA) { e.chaveA = it }
                Divisoria(20.dp)
                LinhaChave("Mostrar ocultos", null, e.chaveB) { e.chaveB = it }
            }
        }
    }
    item { RotuloSecao("Escolha única") }
    item { GrupoOpcoes(listOf(0 to "Pequeno", 1 to "Médio", 2 to "Grande"), e.opcao) { e.opcao = it } }
    item { RotuloSecao("Abas dentro da tela") }
    item { Abas(listOf("Dia", "Semana", "Mês"), e.abaInterna, Modifier.padding(horizontal = 12.dp)) { e.abaInterna = it } }
    item { RotuloSecao("Botões") }
    item {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BotaoPilula("Instalar", {}, Modifier.fillMaxWidth(), desenho = Icones.Salvar)
            BotaoPilula("Abrir pasta", {}, Modifier.fillMaxWidth(), desenho = Icones.Pasta, principal = false)
            Row(verticalAlignment = Alignment.CenterVertically) {
                BotaoTexto("Cancelar", {})
                BotaoTexto("OK", {})
                Spacer(Modifier.weight(1f))
                Marca(true); Spacer(Modifier.width(12.dp)); Marca(false)
            }
        }
    }
    item { RotuloSecao("Cores do sistema") }
    item {
        // Para conferir no aparelho o que o sistema entrega com a paleta ligada e desligada
        val ctx = androidx.compose.ui.platform.LocalContext.current
        val escuro = androidx.compose.foundation.isSystemInDarkTheme()
        Cartao { Linha("Cores que o app recebe", com.tema.yrrc.coresDoSistema(ctx, escuro), {}) }
    }
    item { RotuloSecao("Lista vazia") }
    item { Vazio(Icones.Pasta, "Nenhum arquivo aqui", "Os arquivos que você abrir aparecem nesta lista.", botao = "Abrir arquivo", aoTocar = {}) }
}

@Composable
private fun Janelas(e: Estado) = TelaDeAba("Janelas", "Menus, folhas e diálogos") {
    item { RotuloSecao("Abrir") }
    item {
        Cartao {
            Column(Modifier.padding(vertical = 4.dp)) {
                Box {
                    Linha("Menu dos três pontos", "Vidro de janela, canto de 28 dp", { e.janela = Janela.Menu })
                    Menu(e.janela == Janela.Menu, { e.janela = Janela.Nenhuma }) {
                        ItemMenu("Selecionar", { e.janela = Janela.Nenhuma })
                        ItemMenu("Opções da lista", { e.janela = Janela.Opcoes })
                        ItemMenu("Páginas no modo noturno", { e.chaveB = !e.chaveB }, marcado = e.chaveB)
                        Pontilhado()
                        ItemMenu("Configurações", { e.janela = Janela.Nenhuma })
                    }
                }
                Divisoria(20.dp)
                Linha("Folha inferior", "Sobe do pé da tela", { e.janela = Janela.Folha })
                Divisoria(20.dp)
                Linha("Opções da lista", "Exibir e Ordenar por", { e.janela = Janela.Opcoes })
                Divisoria(20.dp)
                Linha("Diálogo", "Só quando algo se perde", { e.janela = Janela.Dialogo })
                Divisoria(20.dp)
                Linha("Progresso", "Janela de informação, no centro", { e.janela = Janela.Progresso })
            }
        }
    }
    item { RotuloSecao("Telas") }
    item {
        Cartao {
            Column(Modifier.padding(vertical = 4.dp)) {
                Linha("Pesquisa", "Recentes, sugestões e resultados", { e.tela = Tela.Pesquisa })
                Divisoria(20.dp)
                Linha("Sobre e licenças", null, { e.tela = Tela.Sobre })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconesDoTema(e: Estado) = TelaDeAba("Ícones", "${Icones.todos.size} desenhos comuns") {
    item {
        val cs = MaterialTheme.colorScheme
        Cartao {
            FlowRow(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Icones.todos.forEach { (nome, d) ->
                    Column(Modifier.width(78.dp).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icone(d)
                        Spacer(Modifier.height(6.dp))
                        Text(nome, fontSize = 11.sp, color = cs.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun Pesquisa(e: Estado) {
    val historico = rememberHistoricoBusca("amostra")
    BackHandler { e.tela = Tela.Inicio }
    TelaPesquisa(e.busca, { e.busca = it }, { e.tela = Tela.Inicio }, historico,
        dica = "Pesquisar arquivos",
        completar = { t -> Busca.completar(t, ITENS.flatMap { it.nome.split(" ") }) },
        sugestoes = {
            item { RotuloSecao("Arquivos recentes") }
            items(ITENS.take(3), key = { "s${it.id}" }) { Linha(it.nome, detalhe(it.tipo, it.tamanho), {}, inicio = { Miniatura(it.tipo) }) }
        },
    ) {
        val achados = Busca.filtrar(e.busca, ITENS) { "${it.nome} ${it.tipo}" }
        if (achados.isEmpty()) item { Vazio(Icones.Lupa, "Nada encontrado", "Tente outra palavra.") }
        else {
            item { RotuloSecao(if (achados.size == 1) "1 resultado" else "${achados.size} resultados") }
            items(achados, key = { "a${it.id}" }) { Linha(it.nome, detalhe(it.tipo, it.tamanho, it.grupo), {}, inicio = { Miniatura(it.tipo) }) }
        }
    }
}
