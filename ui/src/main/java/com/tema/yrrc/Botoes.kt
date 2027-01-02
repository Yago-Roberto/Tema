// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.tema.yrrc.valores.Movimento
import kotlinx.coroutines.delay
import com.tema.yrrc.valores.Cores
import com.tema.yrrc.valores.Medidas
import com.tema.yrrc.valores.Texto

/** O botão cede um pouco enquanto o dedo está nele. */
@Composable
fun Modifier.cede(toque: InteractionSource, ate: Float = 0.88f): Modifier {
    val apertado by toque.collectIsPressedAsState()
    // Curva básica, sem quique: o movimento assenta no lugar (https://developer.samsung.com/one-ui/motion/basic.html)
    val s by animateFloatAsState(if (apertado) ate else 1f, basica(Movimento.CURTA), label = "cede")
    return graphicsLayer { scaleX = s; scaleY = s }
}

/** Letra que diminui antes de um rótulo curto ser cortado, com a fonte do sistema aumentada. */
fun encolhe(maximo: Float) = TextAutoSize.StepBased(Texto.MINIMO_ENCOLHE.sp, maximo.sp, 0.5.sp)

/**
 * Botão só de ícone, solto, com 44 dp de área de toque. Segurar mostra o nome num pequeno balão perto do ícone, que
 * some ao tocar na tela ou depois de um tempo (https://developer.samsung.com/one-ui/comp/toast.html). O nome é também
 * o que o leitor de tela fala.
 */
@Composable
fun BotaoIcone(desenho: Desenho, aoTocar: () -> Unit, modifier: Modifier = Modifier,
               cor: Color = MaterialTheme.colorScheme.onBackground, tamanho: Dp = Medidas.BOTAO_ICONE.dp,
               ativo: Boolean = true, nome: String = desenho.nome) {
    val toque = remember { MutableInteractionSource() }
    val haptico = LocalHapticFeedback.current
    var balao by remember { mutableStateOf(false) }
    // Dentro da pílula de vidro do topo, o botão segue a medida dela (36 × 48 dp, como no Telefone)
    val noTopo = LocalBotaoDoTopo.current
    val (largura, altura) = if (noTopo != null && tamanho == Medidas.BOTAO_ICONE.dp) noTopo.width to noTopo.height else tamanho to tamanho
    Box(
        modifier.cede(toque).size(largura, altura).clip(CircleShape)
            .combinedClickable(toque, LocalIndication.current, enabled = ativo, role = Role.Button, onClick = aoTocar, onLongClick = {
                haptico.performHapticFeedback(HapticFeedbackType.LongPress)
                balao = true
            })
            .semantics { contentDescription = nome },
        contentAlignment = Alignment.Center,
    ) {
        IconeVivo(desenho, if (ativo) cor else cor.copy(alpha = Cores.ALFA_DESLIGADO))
        if (balao) Balao(nome) { balao = false }
    }
}

/** Medida dos botões dentro da pílula de vidro do topo; fora dela, nula. */
val LocalBotaoDoTopo = androidx.compose.runtime.staticCompositionLocalOf<androidx.compose.ui.unit.DpSize?> { null }

/** Balão com o nome do botão, em cima dele (embaixo, se não couber), preso dentro da tela. Some em 2,5 s. */
@Composable
private fun Balao(texto: String, aoSumir: () -> Unit) {
    LaunchedEffect(Unit) { delay(2500); aoSumir() }
    val folga = with(LocalDensity.current) { 8.dp.roundToPx() }
    val posicao = remember(folga) {
        object : PopupPositionProvider {
            override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
                val x = (anchorBounds.center.x - popupContentSize.width / 2)
                    .coerceIn(folga, (windowSize.width - popupContentSize.width - folga).coerceAtLeast(folga))
                val acima = anchorBounds.top - popupContentSize.height - folga
                val y = if (acima >= 0) acima else anchorBounds.bottom + folga
                return IntOffset(x, y)
            }
        }
    }
    Popup(popupPositionProvider = posicao, onDismissRequest = aoSumir, properties = PopupProperties(focusable = false, dismissOnClickOutside = true)) {
        Text(texto, Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.inverseSurface)
            .padding(horizontal = 12.dp, vertical = 6.dp),
            color = MaterialTheme.colorScheme.inverseOnSurface, fontSize = Texto.Detalhe.sp.sp, maxLines = 1)
    }
}

/**
 * Filtro em pílula, numa fila de filtros: só o escolhido tem a pílula neutra de 36 dp atrás, com o texto em negrito;
 * os outros ficam só no texto cinza, como na Galeria (escolha do Yago, 02/01/2027). A área de toque tem 48 dp de altura.
 * Ponha os filtros lado a lado sem espaço entre eles: a folga de 14 dp de cada um deixa os textos a 28 dp.
 */
@Composable
fun Pilula(texto: String, escolhida: Boolean, modifier: Modifier = Modifier, aoTocar: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val neutra = cs.onBackground.copy(alpha = if (cs.escuro) Cores.ALFA_ABA_ESCOLHIDA_ESCURO else Cores.ALFA_ABA_ESCOLHIDA_CLARO)
    val fundo by animateColorAsState(if (escolhida) neutra else Color.Transparent, basica(Movimento.CURTA), label = "pilula")
    val frente by animateColorAsState(if (escolhida) cs.onBackground else cs.onSurfaceVariant, basica(Movimento.CURTA), label = "texto")
    Box(modifier.height(Medidas.PILULA_TOQUE.dp).selectable(escolhida, role = Role.Tab, interactionSource = null, indication = null, onClick = aoTocar),
        contentAlignment = Alignment.Center) {
        Box(Modifier.height(Medidas.PILULA_ALTURA.dp).clip(CircleShape).background(fundo).padding(horizontal = Medidas.PILULA_FOLGA.dp),
            contentAlignment = Alignment.Center) {
            Text(texto, color = frente, fontSize = Texto.Pilula.sp.sp, maxLines = 1,
                fontWeight = FontWeight(if (escolhida) Texto.PESO_ROTULO_ATIVO else 400))
        }
    }
}

/**
 * Botão cheio, com canto de 18 dp no fundo e na ondulação (https://developer.samsung.com/one-ui/comp/button.html).
 * [principal] usa a cor de destaque, que é para o que a pessoa liga ou ativa; os outros
 * ficam no cinza da pílula. Sem [aoTocar], fica apagado e só informa.
 */
@Composable
fun BotaoPilula(texto: String, aoTocar: (() -> Unit)?, modifier: Modifier = Modifier, desenho: Desenho? = null,
                principal: Boolean = true) {
    val cs = MaterialTheme.colorScheme
    val fundo = if (principal && aoTocar != null) cs.primary else cs.surfaceContainerHigh
    val frente = when {
        aoTocar == null -> cs.onBackground.copy(alpha = Cores.ALFA_DESLIGADO)
        principal -> cs.onPrimary
        else -> cs.onBackground
    }
    Row(
        modifier.heightIn(min = Medidas.BOTAO_CHEIO.dp).clip(RoundedCornerShape(Medidas.CANTO_BOTAO.dp)).background(fundo)
            .clickable(aoTocar != null, role = Role.Button) { aoTocar?.invoke() }.padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (desenho != null) { Icone(desenho, cor = frente, tamanho = Medidas.ICONE_PEQUENO.dp); Spacer(Modifier.width(8.dp)) }
        Text(texto, color = frente, fontSize = Texto.Pilula.sp.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/**
 * Botão de texto dos diálogos e folhas (Cancelar, OK): botão plano, sem fundo, de ênfase baixa, com a ondulação no canto
 * de 18 dp (https://developer.samsung.com/one-ui/comp/button.html). 17 sp, na cor de destaque.
 */
@Composable
fun BotaoTexto(texto: String, aoTocar: () -> Unit, modifier: Modifier = Modifier, ativo: Boolean = true,
               perigo: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val c = when { !ativo -> cs.onBackground.copy(alpha = Cores.ALFA_DESLIGADO); perigo -> cs.error; else -> cs.primary }
    Box(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(Medidas.CANTO_BOTAO.dp)).clickable(ativo, role = Role.Button, onClick = aoTocar)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(texto, color = c, fontSize = Texto.BotaoTexto.sp.sp, maxLines = 1) }
}

/**
 * Abas dentro de uma tela (não as principais), dividindo a largura por igual. Só a escolhida tem pílula cinza, que
 * desliza; as outras ficam só no texto, sem fundo nem contorno, como na Galeria e na Galaxy Store da Samsung
 * (#464646 no escuro, #E4E4E6 no claro). Pílula de 36 dp, como a dos filtros, numa faixa de toque de 48 dp.
 */
@Composable
fun Abas(nomes: List<String>, escolhida: Int, modifier: Modifier = Modifier, aoTocar: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val x by animateFloatAsState(escolhida.toFloat(), basica(), label = "aba")
    val fundo = cs.onBackground.copy(alpha = if (cs.escuro) Cores.ALFA_ABA_ESCOLHIDA_ESCURO else Cores.ALFA_ABA_ESCOLHIDA_CLARO)
    Row(modifier.fillMaxWidth().height(Medidas.PILULA_TOQUE.dp).drawBehind {
        // Pílula de 36 dp, a mesma dos filtros, centrada na faixa de toque de 48 dp
        val l = size.width / nomes.size
        val a = Medidas.PILULA_ALTURA.dp.toPx()
        drawRoundRect(fundo, Offset(l * x, (size.height - a) / 2), Size(l, a), CornerRadius(a / 2))
    }) {
        nomes.forEachIndexed { i, n ->
            val sel = i == escolhida
            Box(Modifier.weight(1f).fillMaxHeight().clip(CircleShape).selectable(sel, role = Role.Tab) { aoTocar(i) },
                contentAlignment = Alignment.Center) {
                Text(n, fontSize = Texto.Pilula.sp.sp, fontWeight = FontWeight(if (sel) Texto.PESO_ROTULO_ATIVO else 400),
                    color = if (sel) cs.onBackground else cs.onSurfaceVariant, maxLines = 1, autoSize = encolhe(Texto.Pilula.sp))
            }
        }
    }
}
