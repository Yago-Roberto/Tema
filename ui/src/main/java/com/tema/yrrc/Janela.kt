// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/** Botão de volta de uma parte da tela dividida. */
enum class Volta { Seta, Fechar }

/**
 * Uma das partes da tela dividida em duas, para o que aparece dentro dela se arrumar no espaço que tem.
 * [volta]: o botão que ela mostra; nulo quando não há para onde voltar. [trilho]: a troca das abas principais já
 * está numa coluna ao lado. [colunas]: quantas colunas de itens cabem. [embaixo]: fica na metade de baixo, sem a
 * barra de status por cima.
 */
data class Parte(val largura: Dp, val altura: Dp, val volta: Volta? = null, val trilho: Boolean = false,
                 val colunas: Int = 1, val embaixo: Boolean = false)

/** Nulo quando a tela não está dividida. */
val LocalParte = compositionLocalOf<Parte?> { null }

/**
 * O tamanho da janela, em pixels. Um app pode fornecer a medida que ele mesmo tirou do espaço que ocupa, porque o
 * `LocalWindowInfo` pode ficar com a medida antiga ao dobrar ou girar em Androids mais antigos.
 */
val LocalJanela = compositionLocalOf<IntSize?> { null }

@Composable
fun tamanhoJanela(): IntSize = LocalJanela.current ?: LocalWindowInfo.current.containerSize

/**
 * Margem dos dois lados do conteúdo em telas largas: 5% a partir de 600 dp e 12,5% a partir de 960 dp, como o guia
 * da One UI pede para listas em tablets e dobráveis.
 */
@Composable
fun margemLateral(): Dp {
    LocalParte.current?.let { return if (it.largura >= 700.dp && !it.embaixo) it.largura * 0.07f else 0.dp }
    val w = with(LocalDensity.current) { tamanhoJanela().width.toDp() }
    return when { w >= 960.dp -> w * 0.125f; w >= 600.dp -> w * 0.05f; else -> 0.dp }
}
