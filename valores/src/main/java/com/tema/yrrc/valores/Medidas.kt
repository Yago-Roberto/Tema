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
    /**
     * Botões do topo até a borda: 14 dp, medidos no Telefone da Samsung, que o Yago escolheu como referência de
     * margens (01/01/2027). A grade oficial pede 24 dp; o botão de 44 dp já tem folga dentro dele.
     */
    const val BARRA_TOPO_FOLGA = 14f
    /** Começo do título recolhido, sem e com o botão de voltar (14 dp, 44 dp de botão e 8 dp de folga; 66 dp na Galeria). */
    const val TITULO_X = MARGEM_MINIMA
    const val TITULO_X_COM_VOLTAR = BARRA_TOPO_FOLGA + 44f + 8f
    /** Linha de botões das telas sem cabeçalho grande (Calculadora, Câmera). */
    const val LINHA_BOTOES = 44f
    /** Botões soltos à direita do cabeçalho, contando lupa e três pontos. */
    const val ACOES_TOPO_MAX = 3

    // Barra de baixo. A página oficial é omissa sobre altura, indicador e cor
    // (https://developer.samsung.com/one-ui/comp/bottom-navigation.html); as medidas abaixo são do Telefone da
    // Samsung (aba Contatos), que o Yago escolheu como referência: barra de 64 dp, pílula de 55 por 89 dp, a 4,5 dp da
    // borda em volta toda
    const val BARRA_ALTURA = 64f
    const val BARRA_ITEM = 46f
    const val BARRA_FOLGA_VERTICAL = 9f
    /** Folga das pontas da barra até a primeira e a última aba: o indicador fica a 4,5 dp da borda, como em cima e embaixo. */
    const val BARRA_FOLGA_LATERAL = 8.5f
    /** Distância do pé da tela com navegação por gestos; com os 3 botões, a mesma distância acima deles. */
    const val BARRA_PE = 8f
    const val ABA_LARGURA = 82f
    /** Rótulo longo: a aba passa a ter a largura dele mais isto. */
    const val ABA_FOLGA_ROTULO = 16f
    /** Indicador numa aba de 82 dp: a aba mais 4 dp de cada lado (89 dp no Telefone). */
    const val INDICADOR_LARGURA = 90f
    const val INDICADOR_ALTURA = 55f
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
     * Cartão até a borda da tela: 12 dp, medidos no Telefone da Samsung (referência de margens escolhida pelo Yago).
     * A grade oficial pede 24 dp para o que se toca; o texto das linhas fica a 32 dp da borda, com a folga do cartão.
     */
    const val CARTAO_BORDA = 12f
    /** Janela do pé da tela até as bordas dos lados: a margem mínima (https://developer.samsung.com/one-ui/layout/grid.html). */
    const val JANELA_BORDA = MARGEM_MINIMA
    /** Janela até o pé da tela. A página é omissa sobre margem vertical; valor do projeto. */
    const val JANELA_PE = 8f
    const val JANELA_MAX = 480f
    const val TEXTO_BORDA = 24f
    const val DIVISORIA_INICIO = 68f
    const val DIVISORIA_FIM = 18f
    const val PILULA_ALTURA = 36f
    const val PILULA_FOLGA = 16f
    const val BOTAO_ICONE = 44f
    /** Botão redondo de voltar ao topo, centrado acima da barra de baixo, a 10 dp dela (Telefone da Samsung). */
    const val BOTAO_TOPO = 46f
    const val BOTAO_TOPO_ATE_BARRA = 10f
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
