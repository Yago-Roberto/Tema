// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tema.yrrc.valores.Cores
import com.tema.yrrc.valores.Medidas
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource

/* ---------- vidro das barras ---------- */

/** Estado do desfoque da tela atual. O conteúdo marca com [fonteVidro] e as barras desenham por cima. */
val LocalVidro = staticCompositionLocalOf<HazeState?> { null }

/**
 * Vidro fosco das barras: o que passa por trás fica borrado (26 dp) e tingido com a superfície a 66%, com ruído
 * leve e fio fino. Sem estado de desfoque, desenha a superfície quase sólida.
 */
@Composable
fun Modifier.vidro(forma: Shape = RectangleShape, tom: Color = MaterialTheme.colorScheme.surfaceContainer,
                   opacidade: Float = Cores.ALFA_VIDRO, raio: Dp = Medidas.VIDRO_BORRAO.dp, borda: Boolean = true): Modifier {
    val haze = LocalVidro.current
    val contorno = MaterialTheme.colorScheme.outlineVariant.copy(alpha = Cores.ALFA_FIO_VIDRO)
    val estilo = remember(tom, opacidade, raio) {
        HazeBlurStyle {
            blurRadius(raio)
            backgroundColor(tom)
            colorEffects(listOf(HazeColorEffect.tint(tom.copy(alpha = opacidade))))
            noiseFactor(Cores.RUIDO_VIDRO)
        }
    }
    val base = this.clip(forma)
    val efeito = if (haze != null) base.hazeBlur(HazeInput.Sources(haze), estilo)
    else base.background(tom.copy(alpha = Cores.ALFA_VIDRO_SEM_BORRAO))
    return if (borda) efeito.border(Medidas.VIDRO_FIO.dp, contorno, forma) else efeito
}

/** Marca o conteúdo que passa por trás das barras de vidro. */
@Composable
fun Modifier.fonteVidro(): Modifier {
    val haze = LocalVidro.current ?: return this
    return this.then(Modifier.hazeSource(haze))
}

/* ---------- vidro de janela (menus, diálogos e folhas) ---------- */

/** O que está desenhado na tela, para os menus e as janelas embaçarem o que fica atrás deles. */
class Fundo(val camada: GraphicsLayer) {
    /** Quantos vidros estão abertos. Sem nenhum, a tela é desenhada direto e nada é gravado. */
    var usos by mutableIntStateOf(0)
    var canto by mutableStateOf(Offset.Zero)
    /** A camada já tem a tela: antes disso o vidro sairia vazio. */
    var pronta by mutableStateOf(false)
}

val LocalFundo = staticCompositionLocalOf<Fundo?> { null }

/** A tela que fica atrás dos menus e das janelas de vidro. Vai em volta de tudo, uma vez por Activity. */
@Composable
fun AtrasDoVidro(conteudo: @Composable () -> Unit) {
    val camada = rememberGraphicsLayer()
    val f = remember(camada) { Fundo(camada) }
    CompositionLocalProvider(LocalFundo provides f) {
        Box(Modifier.fillMaxSize().onGloballyPositioned { f.canto = it.positionOnScreen() }.drawWithContent {
            if (f.usos > 0) {
                f.camada.record { this@drawWithContent.drawContent() }
                drawLayer(f.camada)
                f.pronta = true
            } else { drawContent(); f.pronta = false }
        }) { conteudo() }
    }
}

/** Canto dos menus, diálogos e folhas. */
val CantoJanela = RoundedCornerShape(Medidas.CANTO_JANELA.dp)

/**
 * Vidro fosco dos menus e das janelas: a tela de trás embaçada, com um véu a 78% por cima. Eles abrem em outra
 * janela do Android, e o desfoque das barras só alcança a tela atual; por isso aqui se lê a tela inteira,
 * descontando a posição de cada janela. Precisa de [AtrasDoVidro] em volta da tela; sem ele, o véu fica inteiro.
 */
fun Modifier.vidroDeJanela(): Modifier = composed {
    val f = LocalFundo.current
    val escuro = MaterialTheme.colorScheme.escuro
    val base = MaterialTheme.colorScheme.background
    val veu = Color(Cores.VeuJanela.de(escuro))
    if (f == null) return@composed clip(CantoJanela).background(veu.copy(alpha = 1f))
    val borrada = rememberGraphicsLayer()
    var canto by remember { mutableStateOf<Offset?>(null) }
    DisposableEffect(f) { f.usos++; onDispose { f.usos-- } }
    onGloballyPositioned { canto = it.positionOnScreen() }.clip(CantoJanela).drawBehind {
        val c = canto
        // A cor da base: a camada pode ter pedaços transparentes
        drawRect(base)
        if (c != null && f.pronta) {
            val r = Medidas.JANELA_BORRAO.dp.toPx()
            borrada.renderEffect = BlurEffect(r, r, TileMode.Clamp)
            borrada.record { translate(f.canto.x - c.x, f.canto.y - c.y) { drawLayer(f.camada) } }
            drawLayer(borrada)
        }
        drawRect(veu)
    }.border(Medidas.JANELA_FIO.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), CantoJanela)
}

/**
 * Cores do que vai em cima do vidro de janela: o texto de apoio fica mais forte e os blocos ficam translúcidos,
 * porque o tom cheio deles se confunde com o véu.
 */
@Composable
fun CoresNoVidro(conteudo: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val escuro = cs.escuro
    val letra = LocalTextStyle.current
    val bloco = cs.onBackground.copy(alpha = if (escuro) 0.12f else 0.08f)
    MaterialTheme(cs.copy(
        onSurfaceVariant = Color(Cores.ApoioNoVidro.de(escuro)),
        surfaceContainerHigh = bloco, surfaceContainerHighest = bloco,
        outlineVariant = cs.onBackground.copy(alpha = 0.25f),
    )) { CompositionLocalProvider(LocalTextStyle provides letra, content = conteudo) }
}

/** Linha pontilhada entre os grupos de itens de um menu ou de uma folha. */
@Composable
fun Pontilhado() {
    val cor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
    Canvas(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(9.dp)) {
        drawLine(cor, Offset(0f, center.y), Offset(size.width, center.y), 1.5.dp.toPx(), StrokeCap.Round,
            PathEffect.dashPathEffect(floatArrayOf(0.1f, 5.dp.toPx())))
    }
}
