// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

/** Como a lista aparece, na seção "Exibir" das opções da lista. */
enum class Exibicao { Lista, Grade }

/** Ordem da lista: por qual campo e em que sentido. */
data class Ordem<T>(val campo: T, val crescente: Boolean = true) {
    /** Tocar na ordem atual inverte o sentido; tocar em outra passa a ela, crescente. */
    fun tocar(outro: T): Ordem<T> = if (outro == campo) copy(crescente = !crescente) else Ordem(outro, true)
}
