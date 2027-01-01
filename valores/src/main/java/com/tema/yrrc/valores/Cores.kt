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
    /**
     * Pílula da aba escolhida na barra de baixo: a cor da aba a 15% sobre o vidro, como no Telefone da Samsung
     * (#D7DFD4 sobre #F6F6F6 com a aba em #214E13).
     */
    const val ALFA_INDICADOR_COR = 0.15f
    /** Pílula da aba escolhida nas abas dentro da tela: #464646 sobre preto e #E4E4E6 sobre branco (Galeria, Galaxy Store). */
    const val ALFA_ABA_ESCOLHIDA_ESCURO = 0.27f
    const val ALFA_ABA_ESCOLHIDA_CLARO = 0.10f
    /** Contorno fino dos filtros não escolhidos (#646466 sobre #464646 nos Meus Arquivos). */
    const val ALFA_CONTORNO_FILTRO = 0.14f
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

    /**
     * Cor viva do título grande, como nos apps da Samsung (Gravador de voz: #6FDF4C, matiz da paleta com saturação
     * alta), no lugar do tom pastel do Material. Mantém o matiz de [base], sobe a saturação a 70% e parte da
     * luminosidade de 59% no escuro ou 42% no claro, ajustando até dar 4,5:1 sobre [fundo]. Cinza continua cinza.
     * Medido nos apps, não está na página oficial: divergência escolhida pelo Yago.
     */
    fun vivo(base: Long, fundo: Long, escuro: Boolean): Long {
        val (h, s, _) = hsl(base)
        if (s < 0.08) return base or 0xFF000000
        var l = if (escuro) 0.59 else 0.42
        var cor = deHsl(h, 0.70, l)
        while (contraste(cor, fundo) < 4.5 && l in 0.02..0.98) {
            l += if (escuro) 0.01 else -0.01
            cor = deHsl(h, 0.70, l)
        }
        return cor
    }

    /**
     * Fundo do filtro escolhido: o mesmo matiz vivo, mais escuro (#49C322 nos Meus Arquivos, contra #6FDF4C no título
     * do Gravador de voz). Sem paleta, use o azul primário da página.
     */
    fun vivoCheio(base: Long): Long {
        val (h, s, _) = hsl(base)
        return if (s < 0.08) base or 0xFF000000 else deHsl(h, 0.70, 0.45)
    }

    /** Matiz (0 a 360), saturação e luminosidade (0 a 1). */
    fun hsl(argb: Long): Triple<Double, Double, Double> {
        val r = ((argb shr 16) and 0xFF) / 255.0; val g = ((argb shr 8) and 0xFF) / 255.0; val b = (argb and 0xFF) / 255.0
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b); val l = (mx + mn) / 2
        if (mx == mn) return Triple(0.0, 0.0, l)
        val d = mx - mn
        val s = if (l > 0.5) d / (2 - mx - mn) else d / (mx + mn)
        val h = when (mx) {
            r -> ((g - b) / d + (if (g < b) 6 else 0))
            g -> (b - r) / d + 2
            else -> (r - g) / d + 4
        } * 60
        return Triple(h, s, l)
    }

    /** Cor opaca a partir de matiz, saturação e luminosidade. */
    fun deHsl(h: Double, s: Double, l: Double): Long {
        val c = (1 - kotlin.math.abs(2 * l - 1)) * s
        val x = c * (1 - kotlin.math.abs((h / 60) % 2 - 1))
        val m = l - c / 2
        val (r, g, b) = when ((h / 60).toInt() % 6) {
            0 -> Triple(c, x, 0.0); 1 -> Triple(x, c, 0.0); 2 -> Triple(0.0, c, x)
            3 -> Triple(0.0, x, c); 4 -> Triple(x, 0.0, c); else -> Triple(c, 0.0, x)
        }
        fun v(t: Double) = Math.round((t + m) * 255).coerceIn(0, 255).toLong()
        return (0xFFL shl 24) or (v(r) shl 16) or (v(g) shl 8) or v(b)
    }
}
