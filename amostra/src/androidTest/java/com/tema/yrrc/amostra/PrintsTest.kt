// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.amostra

import android.content.Intent
import android.graphics.Bitmap
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Abre a amostra e tira prints de cada peça, nos temas claro e escuro. A CI baixa os prints do emulador. */
@RunWith(AndroidJUnit4::class)
class PrintsTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val ctx = inst.targetContext
    private val pasta = File(ctx.getExternalFilesDir(null), "prints").apply { mkdirs() }

    private fun print(nome: String, espera: Long = 1500) {
        Thread.sleep(espera)
        inst.waitForIdleSync()
        val b: Bitmap = inst.uiAutomation.takeScreenshot() ?: return
        File(pasta, "$nome.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun shell(cmd: String) {
        inst.uiAutomation.executeShellCommand(cmd).close()
        Thread.sleep(1200)
    }

    @Test fun telas() {
        shell("settings put global animator_duration_scale 0")
        // Sem a janela de "não está respondendo" do sistema por cima dos prints
        shell("settings put global hide_error_dialogs 1")
        // O cabeçalho lembra o estado entre aberturas; os prints começam com ele aberto
        ctx.getSharedPreferences("tema_cabecalhos", 0).edit().clear().commit()
        ctx.getSharedPreferences("tema_buscas", 0).edit()
            .putString("amostra", listOf("planta", "orçamento", "fachada").joinToString("\u001F")).commit()
        for (tema in listOf("claro", "escuro")) {
            shell("cmd uimode night " + if (tema == "escuro") "yes" else "no")
            val cena = ActivityScenario.launch<MainActivity>(Intent(ctx, MainActivity::class.java))
            fun f(bloco: Estado.() -> Unit) = cena.onActivity { it.estado.bloco() }

            print("01_lista_$tema", 2500)
            shell("input swipe 540 1600 540 700 300")
            print("02_lista_recolhida_$tema")
            shell("input swipe 540 1600 540 700 300")
            print("02b_voltar_ao_topo_$tema")
            shell("input swipe 540 700 540 1800 300")
            shell("input swipe 540 700 540 1800 300")
            f { selecionando = true; selecao.addAll(listOf(1, 3)) }
            print("03_selecao_$tema")
            f { sairDaSelecao(); janela = Janela.Opcoes }
            print("04_opcoes_da_lista_$tema")
            f { janela = Janela.Nenhuma; aba = 1 }
            print("05_controles_$tema")
            shell("input swipe 540 1700 540 500 300")
            print("06_controles_rolado_$tema")
            f { aba = 2; janela = Janela.Menu }
            print("07_menu_$tema")
            f { janela = Janela.Folha }
            print("08_folha_$tema")
            f { janela = Janela.Dialogo }
            print("09_dialogo_$tema")
            f { janela = Janela.Progresso }
            print("09b_progresso_$tema")
            f { janela = Janela.Nenhuma; aba = 3 }
            print("10_icones_$tema")
            f { aba = 0; busca = ""; tela = Tela.Pesquisa }
            print("11_pesquisa_$tema")
            f { busca = "plan" }
            print("12_pesquisa_resultados_$tema")
            f { busca = ""; tela = Tela.Sobre }
            print("13_sobre_$tema")
            f { tela = Tela.Licencas }
            print("14_licencas_$tema")
            f { tela = Tela.Inicio }
            cena.close()
        }
        shell("cmd uimode night no")
        shell("settings put global animator_duration_scale 1")
        assertTrue("nenhum print salvo", (pasta.list()?.size ?: 0) >= 30)
    }
}
