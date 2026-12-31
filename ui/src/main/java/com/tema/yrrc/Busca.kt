// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import java.text.Normalizer

/**
 * Comparação da pesquisa: sem diferença de acento e de maiúscula, cada palavra digitada em qualquer ordem, e não só o
 * termo exato, como o guia pede ("resultados relacionados").
 */
object Busca {
    private val marcas = Regex("\\p{Mn}+")
    private val separa = Regex("[^\\p{L}\\p{N}]+")

    /** Texto sem acentos, em minúsculas. */
    fun normal(s: String): String = marcas.replace(Normalizer.normalize(s, Normalizer.Form.NFD), "").lowercase()

    private fun palavras(s: String) = normal(s).split(separa).filter { it.isNotEmpty() }

    /**
     * Quanto [texto] combina com o que foi digitado: 0 quando não combina. Mais pontos para o nome inteiro, depois
     * para o começo do nome, depois para começo de palavra e por último para pedaço de palavra.
     */
    fun pontos(digitado: String, texto: String): Int {
        val termos = palavras(digitado)
        if (termos.isEmpty()) return 0
        val alvo = normal(texto)
        val partes = palavras(texto)
        var total = 0
        for (t in termos) {
            total += when {
                partes.any { it == t } -> 30
                partes.any { it.startsWith(t) } -> 20
                alvo.contains(t) -> 8
                else -> return 0
            }
        }
        val junto = termos.joinToString(" ")
        if (alvo == junto) total += 100 else if (alvo.startsWith(junto)) total += 40
        return total
    }

    /** Os itens que combinam, do que combina mais ao que combina menos. */
    fun <T> filtrar(digitado: String, itens: List<T>, texto: (T) -> String): List<T> =
        itens.map { it to pontos(digitado, texto(it)) }.filter { it.second > 0 }.sortedByDescending { it.second }.map { it.first }

    /** Completa o que está sendo digitado com os nomes conhecidos, para a lista de sugestões. */
    fun completar(digitado: String, nomes: List<String>, maximo: Int = 5): List<String> {
        val d = normal(digitado).trim()
        if (d.isEmpty()) return emptyList()
        return nomes.distinctBy { normal(it) }.filter { normal(it).startsWith(d) && normal(it) != d }.take(maximo)
    }
}

/** Buscas recentes, da mais nova para a mais velha, sem repetir. [guardar] recebe a lista a cada mudança. */
class HistoricoBusca(inicial: List<String> = emptyList(), private val maximo: Int = 10, private val guardar: (List<String>) -> Unit = {}) {
    private val lista = ArrayList(inicial.take(maximo))
    val itens: List<String> get() = lista.toList()

    fun adicionar(termo: String) {
        val t = termo.trim()
        if (t.isEmpty()) return
        lista.removeAll { Busca.normal(it) == Busca.normal(t) }
        lista.add(0, t)
        while (lista.size > maximo) lista.removeAt(lista.lastIndex)
        guardar(itens)
    }

    fun remover(termo: String) { if (lista.remove(termo)) guardar(itens) }

    fun limpar() { lista.clear(); guardar(itens) }

    companion object {
        /** Separa os termos guardados num texto só. */
        const val SEPARADOR = "\u001F"
        fun ler(texto: String?): List<String> = texto?.split(SEPARADOR)?.filter { it.isNotBlank() } ?: emptyList()
        fun escrever(itens: List<String>): String = itens.joinToString(SEPARADOR)
    }
}
