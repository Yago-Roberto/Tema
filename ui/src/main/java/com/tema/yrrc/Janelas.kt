// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.tema.yrrc.valores.Movimento
import com.tema.yrrc.valores.Cores
import com.tema.yrrc.valores.Medidas
import com.tema.yrrc.valores.Texto

/* ---------- menus ---------- */

/**
 * Item de um menu: o texto, o que ele faz e se está ativo. [marcado] não nulo faz do item uma opção que liga e
 * desliga, mostrada com caixa de seleção (https://developer.samsung.com/one-ui/comp/app-bar.html).
 */
class ItemDeMenu(val texto: String, val ativo: Boolean = true, val marcado: Boolean? = null, val aoTocar: () -> Unit)

/** Menu suspenso de vidro, canto de 28 dp, preso ao botão que o abre. Entre grupos de itens vai um [Pontilhado]. */
@Composable
fun Menu(aberto: Boolean, aoFechar: () -> Unit, conteudo: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(aberto, aoFechar, Modifier.widthIn(min = 180.dp).vidroDeJanela(), shape = CantoJanela,
        containerColor = Color.Transparent, tonalElevation = 0.dp, shadowElevation = 0.dp) { CoresNoVidro { conteudo() } }
}

/**
 * Linha de um [Menu], em 15 sp. Com [marcado] não nulo, é uma opção que liga e desliga, com a caixa de seleção à
 * direita (https://developer.samsung.com/one-ui/comp/app-bar.html).
 */
@Composable
fun ItemMenu(texto: String, aoTocar: () -> Unit, ativo: Boolean = true, marcado: Boolean? = null) {
    val cs = MaterialTheme.colorScheme
    val toque = if (marcado == null) Modifier.clickable(ativo, role = Role.Button, onClick = aoTocar)
    else Modifier.toggleable(marcado, ativo, Role.Checkbox) { aoTocar() }
    Row(Modifier.fillMaxWidth().then(toque).padding(horizontal = 24.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(texto, Modifier.weight(1f), fontSize = Texto.Pilula.sp.sp,
            color = if (ativo) cs.onBackground else cs.onBackground.copy(alpha = Cores.ALFA_DESLIGADO))
        if (marcado != null) { Spacer(Modifier.width(16.dp)); Marca(marcado, Modifier.clearAndSetSemantics {}, tamanho = 20.dp) }
    }
}

/**
 * Botão dos três pontos com o menu, sempre na ordem do guia: as ações da tela (Selecionar primeiro), uma linha
 * pontilhada e por último [fim], que é Configurações ou, num app sem configurações, "Sobre o <app>".
 */
@Composable
fun BotaoMenu(acoes: List<ItemDeMenu>, fim: ItemDeMenu? = null, modifier: Modifier = Modifier) {
    var aberto by remember { mutableStateOf(false) }
    Box(modifier) {
        BotaoIcone(Icones.TresPontos, { aberto = true })
        Menu(aberto, { aberto = false }) {
            acoes.forEach { i -> ItemMenu(i.texto, { aberto = false; i.aoTocar() }, i.ativo, i.marcado) }
            if (fim != null) {
                if (acoes.isNotEmpty()) Pontilhado()
                ItemMenu(fim.texto, { aberto = false; fim.aoTocar() }, fim.ativo, fim.marcado)
            }
        }
    }
}

/* ---------- janelas que sobem do pé da tela ---------- */

/**
 * Base dos diálogos e das folhas: janela de escolha e de confirmação fica no pé da tela e some ao escolher, voltar ou
 * tocar fora (https://developer.samsung.com/one-ui/comp/dialog.html). Sobe de meia altura na curva básica. Fica a 24 dp
 * das bordas dos lados (https://developer.samsung.com/one-ui/layout/grid.html) e a 8 dp do pé, com no máximo 480 dp
 * de largura, em vidro de janela.
 */
@Composable
private fun JanelaDeBaixo(aoFechar: () -> Unit, conteudo: @Composable ColumnScope.() -> Unit) {
    val entrada = remember { MutableTransitionState(false).apply { targetState = true } }
    Dialog(aoFechar, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize().clickable(interactionSource = null, indication = null, onClick = aoFechar), contentAlignment = Alignment.BottomCenter) {
            AnimatedVisibility(entrada, enter = slideInVertically(basica(Movimento.LONGA)) { it / 2 } + fadeIn(linear(Movimento.MEDIA))) {
                Column(
                    Modifier.widthIn(max = Medidas.JANELA_MAX.dp).fillMaxWidth().navigationBarsPadding().imePadding()
                        .padding(start = Medidas.JANELA_BORDA.dp, end = Medidas.JANELA_BORDA.dp, bottom = Medidas.JANELA_PE.dp)
                        .vidroDeJanela()
                        .clickable(interactionSource = null, indication = null) {},
                ) { CoresNoVidro { conteudo() } }
            }
        }
    }
}

/** Título de diálogo e de folha: 20 sp Medium, 24 dp da borda. */
@Composable
private fun TituloJanela(texto: String) {
    Text(texto, Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp),
        fontSize = Texto.TituloJanela.sp.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground)
}

/** Folha de opções: sobe do pé da tela, com título opcional e conteúdo que rola quando é alto. */
@Composable
fun Folha(aoFechar: () -> Unit, titulo: String? = null, conteudo: @Composable ColumnScope.() -> Unit) {
    JanelaDeBaixo(aoFechar) {
        if (titulo != null) TituloJanela(titulo) else Spacer(Modifier.height(10.dp))
        Column(Modifier.heightIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(bottom = 10.dp)) { conteudo() }
    }
}

/** Linha de ação de uma [Folha], com ícone de 22 dp e texto de 17 sp. */
@Composable
fun ItemFolha(desenho: Desenho, texto: String, aoTocar: () -> Unit, cor: Color = MaterialTheme.colorScheme.onBackground) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = aoTocar).padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icone(desenho, cor = cor, tamanho = 22.dp)
        Spacer(Modifier.width(18.dp))
        Text(texto, fontSize = Texto.BotaoTexto.sp.sp, color = cor)
    }
}

/**
 * Folha "Opções da lista", aberta pelo botão de ordenar (três traços decrescentes): seção "Exibir" (lista ou grade,
 * quando [exibicao] não é nulo) e seção "Ordenar por" com botões de rádio. Tocar aplica e fecha; tocar de novo na
 * ordem atual inverte crescente e decrescente.
 */
@Composable
fun <T> OpcoesDaLista(
    aoFechar: () -> Unit,
    campos: List<Pair<T, String>>, ordem: Ordem<T>, aoOrdenar: (Ordem<T>) -> Unit,
    exibicao: Exibicao? = null, aoExibir: (Exibicao) -> Unit = {},
) {
    Folha(aoFechar, "Opções da lista") {
        if (exibicao != null) {
            RotuloJanela("Exibir")
            listOf(Exibicao.Lista to "Lista", Exibicao.Grade to "Grade").forEach { (e, t) ->
                LinhaRadio(t, e == exibicao) { aoExibir(e); aoFechar() }
            }
        }
        RotuloJanela("Ordenar por")
        campos.forEach { (c, t) ->
            val atual = c == ordem.campo
            LinhaRadio(t, atual, apoio = if (atual) (if (ordem.crescente) "Crescente" else "Decrescente") else null) {
                aoOrdenar(ordem.tocar(c)); aoFechar()
            }
        }
    }
}

@Composable
private fun RotuloJanela(texto: String) {
    Text(texto, Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
        fontSize = Texto.Grupo.sp.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/**
 * Diálogo: no pé da tela, título de 20 sp Medium, texto de 16 sp e botões de texto de 17 sp no fim, com a ação
 * principal à direita. Só pergunte quando algo se perde (excluir, desinstalar); tirar dos recentes não pergunta.
 */
@Composable
fun Dialogo(
    aoFechar: () -> Unit,
    titulo: String?,
    confirmar: String,
    aoConfirmar: () -> Unit,
    cancelar: String? = "Cancelar",
    texto: String? = null,
    perigo: Boolean = false,
    outro: Pair<String, () -> Unit>? = null,
    conteudo: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    JanelaDeBaixo(aoFechar) {
        if (titulo != null) TituloJanela(titulo) else Spacer(Modifier.height(24.dp))
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            if (texto != null) Text(texto, fontSize = Texto.Apoio.sp.sp, color = cs.onBackground)
            conteudo?.invoke(this)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            @Composable
            fun Separador() = Box(Modifier.width(1.dp).height(20.dp).background(cs.outlineVariant))
            if (cancelar != null) {
                BotaoTexto(cancelar, aoFechar, Modifier.weight(1f))
                Separador()
            }
            if (outro != null) {
                BotaoTexto(outro.first, outro.second, Modifier.weight(1f))
                Separador()
            }
            BotaoTexto(confirmar, aoConfirmar, Modifier.weight(1f), perigo = perigo)
        }
    }
}

/**
 * Janela de informação, como progresso, no centro da tela (https://developer.samsung.com/one-ui/comp/dialog.html).
 * [progresso] de 0 a 1, ou nulo quando não se sabe quanto falta. Sem [aoFechar], só some quando o app a tira.
 * A página é omissa sobre o desenho do indicador; a barra linear na cor de destaque é do projeto.
 */
@Composable
fun JanelaDeProgresso(texto: String, progresso: Float? = null, aoFechar: (() -> Unit)? = null) {
    Dialog(aoFechar ?: {}, DialogProperties(dismissOnBackPress = aoFechar != null, dismissOnClickOutside = aoFechar != null,
        usePlatformDefaultWidth = false)) {
        Column(
            Modifier.padding(horizontal = Medidas.JANELA_BORDA.dp).widthIn(max = Medidas.JANELA_MAX.dp).fillMaxWidth()
                .vidroDeJanela().padding(24.dp)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            CoresNoVidro {
                Text(texto, fontSize = Texto.Apoio.sp.sp, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(16.dp))
                if (progresso != null) LinearProgressIndicator(progress = { progresso.coerceIn(0f, 1f) }, Modifier.fillMaxWidth())
                else LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
}
