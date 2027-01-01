// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.valores

/**
 * Medidas do guia, em dp. As da barra de baixo saíram de um print da Galeria (1080 px de largura, 2,8125 px por dp);
 * as outras, do guia oficial da One UI.
 */
object Medidas {
    // Cabeçalho que recolhe
    /** Altura do cabeçalho aberto, em fração da altura da tela, no celular em pé. */
    const val CABECALHO_FRACAO = 0.3967f
    /** O mesmo no tablet. */
    const val CABECALHO_FRACAO_TABLET = 0.1878f
    /** Abaixo desta altura de tela o cabeçalho não abre. */
    const val CABECALHO_ALTURA_MINIMA_TELA = 580f
    /** Barra recolhida. */
    const val BARRA_RECOLHIDA = 56f
    /** Começo do título recolhido, sem e com o botão de voltar. */
    const val TITULO_X = 24f
    const val TITULO_X_COM_VOLTAR = 66f
    /** Folga dos botões até a borda, dentro da barra. */
    const val BARRA_TOPO_FOLGA = 14f
    /** Linha de botões das telas sem cabeçalho grande (Calculadora, Câmera). */
    const val LINHA_BOTOES = 44f
    /** Botões soltos à direita do cabeçalho, contando lupa e três pontos. */
    const val ACOES_TOPO_MAX = 3

    // Barra de baixo (Galeria)
    const val BARRA_ALTURA = 60f
    const val BARRA_ITEM = 46f
    const val BARRA_FOLGA_VERTICAL = 7f
    /**
     * Folga das pontas da barra até a primeira e a última aba. Na Galeria são 8 dp, mas aí o indicador fica a 4 dp
     * das pontas e a 7,5 dp de cima e de baixo, e a pílula de dentro parece amassada. Com 11,5 dp a folga fica igual
     * em volta toda, e a pílula de dentro acompanha a de fora.
     */
    const val BARRA_FOLGA_LATERAL = 11.5f
    /** Distância do pé da tela com navegação por gestos; com os 3 botões, a mesma distância acima deles. */
    const val BARRA_PE = 8f
    const val ABA_LARGURA = 77f
    /** Rótulo longo: a aba passa a ter a largura dele mais isto. */
    const val ABA_FOLGA_ROTULO = 16f
    /** Indicador numa aba de 77 dp: a aba mais 4 dp de cada lado. */
    const val INDICADOR_LARGURA = 85f
    const val INDICADOR_ALTURA = 45f
    /** Quanto o indicador passa da aba, de cada lado. */
    const val INDICADOR_ALEM_DA_ABA = 4f
    const val ICONE_ATE_TEXTO = 6f
    const val ABAS_MAX = 5
    /** Abaixo disto a área de navegação do sistema é a dos gestos; acima, a dos 3 botões. */
    const val LIMITE_GESTOS = 40f

    // Ícones
    const val ICONE = 24f
    const val ICONE_PEQUENO = 20f
    const val ICONE_GRADE = 24f
    const val ICONE_TRACO = 1.6f
    /** Ícones sobre o visor da Câmera. */
    const val ICONE_TRACO_VISOR = 2.0f

    // Cantos
    const val CANTO_CARTAO = 26f
    const val CANTO_JANELA = 28f
    const val CANTO_MINIATURA = 12f
    const val CANTO_CAPA = 20f

    // Espaços
    const val CARTAO_BORDA = 12f
    const val JANELA_BORDA = 8f
    const val JANELA_MAX = 480f
    const val TEXTO_BORDA = 24f
    const val DIVISORIA_INICIO = 68f
    const val DIVISORIA_FIM = 18f
    const val PILULA_ALTURA = 36f
    const val PILULA_FOLGA = 16f
    const val BOTAO_ICONE = 44f
    const val BOTAO_CHEIO = 50f
    const val CAMPO_BUSCA = 46f
    const val MINIATURA = 46f
    const val GRADE_CAPAS = 12f

    // Vidro
    const val VIDRO_BORRAO = 26f
    const val VIDRO_FIO = 0.6f
    const val JANELA_BORRAO = 32f
    const val JANELA_FIO = 0.8f

    // Listas e seleção
    const val NOME_LISTA_MAX = 31
    const val ACOES_SELECAO_MAX = 5
}
