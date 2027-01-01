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
     * para o começo do nome, depois para começo de palavra, para pedaço de palavra e, por último, para palavra com erro
     * de grafia: toda caixa de pesquisa da One UI acha o que a pessoa quer mesmo quando ela erra a grafia
     * (https://developer.samsung.com/one-ui/comp/search.html). Aceita 1 letra errada, faltando, sobrando ou trocada de
     * lugar a partir de 4 letras, e 2 a partir de 8.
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
                partes.any { quase(t, it) } -> 4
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

    /**
     * Completa o que está sendo digitado com os nomes conhecidos, para a lista de sugestões: primeiro os que começam
     * igual, depois os que começam quase igual, com erro de grafia (https://developer.samsung.com/one-ui/comp/search.html).
     */
    fun completar(digitado: String, nomes: List<String>, maximo: Int = 5): List<String> {
        val d = normal(digitado).trim()
        if (d.isEmpty()) return emptyList()
        val unicos = nomes.distinctBy { normal(it) }.filter { normal(it) != d }
        val iguais = unicos.filter { normal(it).startsWith(d) }
        val quase = unicos.filter { it !in iguais && quase(d, normal(it).take(d.length)) }
        return (iguais + quase).take(maximo)
    }

    /** Erros aceitos para um termo deste tamanho: nenhum até 3 letras, 1 até 7, 2 a partir de 8. */
    fun errosAceitos(tamanho: Int): Int = when { tamanho < 4 -> 0; tamanho < 8 -> 1; else -> 2 }

    /** [termo] e [palavra] (ou o começo dela) diferem por no máximo os erros aceitos para o tamanho do termo. */
    fun quase(termo: String, palavra: String): Boolean {
        val n = errosAceitos(termo.length)
        if (n == 0) return false
        if (distancia(termo, palavra) <= n) return true
        return palavra.length > termo.length && distancia(termo, palavra.take(termo.length)) <= n
    }

    /** Distância de Damerau-Levenshtein simples (letra trocada, faltando, sobrando ou duas vizinhas invertidas). */
    fun distancia(a: String, b: String): Int {
        val d = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) d[i][0] = i
        for (j in 0..b.length) d[0][j] = j
        for (i in 1..a.length) for (j in 1..b.length) {
            val custo = if (a[i - 1] == b[j - 1]) 0 else 1
            d[i][j] = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + custo)
            if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) d[i][j] = minOf(d[i][j], d[i - 2][j - 2] + 1)
        }
        return d[a.length][b.length]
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
