// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.amostra

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.tema.yrrc.Exibicao
import com.tema.yrrc.Ordem

enum class Tela { Inicio, Pesquisa, Sobre, Licencas }
enum class Janela { Nenhuma, Menu, Folha, Opcoes, Dialogo, Progresso }
enum class Campo { Nome, Data, Tamanho }

/** Um item da lista de exemplo. */
class Item(val id: Int, val nome: String, val tipo: String, val tamanho: String, val grupo: String)

val ITENS = listOf(
    Item(1, "Relatório fotográfico", "PDF", "2,4 MB", "Hoje"),
    Item(2, "Planta baixa térreo", "DWG", "880 KB", "Hoje"),
    Item(3, "Orçamento da obra", "XLSX", "96 KB", "Hoje"),
    Item(4, "Memorial de cálculo", "DOCX", "310 KB", "Hoje"),
    Item(5, "Fachada norte", "JPG", "3,1 MB", "Ontem"),
    Item(6, "Notas da reunião", "TXT", "4 KB", "Ontem"),
    Item(7, "Manual da calculadora", "PDF", "5,6 MB", "Ontem"),
)

/** O que a amostra mostra agora. Os testes mudam isto para chegar a cada tela. */
class Estado {
    var tela by mutableStateOf(Tela.Inicio)
    var aba by mutableStateOf(0)
    var janela by mutableStateOf(Janela.Nenhuma)
    val selecao = mutableStateListOf<Int>()
    var selecionando by mutableStateOf(false)
    var busca by mutableStateOf("")
    var exibicao by mutableStateOf(Exibicao.Lista)
    var ordem by mutableStateOf(Ordem(Campo.Nome))
    var filtro by mutableStateOf(0)
    var chaveA by mutableStateOf(true)
    var chaveB by mutableStateOf(false)
    var opcao by mutableStateOf(1)
    var abaInterna by mutableStateOf(0)

    fun sairDaSelecao() { selecionando = false; selecao.clear() }
}
