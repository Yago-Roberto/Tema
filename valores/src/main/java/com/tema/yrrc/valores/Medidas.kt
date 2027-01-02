// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.valores

/**
 * Medidas do guia, em dp. Onde a documentação da One UI (https://developer.samsung.com/one-ui/index.html) declara um
 * número, o comentário cita a página. Onde ela é omissa, o valor é do projeto e o comentário diz de onde veio.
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
    /**
     * Margem lateral mínima para informação e componentes interativos, dos dois lados:
     * https://developer.samsung.com/one-ui/layout/grid.html
     */
    const val MARGEM_MINIMA = 24f
    /*
     * Medidas tiradas de prints do S24 do Yago, que mostra 360 x 780 dp em 1080 x 2340 px: 3 px por dp. A prova é o
     * print do próprio Gerenciador, em que as medidas do código aparecem em px (cartão de 12 dp = 36 px, barra de
     * 60 dp = 180 px). Até 02/01/2027 o guia convertia com 2,8125 px por dp, e as medidas saíam 6,7% maiores.
     */
    /**
     * Botões do topo até a borda: 12 dp, medidos no Telefone da Samsung, que o Yago escolheu como referência de
     * margens (01/01/2027). A grade oficial pede 24 dp; o botão já tem folga dentro dele.
     */
    const val BARRA_TOPO_FOLGA = 12f
    /** Começo do título recolhido, sem e com o botão de voltar (12 dp, 44 dp de botão e 4 dp de folga; 60 dp na Galeria). */
    const val TITULO_X = MARGEM_MINIMA
    const val TITULO_X_COM_VOLTAR = BARRA_TOPO_FOLGA + 44f + 4f
    /** Pílula de vidro dos botões do topo: 48 dp de altura e 36 dp por botão, como no Telefone; um botão só vira círculo de 48 dp. */
    const val BOTAO_TOPO_ALTURA = 48f
    const val BOTAO_TOPO_LARGURA = 36f
    /** Linha de botões das telas sem cabeçalho grande (Calculadora, Câmera). */
    const val LINHA_BOTOES = 44f
    /** Botões soltos à direita do cabeçalho, contando lupa e três pontos. */
    const val ACOES_TOPO_MAX = 3

    // Barra de baixo. A página oficial é omissa sobre altura, indicador e cor
    // (https://developer.samsung.com/one-ui/comp/bottom-navigation.html); as medidas abaixo são do Telefone da
    // Samsung (aba Contatos), que o Yago escolheu como referência, a 3 px por dp: barra de 56 dp, pílula de 48 por
    // 80 dp, a 4 dp da borda em volta toda. A Galeria tem a mesma barra
    const val BARRA_ALTURA = 56f
    const val BARRA_ITEM = 48f
    const val BARRA_FOLGA_VERTICAL = 4f
    /** Folga das pontas da barra até a primeira e a última aba: o indicador fica a 4 dp da borda, como em cima e embaixo. */
    const val BARRA_FOLGA_LATERAL = 8f
    /** Distância do pé da tela com navegação por gestos; com os 3 botões, a mesma distância acima deles. */
    const val BARRA_PE = 8f
    const val ABA_LARGURA = 72f
    /** Rótulo longo: a aba passa a ter a largura dele mais isto. */
    const val ABA_FOLGA_ROTULO = 16f
    /** Indicador numa aba de 72 dp: a aba mais 4 dp de cada lado (80 dp no Telefone). */
    const val INDICADOR_LARGURA = 80f
    const val INDICADOR_ALTURA = 48f
    /** Quanto o indicador passa da aba, de cada lado. */
    const val INDICADOR_ALEM_DA_ABA = 4f
    const val ICONE_ATE_TEXTO = 6f
    /** Abas: menos de 4, e no máximo 5 quando necessário (https://developer.samsung.com/one-ui/comp/bottom-navigation.html). */
    const val ABAS_IDEAL_MAX = 3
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
    /** Canto do botão, no fundo e na máscara da ondulação (https://developer.samsung.com/one-ui/comp/button.html). */
    const val CANTO_BOTAO = 18f
    // Os outros cantos: a documentação é omissa (https://developer.samsung.com/one-ui/layout/basic.html); valores do projeto
    const val CANTO_CARTAO = 26f
    const val CANTO_JANELA = 28f
    const val CANTO_MINIATURA = 12f
    const val CANTO_CAPA = 20f

    // Espaços
    /**
     * Cartão até a borda da tela: 10 dp, medidos no Telefone da Samsung (referência de margens escolhida pelo Yago).
     * A grade oficial pede 24 dp para o que se toca; o texto das linhas fica a 30 dp da borda, com a folga do cartão.
     */
    const val CARTAO_BORDA = 10f
    /** Janela do pé da tela até as bordas dos lados: a margem mínima (https://developer.samsung.com/one-ui/layout/grid.html). */
    const val JANELA_BORDA = MARGEM_MINIMA
    /** Janela até o pé da tela. A página é omissa sobre margem vertical; valor do projeto. */
    const val JANELA_PE = 8f
    const val JANELA_MAX = 480f
    /** Texto solto, como título de grupo, até a borda: 28 dp, como a letra do grupo no Telefone. */
    const val TEXTO_BORDA = 28f
    const val DIVISORIA_INICIO = 68f
    const val DIVISORIA_FIM = 18f
    /**
     * Filtro: pílula de 36 dp (107 px na Galeria) só atrás do escolhido, com 14 dp de folga de cada lado, então os
     * textos ficam a 28 dp um do outro. A área de toque tem 48 dp de altura.
     */
    const val PILULA_ALTURA = 36f
    const val PILULA_FOLGA = 14f
    const val PILULA_TOQUE = 48f
    const val BOTAO_ICONE = 44f
    /** Botão redondo de voltar ao topo, centrado acima da barra de baixo, a 8 dp dela (Telefone da Samsung). */
    const val BOTAO_TOPO = 40f
    const val BOTAO_TOPO_ATE_BARRA = 8f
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
