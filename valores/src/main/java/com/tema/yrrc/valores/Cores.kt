// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.valores

import kotlin.math.pow

/**
 * Tons fixos do guia, em ARGB. A cor de destaque vem da paleta dinâmica do aparelho (tom 200 no escuro, tom 600 no
 * claro), e só o tema Compose ou a Câmera sabem lê-la. Sem paleta, vale o azul da Samsung ([AzulSamsung]).
 *
 * Divergência decidida pelo Yago em 01/01/2027: a página oficial (https://developer.samsung.com/one-ui/color/system.html)
 * põe a cor do ícone do app ou o azul do sistema no botão principal, na aba escolhida e nos controles. O Tema segue a
 * paleta do sistema, para os apps mudarem junto com o papel de parede, e usa o azul da página só de reserva.
 */
object Cores {
    /** Um papel da paleta nos dois modos. */
    class Par(val escuro: Long, val claro: Long) {
        fun de(escuro: Boolean): Long = if (escuro) this.escuro else claro
    }

    /** Tela inteira. Escuro é preto puro. */
    val Fundo = Par(0xFF000000, 0xFFF2F2F2)
    /** Blocos de lista e de foco (surfaceContainer). No escuro, #1B1B1B, medido nas Configurações da One UI 8. */
    val Cartao = Par(0xFF1B1B1B, 0xFFFFFFFF)
    /** Filtros e campo de pesquisa (surfaceContainerHigh). */
    val Pilula = Par(0xFF2A2A2A, 0xFFE6E6E6)
    /** Títulos, rótulo ativo e ícones (onBackground). */
    val Texto = Par(0xFFFFFFFF, 0xFF000000)
    /**
     * Apoio, datas e detalhes (onSurfaceVariant). No claro, #666666: passa de 4,5:1 sobre o fundo (5,13:1), o cartão
     * (5,74:1) e a pílula #E6E6E6 (4,60:1), o mínimo para texto pequeno
     * (https://developer.samsung.com/one-ui/accessibility/color-contrast.html). O #6E6E6E de antes dava 4,09:1 na pílula.
     */
    val Apoio = Par(0xFF999999, 0xFF666666)

    // Os outros degraus de superfície, para o Material não inventar tons tingidos da paleta
    val SuperficieMinima = Par(0xFF0A0A0A, 0xFFFFFFFF)
    val SuperficieBaixa = Par(0xFF121212, 0xFFF7F7F7)
    val SuperficieMaxima = Par(0xFF333333, 0xFFDADADA)

    /** Véu do vidro de janela (menus, diálogos e folhas), a 78%. */
    val VeuJanela = Par(0xC72E2E2E, 0xC7FFFFFF)
    /** Texto de apoio sobre o vidro: mais forte, porque o cinza de sempre some sobre uma capa clara ou escura. */
    val ApoioNoVidro = Par(0xFFC8C8C8, 0xFF505050)

    /** Azul do sistema, com os valores da página (https://developer.samsung.com/one-ui/color/system.html). */
    object AzulSamsung {
        /** Primário escuro: fundo de botão contido e texto secundário em destaque. */
        val BotaoContido = Par(0xFF3E91FF, 0xFF0072DE)
        /** Primário: botão de ação flutuante e controle deslizante, igual nos dois temas. */
        const val PRIMARIO = 0xFF0381FEL
        /** Controle ativado (caixa de seleção e interruptor), igual nos dois temas. */
        const val CONTROLE_ATIVO = 0xFF3E91FFL
    }

    /** Branco ou preto, o que tiver mais contraste sobre [fundo] (a página não diz a cor do texto sobre o azul). */
    fun textoSobre(fundo: Long): Long =
        if (contraste(0xFFFFFFFF, fundo) >= contraste(0xFF000000, fundo)) 0xFFFFFFFF else 0xFF000000

    /** Exceção da Câmera: valores ativos sobre o visor. */
    const val CAMERA_ATIVO = 0xFFFFD36BL
    /** Exceção da Câmera: gravando. */
    const val CAMERA_GRAVANDO = 0xFFFF453AL

    // Transparências sobre a cor do texto (onBackground)
    /** Abas inativas da barra de baixo. */
    const val ALFA_ABA_INATIVA = 0.70f
    /** Indicador da aba ativa (#3F3E3E sobre a barra #242424 na Galeria). */
    const val ALFA_INDICADOR = 0.12f
    /** Divisória dentro do cartão. */
    const val ALFA_DIVISORIA = 0.12f
    /** Ícone ou texto desligado. */
    const val ALFA_DESLIGADO = 0.38f

    // Vidro fosco das barras
    /** Tom da superfície sobre o borrão. */
    const val ALFA_VIDRO = 0.66f
    /** Sem borrão no aparelho: fundo sólido do mesmo tom. */
    const val ALFA_VIDRO_SEM_BORRAO = 0.94f
    /** Fio em volta do vidro (outlineVariant). */
    const val ALFA_FIO_VIDRO = 0.35f
    /** Ruído leve do vidro. */
    const val RUIDO_VIDRO = 0.05f

    /** Luminância relativa da WCAG 2.x, de 0 a 1. */
    fun luminancia(argb: Long): Double {
        fun canal(v: Long): Double {
            val c = v / 255.0
            return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * canal((argb shr 16) and 0xFF) + 0.7152 * canal((argb shr 8) and 0xFF) + 0.0722 * canal(argb and 0xFF)
    }

    /** Contraste entre duas cores opacas, de 1 a 21. */
    fun contraste(a: Long, b: Long): Double {
        val la = luminancia(a); val lb = luminancia(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    /** Mistura [frente] com a transparência [alfa] sobre [fundo] opaco. */
    fun sobre(frente: Long, alfa: Float, fundo: Long): Long {
        fun c(s: Int): Long {
            val f = (frente shr s) and 0xFF
            val b = (fundo shr s) and 0xFF
            return Math.round(f * alfa + b * (1 - alfa)).toLong() and 0xFF
        }
        return (0xFFL shl 24) or (c(16) shl 16) or (c(8) shl 8) or c(0)
    }
}
