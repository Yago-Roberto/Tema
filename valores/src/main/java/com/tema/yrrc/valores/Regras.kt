// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.valores

/** Regras do guia que viram conta, para valerem igual no Compose e nas Views. */
object Regras {
    /** Largura de cada aba: 72 dp, ou o rótulo mais largo + 16 dp quando ele não cabe. */
    fun larguraAba(rotuloMaisLargo: Float): Float = maxOf(Medidas.ABA_LARGURA, rotuloMaisLargo + Medidas.ABA_FOLGA_ROTULO)

    /** Largura da barra de baixo com [abas] abas da mesma largura. */
    fun larguraBarra(abas: Int, larguraAba: Float = Medidas.ABA_LARGURA): Float =
        abas * larguraAba + 2 * Medidas.BARRA_FOLGA_LATERAL

    /** Largura do indicador da aba ativa: a aba e mais 4 dp de cada lado (80 dp numa aba de 72 dp). */
    fun larguraIndicador(larguraAba: Float): Float = larguraAba + 2 * Medidas.INDICADOR_ALEM_DA_ABA

    /** Espaço entre o indicador e a borda da barra: o mesmo em cima, embaixo e nas pontas. */
    val folgaDoIndicador: Float get() = (alturaBarra - Medidas.INDICADOR_ALTURA) / 2

    /** Altura da barra de baixo: item mais as duas folgas. */
    val alturaBarra: Float get() = Medidas.BARRA_ITEM + 2 * Medidas.BARRA_FOLGA_VERTICAL

    /** Distância do pé da tela até o botão de voltar ao topo: acima da barra de baixo, com a folga do Telefone. */
    fun acimaDaBarra(areaNavegacao: Float): Float = distanciaDoPe(areaNavegacao) + alturaBarra + Medidas.BOTAO_TOPO_ATE_BARRA

    /** O botão de voltar ao topo aparece depois que a lista passou de [aPartirDe] itens. */
    fun mostraVoltarAoTopo(primeiroVisivel: Int, aPartirDe: Int = 8): Boolean = primeiroVisivel >= aPartirDe

    /**
     * Distância da barra de baixo até o pé da tela, dada a altura da área de navegação do sistema. Com gestos, 8 dp da
     * borda, como na Galeria; com os 3 botões, 8 dp acima deles.
     */
    fun distanciaDoPe(areaNavegacao: Float): Float =
        if (areaNavegacao >= Medidas.LIMITE_GESTOS) areaNavegacao + Medidas.BARRA_PE else Medidas.BARRA_PE

    /** Como a barra de ações mostra [total] ações. */
    class Divisao(val visiveis: Int, val temMais: Boolean)

    /** Até 5 ações aparecem; com mais de 5, as 4 primeiras e "Mais" no extremo direito. */
    fun dividirAcoes(total: Int): Divisao =
        if (total <= Medidas.ACOES_SELECAO_MAX) Divisao(total, false) else Divisao(Medidas.ACOES_SELECAO_MAX - 1, true)

    /**
     * Quantos botões de tela cabem no cabeçalho ao lado da lupa e dos três pontos. O resto vai para o menu dos três
     * pontos.
     */
    fun acoesNoTopo(acoesDaTela: Int, temLupa: Boolean, temMenu: Boolean): Int {
        val vagas = Medidas.ACOES_TOPO_MAX - (if (temLupa) 1 else 0)
        // Se as ações não cabem, os três pontos aparecem para guardar o resto
        val semMenu = acoesDaTela.coerceAtMost(vagas - (if (temMenu) 1 else 0))
        return if (!temMenu && acoesDaTela > vagas) vagas - 1 else semMenu
    }

    /** Título do cabeçalho no modo de seleção. */
    fun tituloSelecao(n: Int): String = when (n) {
        0 -> "Selecionar itens"
        1 -> "1 selecionado"
        else -> "$n selecionados"
    }

    /** Título de grupo por data, como "Hoje · 6 itens". */
    fun tituloGrupo(nome: String, itens: Int): String = "$nome · " + if (itens == 1) "1 item" else "$itens itens"

    /** O cabeçalho fica aberto se a pessoa o deixou mais aberto que fechado. */
    fun cabecalhoRecolhido(progresso: Float): Boolean = progresso >= 0.5f

    /**
     * Celular deitado (janela mais larga que alta e baixa demais para o cabeçalho abrir): as telas principais ficam
     * sem título, só com os botões no topo, como a Galeria. Telas de dentro ([deDentro], com voltar) mantêm o título.
     */
    fun soBotoesNoTopo(larguraDp: Float, alturaDp: Float, deDentro: Boolean): Boolean =
        !deDentro && larguraDp > alturaDp && alturaDp < Medidas.CABECALHO_ALTURA_MINIMA_TELA

    /** A barra de ações de baixo não mostra um botão só (https://developer.samsung.com/one-ui/comp/bottom-bar.html). */
    fun mostraBarraDeAcoes(total: Int): Boolean = total >= 2

    /** Classe de largura da janela (https://developer.samsung.com/one-ui/largescreen-and-foldable/large_screen_layout.html). */
    enum class ClasseDeJanela { Compacta, Media, Expandida }

    fun classeDeJanela(larguraDp: Float): ClasseDeJanela = when {
        larguraDp < 600f -> ClasseDeJanela.Compacta
        larguraDp < 840f -> ClasseDeJanela.Media
        else -> ClasseDeJanela.Expandida
    }

    /**
     * Fração da largura do primeiro de dois painéis: 42% de 600 a menos de 960 dp, 38% a partir de 960 dp, 50% no
     * dobrável (https://developer.samsung.com/one-ui/largescreen-and-foldable/intro.html). Abaixo de 600 dp, um painel só.
     */
    fun primeiroPainel(larguraDp: Float, dobravel: Boolean): Float = when {
        larguraDp < 600f -> 1f
        dobravel -> 0.5f
        larguraDp < 960f -> 0.42f
        else -> 0.38f
    }

    /** Tela média troca a barra de baixo pelo trilho na lateral (https://developer.samsung.com/one-ui/largescreen-and-foldable/intro.html). */
    fun navegacaoNoTrilho(larguraDp: Float): Boolean = classeDeJanela(larguraDp) != ClasseDeJanela.Compacta
}
