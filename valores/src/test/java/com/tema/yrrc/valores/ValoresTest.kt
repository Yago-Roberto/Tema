// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.valores

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValoresTest {
    @Test fun textoDeApoioPassaNoContrasteMinimo() {
        // 4,5:1 é o mínimo para texto pequeno (https://developer.samsung.com/one-ui/accessibility/color-contrast.html),
        // sobre o fundo, o cartão e a pílula (dica do campo de busca)
        for (escuro in listOf(true, false)) {
            for (fundo in listOf(Cores.Fundo, Cores.Cartao, Cores.Pilula)) {
                val c = Cores.contraste(Cores.Apoio.de(escuro), fundo.de(escuro))
                assertTrue("apoio ${if (escuro) "escuro" else "claro"}: $c", c >= 4.5)
            }
        }
    }

    @Test fun cinzaDaSamsungNaoPassaNoClaro() {
        assertTrue(Cores.contraste(0xFF909090, 0xFFF2F2F2) < 4.5)
    }

    @Test fun abaInativaLegivel() {
        // A aba inativa fica sobre o vidro, que é próximo do cartão
        for (escuro in listOf(true, false)) {
            val cor = Cores.sobre(Cores.Texto.de(escuro), Cores.ALFA_ABA_INATIVA, Cores.Cartao.de(escuro))
            assertTrue(Cores.contraste(cor, Cores.Cartao.de(escuro)) >= 4.5)
        }
    }

    @Test fun indicadorPertoDaGaleria() {
        // Na Galeria o indicador é #3F3E3E sobre a barra #242424
        val ind = Cores.sobre(0xFFFFFFFF, Cores.ALFA_INDICADOR, 0xFF242424)
        val r = ((ind shr 16) and 0xFF).toInt()
        assertTrue("vermelho $r", r in 0x3A..0x44)
    }

    @Test fun barraDeBaixoComoNoTelefone() {
        // Telefone da Samsung, a 3 px por dp: barra de 56 dp, pílula de 48 por 80 dp a 4 dp da borda
        assertEquals(56f, Regras.alturaBarra, 0f)
        assertEquals(304f, Regras.larguraBarra(4), 0f)
        assertEquals(80f, Regras.larguraIndicador(72f), 0f)
        assertEquals(4f, Regras.folgaDoIndicador, 0f)
        assertEquals(72f, Regras.larguraAba(50f), 0f)
        assertEquals(96f, Regras.larguraAba(80f), 0f)
        assertTrue(Medidas.INDICADOR_ALTURA < Regras.alturaBarra)
        // O indicador passa da aba, mas não sai da barra
        assertTrue((Medidas.INDICADOR_LARGURA - Medidas.ABA_LARGURA) / 2 < Medidas.BARRA_FOLGA_LATERAL)
    }

    @Test fun indicadorComAMesmaFolgaEmVoltaToda() {
        val emCima = Regras.folgaDoIndicador
        for (aba in listOf(72f, 86f, 110f)) {
            val nasPontas = Medidas.BARRA_FOLGA_LATERAL - (Regras.larguraIndicador(aba) - aba) / 2
            assertEquals("aba de $aba dp", emCima, nasPontas, 0.01f)
        }
    }

    @Test fun distanciaDoPe() {
        assertEquals(8f, Regras.distanciaDoPe(0f), 0f)
        assertEquals(8f, Regras.distanciaDoPe(24f), 0f)
        assertEquals(56f, Regras.distanciaDoPe(48f), 0f)
    }

    @Test fun acoesDaSelecao() {
        for (n in 0..5) { val d = Regras.dividirAcoes(n); assertEquals(n, d.visiveis); assertFalse(d.temMais) }
        for (n in 6..9) { val d = Regras.dividirAcoes(n); assertEquals(4, d.visiveis); assertTrue(d.temMais) }
    }

    @Test fun noMaximoTresBotoesNoTopo() {
        for (n in 0..6) for (lupa in listOf(true, false)) for (menu in listOf(true, false)) {
            val cabem = Regras.acoesNoTopo(n, lupa, menu)
            val sobra = n - cabem
            val temMenu = menu || sobra > 0
            val total = cabem + (if (lupa) 1 else 0) + (if (temMenu) 1 else 0)
            assertTrue("n=$n lupa=$lupa menu=$menu: $total botões", total <= Medidas.ACOES_TOPO_MAX)
            assertTrue(cabem >= 0)
            // Não sobra vaga vazia quando há ação guardada no menu
            if (sobra > 0) assertEquals(Medidas.ACOES_TOPO_MAX, total)
        }
    }

    @Test fun titulos() {
        assertEquals("Selecionar itens", Regras.tituloSelecao(0))
        assertEquals("1 selecionado", Regras.tituloSelecao(1))
        assertEquals("3 selecionados", Regras.tituloSelecao(3))
        assertEquals("Hoje · 6 itens", Regras.tituloGrupo("Hoje", 6))
        assertEquals("Ontem · 1 item", Regras.tituloGrupo("Ontem", 1))
    }

    @Test fun tamanhosDeTextoEmOrdem() {
        val t = listOf(Texto.TituloGrande, Texto.TituloJanela, Texto.TituloBarra, Texto.Item, Texto.BotaoTexto,
            Texto.Apoio, Texto.Pilula, Texto.Grupo, Texto.Detalhe, Texto.RotuloBarra)
        assertEquals(t.map { it.sp }.sortedDescending(), t.map { it.sp })
        assertTrue(t.filter { it !== Texto.RotuloBarra }.all { it.sp >= 13f })
    }

    @Test fun celularDeitadoSemTitulo() {
        assertTrue(Regras.soBotoesNoTopo(780f, 360f, deDentro = false))
        assertFalse(Regras.soBotoesNoTopo(780f, 360f, deDentro = true))
        assertFalse(Regras.soBotoesNoTopo(360f, 780f, deDentro = false))
        assertFalse(Regras.soBotoesNoTopo(1280f, 800f, deDentro = false))
    }

    @Test fun barraDeAcoesNuncaComUmBotaoSo() {
        assertFalse(Regras.mostraBarraDeAcoes(0))
        assertFalse(Regras.mostraBarraDeAcoes(1))
        assertTrue(Regras.mostraBarraDeAcoes(2))
    }

    @Test fun paineisEClassesDeJanela() {
        assertEquals(Regras.ClasseDeJanela.Compacta, Regras.classeDeJanela(412f))
        assertEquals(Regras.ClasseDeJanela.Media, Regras.classeDeJanela(700f))
        assertEquals(Regras.ClasseDeJanela.Expandida, Regras.classeDeJanela(1280f))
        assertEquals(1f, Regras.primeiroPainel(412f, false), 0f)
        assertEquals(0.42f, Regras.primeiroPainel(800f, false), 0f)
        assertEquals(0.38f, Regras.primeiroPainel(1280f, false), 0f)
        assertEquals(0.5f, Regras.primeiroPainel(750f, true), 0f)
    }

    @Test fun movimentoDentroDaFaixaOficial() {
        for (d in listOf(Movimento.CURTA, Movimento.MEDIA, Movimento.LONGA)) assertTrue(d in Movimento.DURACAO_MIN..Movimento.DURACAO_MAX)
        assertEquals(100, Movimento.dentroDaFaixa(40))
        assertEquals(500, Movimento.dentroDaFaixa(900))
    }

    @Test fun margemMinimaOficial() {
        assertEquals(24f, Medidas.MARGEM_MINIMA, 0f)
        assertTrue(Medidas.JANELA_BORDA >= 24f)
        // Cartão e botões do topo seguem o Telefone da Samsung (escolha do Yago), não a grade
        assertEquals(10f, Medidas.CARTAO_BORDA, 0f)
        assertEquals(12f, Medidas.BARRA_TOPO_FOLGA, 0f)
        assertEquals(60f, Medidas.TITULO_X_COM_VOLTAR, 0f)
        assertEquals(28f, Medidas.TEXTO_BORDA, 0f)
        assertEquals(18f, Medidas.CANTO_BOTAO, 0f)
    }

    @Test fun azulDeReservaDaPagina() {
        val azul = Cores.AzulSamsung.BotaoContido
        assertEquals(0xFF0072DE, azul.claro)
        assertEquals(0xFF3E91FF, azul.escuro)
        // Texto sobre o botão: branco no #0072DE (4,71:1), preto no #3E91FF, porque o branco dá só 3,13:1
        assertEquals(0xFFFFFFFF, Cores.textoSobre(azul.claro))
        assertEquals(0xFF000000, Cores.textoSobre(azul.escuro))
        // Como texto pequeno, o #0072DE passa sobre o cartão branco e fica em 4,2:1 sobre o fundo #F2F2F2
        assertTrue(Cores.contraste(azul.claro, Cores.Cartao.claro) >= 4.5)
        assertTrue(Cores.contraste(azul.claro, Cores.Fundo.claro) < 4.5)
    }

    @Test fun voltarAoTopo() {
        assertFalse(Regras.mostraVoltarAoTopo(3, aPartirDe = 8))
        assertTrue(Regras.mostraVoltarAoTopo(8, aPartirDe = 8))
        assertEquals(8f + 56f + 8f, Regras.acimaDaBarra(0f), 0f)
    }

    @Test fun tituloVivo() {
        // Verde pastel da paleta no escuro vira um verde vivo perto do #6FDF4C do Gravador de voz da Samsung
        val (h, sat, l) = Cores.hsl(Cores.vivo(0xFFA6D394, Cores.Fundo.escuro, true))
        assertEquals(Cores.hsl(0xFF6FDF4C).first, h, 4.0)
        assertEquals(0.70, sat, 0.02)
        assertEquals(0.59, l, 0.02)
        // Qualquer matiz dá 4,5:1 sobre o fundo, no claro e no escuro
        for (base in listOf(0xFFA6D394, 0xFFAAC7FF, 0xFFE0C66A, 0xFFD0BCFF, 0xFFFFB4AB, 0xFF80D5D0)) {
            assertTrue(Cores.contraste(Cores.vivo(base, Cores.Fundo.escuro, true), Cores.Fundo.escuro) >= 4.5)
            assertTrue(Cores.contraste(Cores.vivo(base, Cores.Fundo.claro, false), Cores.Fundo.claro) >= 4.5)
        }
        // Rótulo da aba escolhida: 4,5:1 sobre a pílula da aba, também no escuro
        for (base in listOf(0xFFA6D394, 0xFFAAC7FF, 0xFFD0BCFF)) for (escuro in listOf(true, false)) {
            val f = Cores.PilulaDaAba.de(escuro)
            assertTrue(Cores.contraste(Cores.vivo(base, f, escuro), f) >= 4.5)
        }
        // Cinza continua cinza
        assertEquals(0xFF888888, Cores.vivo(0xFF888888, Cores.Fundo.escuro, true))
        // Ida e volta do HSL
        assertEquals(0xFF6FDF4C, Cores.deHsl(Cores.hsl(0xFF6FDF4C).first, Cores.hsl(0xFF6FDF4C).second, Cores.hsl(0xFF6FDF4C).third))
    }
}
