// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import com.tema.yrrc.valores.Movimento

/**
 * Curva básica da One UI: acelera rápido e desacelera aos poucos, assentando o elemento no lugar
 * (https://developer.samsung.com/one-ui/motion/basic.html).
 */
val CurvaBasica = CubicBezierEasing(Movimento.CURVA_X1, Movimento.CURVA_Y1, Movimento.CURVA_X2, Movimento.CURVA_Y2)

/** Movimento, rotação e escala: curva básica, entre 100 e 500 ms. */
fun <T> basica(ms: Int = Movimento.MEDIA): TweenSpec<T> = tween(Movimento.dentroDaFaixa(ms), easing = CurvaBasica)

/** Só transparência: linear, como a página pede para dissolver (https://developer.samsung.com/one-ui/motion/basic.html). */
fun <T> linear(ms: Int = Movimento.CURTA): TweenSpec<T> = tween(Movimento.dentroDaFaixa(ms), easing = LinearEasing)
