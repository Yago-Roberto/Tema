// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.valores

/**
 * Regras de movimento da One UI (https://developer.samsung.com/one-ui/motion/basic.html): curva básica de Bézier
 * cúbica (0,22; 0,25; 0,00; 1,00) e duração entre 100 e 500 ms. A página é omissa sobre a duração de cada
 * componente; as três durações abaixo são do projeto, dentro da faixa.
 */
object Movimento {
    const val CURVA_X1 = 0.22f
    const val CURVA_Y1 = 0.25f
    const val CURVA_X2 = 0.00f
    const val CURVA_Y2 = 1.00f

    const val DURACAO_MIN = 100
    const val DURACAO_MAX = 500

    /** Toque: o botão que cede, a troca de cor. */
    const val CURTA = 150
    /** Troca de aba, interruptor, seta que gira. */
    const val MEDIA = 250
    /** Janela que sobe, barra que entra ou sai, cabeçalho que termina de abrir. */
    const val LONGA = 350

    /** Prende uma duração dentro da faixa oficial. */
    fun dentroDaFaixa(ms: Int): Int = ms.coerceIn(DURACAO_MIN, DURACAO_MAX)
}
