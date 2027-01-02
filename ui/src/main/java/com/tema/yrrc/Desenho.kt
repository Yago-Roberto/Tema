// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tema.yrrc.valores.Medidas

/**
 * Um traço do ícone, em caminho SVG na grade de 24. Espessura zero quer dizer forma preenchida. [parImpar] preenche
 * pela regra par-ímpar, para uma forma dentro de outra virar furo.
 */
class Traco(val d: String, val espessura: Float, val parImpar: Boolean = false)

/**
 * Um ícone desenhado em traços: grade de 24, traço de 1,6, pontas redondas e cantos vivos, como o guia oficial pede
 * (01 Icons, p. 59). [nome] é o que o leitor de tela fala e o que aparece ao segurar o botão.
 */
class Desenho(val nome: String, val tracos: List<Traco>) {
    /** Os mesmos traços com outra espessura, como o 2,0 dos ícones sobre o visor da Câmera. */
    fun comTraco(espessura: Float) = Desenho(nome, tracos.map { if (it.espessura <= 0f) it else Traco(it.d, espessura) })

    /**
     * A versão cheia, para a aba ativa da barra de baixo (escolha do Yago em 01/01/2027): cada forma fechada ganha
     * preenchimento e mantém o traço, então fica do mesmo tamanho que a de contorno. Linhas abertas e formas que já
     * eram cheias ficam como estão.
     */
    fun cheio(): Desenho {
        // As formas fechadas viram um preenchimento só, par-ímpar: o círculo de dentro da engrenagem fica furado
        val fechadas = tracos.filter { it.espessura > 0f && it.d.trimEnd().endsWith("Z", ignoreCase = true) }
        if (fechadas.isEmpty()) return this
        return Desenho(nome, listOf(Traco(fechadas.joinToString(" ") { it.d }, 0f, parImpar = true)) + tracos)
    }

    /** O mesmo desenho com outro nome falado. */
    fun chamado(outro: String) = Desenho(outro, tracos)

    // Converte os caminhos uma vez só; o desenho sempre acontece na linha principal
    internal val prontos: List<Pair<Path, DrawStyle>> by lazy {
        tracos.map { t ->
            val p = PathParser().parsePathString(t.d).toPath()
            if (t.parImpar) p.fillType = PathFillType.EvenOdd
            p to if (t.espessura <= 0f) Fill else Stroke(t.espessura, cap = StrokeCap.Round, join = StrokeJoin.Miter, miter = 4f)
        }
    }
}

/** Desenha um ícone na cor do texto ao lado. Na caixa de 24 dp das barras e botões, ou 20 dp ao lado de texto. */
@Composable
fun Icone(desenho: Desenho, modifier: Modifier = Modifier, cor: Color = MaterialTheme.colorScheme.onBackground,
          tamanho: Dp = Medidas.ICONE.dp) {
    Canvas(modifier.size(tamanho)) {
        scale(size.minDimension / Medidas.ICONE_GRADE, Offset.Zero) {
            desenho.prontos.forEach { (p, estilo) -> drawPath(p, cor, style = estilo) }
        }
    }
}

/** Ícone que troca crescendo e sumindo, em vez de mudar de uma vez. */
@Composable
fun IconeVivo(desenho: Desenho, cor: Color = MaterialTheme.colorScheme.onBackground, tamanho: Dp = Medidas.ICONE.dp) {
    AnimatedContent(desenho, transitionSpec = {
        // Escala na curva básica e transparência linear (https://developer.samsung.com/one-ui/motion/basic.html)
        (scaleIn(basica(200), initialScale = 0.55f) + fadeIn(linear(160))) togetherWith
            (scaleOut(basica(140), targetScale = 0.55f) + fadeOut(linear(110)))
    }, contentAlignment = Alignment.Center, label = "icone") { Icone(it, cor = cor, tamanho = tamanho) }
}
