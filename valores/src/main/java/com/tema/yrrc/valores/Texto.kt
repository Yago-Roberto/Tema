// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.valores

/**
 * Tamanhos de texto da tabela do guia oficial (03 Typography, p. 65), em sp, com a fonte do sistema.
 * Pesos em números da escala do CSS: 300 Light, 400 Regular, 500 Medium, 600 SemiBold.
 */
object Texto {
    class Estilo(val sp: Float, val peso: Int, val apoio: Boolean = false)

    /**
     * Título grande do cabeçalho aberto. O guia de 2019 pede Light; os apps de sistema da One UI 8 (Configurações) usam
     * um peso forte e a cor de destaque do sistema, e é isso que vale aqui.
     */
    val TituloGrande = Estilo(40f, 600)
    /** Título de diálogo e de folha. */
    val TituloJanela = Estilo(20f, 500)
    /** Título da barra recolhida. */
    val TituloBarra = Estilo(19f, 400)
    /** Nome do item de lista. */
    val Item = Estilo(18f, 400)
    /** Botão de texto (Cancelar, OK). */
    val BotaoTexto = Estilo(17f, 400)
    /** Linha de apoio e texto corrido, em cinza. */
    val Apoio = Estilo(16f, 400, apoio = true)
    /** Pílula, botão cheio e item de menu. */
    val Pilula = Estilo(15f, 400)
    /** Título de grupo, em cinza. */
    val Grupo = Estilo(14f, 500, apoio = true)
    /** Detalhe do item, em cinza: o menor que o oficial recomenda. */
    val Detalhe = Estilo(13f, 400, apoio = true)
    /** Rótulo da barra de ações de baixo, embaixo do ícone: SemiBold na ativa, Medium nas outras. Única exceção ao mínimo de 13 sp. */
    val RotuloBarra = Estilo(11f, 500)
    /**
     * Aba da barra de baixo, só com texto (https://developer.samsung.com/one-ui/comp/bottom-navigation.html). A página
     * não dá tamanho; vale o da pílula, do projeto. SemiBold na aba escolhida.
     */
    val Aba = Estilo(15f, 500)
    const val PESO_ROTULO_ATIVO = 600
    /** Texto de licença, em fonte monoespaçada. */
    val Licenca = Estilo(11f, 400)

    /** Com a fonte do sistema aumentada, rótulos curtos encolhem até aqui antes de cortar. */
    const val MINIMO_ENCOLHE = 9f
    /** Altura de linha em proporção ao tamanho da letra. */
    const val ALTURA_LINHA = 1.3f
}
