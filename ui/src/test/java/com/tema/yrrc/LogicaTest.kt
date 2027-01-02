// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicaTest {
    @Test fun buscaSemAcentoNemMaiuscula() {
        assertTrue(Busca.pontos("configuracoes", "Configurações") > 0)
        assertTrue(Busca.pontos("CAMERA", "Câmera") > 0)
        assertEquals(0, Busca.pontos("musica", "Calculadora"))
    }

    @Test fun buscaComPalavrasEmQualquerOrdem() {
        assertTrue(Busca.pontos("financeira calc", "Calculadora Financeira") > 0)
        assertEquals(0, Busca.pontos("financeira música", "Calculadora Financeira"))
    }

    @Test fun nomeInteiroVemPrimeiro() {
        val itens = listOf("Notas antigas", "Bloco de notas", "Notas")
        assertEquals(listOf("Notas", "Notas antigas", "Bloco de notas"), Busca.filtrar("notas", itens) { it })
    }

    @Test fun completar() {
        val nomes = listOf("Documentos", "Download", "Docs", "Música")
        assertEquals(listOf("Documentos", "Docs"), Busca.completar("doc", nomes))
        assertTrue(Busca.completar("", nomes).isEmpty())
    }

    @Test fun historicoSemRepetirEComLimite() {
        var guardado = emptyList<String>()
        val h = HistoricoBusca(maximo = 3) { guardado = it }
        h.adicionar("fotos"); h.adicionar("música"); h.adicionar("Fotos")
        assertEquals(listOf("Fotos", "música"), h.itens)
        h.adicionar("a"); h.adicionar("b")
        assertEquals(listOf("b", "a", "Fotos"), h.itens)
        assertEquals(h.itens, guardado)
        h.remover("a"); assertEquals(listOf("b", "Fotos"), h.itens)
        h.limpar(); assertTrue(h.itens.isEmpty())
        h.adicionar("   "); assertTrue(h.itens.isEmpty())
    }

    @Test fun historicoIdaEVolta() {
        val l = listOf("um", "dois · três", "quatro")
        assertEquals(l, HistoricoBusca.ler(HistoricoBusca.escrever(l)))
        assertTrue(HistoricoBusca.ler(null).isEmpty())
    }

    @Test fun tocarNaOrdemAtualInverte() {
        val o = Ordem("nome")
        assertEquals(Ordem("nome", false), o.tocar("nome"))
        assertEquals(Ordem("nome", true), o.tocar("nome").tocar("nome"))
        assertEquals(Ordem("data", true), Ordem("nome", false).tocar("data"))
    }

    @Test fun detalheJuntaCampos() {
        assertEquals("PDF · 2 MB · Hoje", detalhe("PDF", null, "2 MB", "", "Hoje"))
    }

    @Test fun iconeCheioPreencheSoAsFormasFechadas() {
        val d = Desenho("Teste", listOf(Traco("M1,1 H5 V5 Z", 1.6f), Traco("M1,8 L9,8", 1.6f), Traco("M2,2 A1,1 0 1 0 4,2 Z", 0f)))
        val c = d.cheio()
        assertEquals(listOf(0f, 1.6f, 1.6f, 0f), c.tracos.map { it.espessura })
        assertEquals("Teste", c.nome)
        // Duas formas fechadas viram um preenchimento par-ímpar: a de dentro fica furada
        val anel = Desenho("Anel", listOf(Traco("M2,2 H22 V22 H2 Z", 1.6f), Traco("M8,8 H16 V16 H8 Z", 1.6f))).cheio()
        assertTrue(anel.tracos[0].parImpar)
        assertEquals("M2,2 H22 V22 H2 Z M8,8 H16 V16 H8 Z", anel.tracos[0].d)
        assertEquals(3, anel.tracos.size)
    }

    @Test fun buscaToleraErroDeGrafia() {
        assertTrue(Busca.pontos("configuracos", "Configurações") > 0)
        assertTrue(Busca.pontos("camrea", "Câmera") > 0)
        assertTrue(Busca.pontos("calculdora", "Calculadora Financeira") > 0)
        assertEquals(0, Busca.pontos("cam", "Calculadora"))
        assertEquals(0, Busca.pontos("musica", "Calculadora"))
        // O que acerta a grafia vem antes
        assertEquals(listOf("Notas", "Nota"), Busca.filtrar("notas", listOf("Nota", "Notas")) { it })
        assertEquals(listOf("Música"), Busca.completar("musci", listOf("Música", "Mapas")))
    }
}
