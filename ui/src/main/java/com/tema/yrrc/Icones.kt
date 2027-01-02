// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
// Desenho próprio. Gerado por scripts/icones.py: não edite à mão.
package com.tema.yrrc

/** Ícones de uso geral, comuns a todos os apps. Cada app mantém os próprios desenhos à parte. */
object Icones {
    val Voltar = Desenho("Voltar", listOf(
        Traco("M19,12 H5.5", 1.6f),
        Traco("M11,6.25 L5.25,12 L11,17.75", 1.6f),
    ))
    val Avancar = Desenho("Avançar", listOf(
        Traco("M5,12 H18.5", 1.6f),
        Traco("M13,6.25 L18.75,12 L13,17.75", 1.6f),
    ))
    val Fechar = Desenho("Fechar", listOf(
        Traco("M6.5,6.5 L17.5,17.5", 1.6f),
        Traco("M17.5,6.5 L6.5,17.5", 1.6f),
    ))
    val Lupa = Desenho("Pesquisar", listOf(
        Traco("M4.75,10.75 A6,6 0 1 0 16.75,10.75 A6,6 0 1 0 4.75,10.75 Z", 1.6f),
        Traco("M15.25,15.25 L19.5,19.5", 1.6f),
    ))
    val TresPontos = Desenho("Mais opções", listOf(
        Traco("M10.65,6 A1.35,1.35 0 1 0 13.35,6 A1.35,1.35 0 1 0 10.65,6 Z", 0f),
        Traco("M10.65,12 A1.35,1.35 0 1 0 13.35,12 A1.35,1.35 0 1 0 10.65,12 Z", 0f),
        Traco("M10.65,18 A1.35,1.35 0 1 0 13.35,18 A1.35,1.35 0 1 0 10.65,18 Z", 0f),
    ))
    val Ordenar = Desenho("Opções da lista", listOf(
        Traco("M4.75,7 H19.25", 1.6f),
        Traco("M4.75,12 H14.75", 1.6f),
        Traco("M4.75,17 H10.25", 1.6f),
    ))
    val Menu = Desenho("Menu", listOf(
        Traco("M4.75,7 H19.25", 1.6f),
        Traco("M4.75,12 H19.25", 1.6f),
        Traco("M4.75,17 H19.25", 1.6f),
    ))
    val Marcar = Desenho("Concluir", listOf(
        Traco("M5.25,12.5 L9.75,17 L18.75,7.5", 1.6f),
    ))
    val Compartilhar = Desenho("Compartilhar", listOf(
        Traco("M5,13.25 V17 A2.5,2.5 0 0 0 7.5,19.5 H16.5 A2.5,2.5 0 0 0 19,17 V13.25", 1.6f),
        Traco("M12,15 V4.5", 1.6f),
        Traco("M8,8.5 L12,4.5 L16,8.5", 1.6f),
    ))
    val Excluir = Desenho("Excluir", listOf(
        Traco("M4.5,7 H19.5", 1.6f),
        Traco("M9.5,7 V5.5 A1.25,1.25 0 0 1 10.75,4.25 H13.25 A1.25,1.25 0 0 1 14.5,5.5 V7", 1.6f),
        Traco("M6.5,7 L7.3,17.6 A2.25,2.25 0 0 0 9.55,19.75 H14.45 A2.25,2.25 0 0 0 16.7,17.6 L17.5,7", 1.6f),
        Traco("M10.25,10.75 V16", 1.6f),
        Traco("M13.75,10.75 V16", 1.6f),
    ))
    val Informacoes = Desenho("Informações", listOf(
        Traco("M3.5,12 A8.5,8.5 0 1 0 20.5,12 A8.5,8.5 0 1 0 3.5,12 Z", 1.6f),
        Traco("M12,11 V16.5", 1.6f),
        Traco("M10.95,7.85 A1.05,1.05 0 1 0 13.05,7.85 A1.05,1.05 0 1 0 10.95,7.85 Z", 0f),
    ))
    val Alerta = Desenho("Atenção", listOf(
        Traco("M10.4,5.1 L3.9,16.9 A1.8,1.8 0 0 0 5.5,19.6 H18.5 A1.8,1.8 0 0 0 20.1,16.9 L13.6,5.1 A1.8,1.8 0 0 0 10.4,5.1 Z", 1.6f),
        Traco("M12,9.75 V13.5", 1.6f),
        Traco("M11,16.4 A1,1 0 1 0 13,16.4 A1,1 0 1 0 11,16.4 Z", 0f),
    ))
    val SetaDireita = Desenho("Abrir", listOf(
        Traco("M9.5,6.5 L15,12 L9.5,17.5", 1.6f),
    ))
    val SetaBaixo = Desenho("Abrir", listOf(
        Traco("M6.5,9.5 L12,15 L17.5,9.5", 1.6f),
    ))
    val SetaCima = Desenho("Recolher", listOf(
        Traco("M6.5,14.5 L12,9 L17.5,14.5", 1.6f),
    ))
    /** Voltar ao topo: traço em cima e seta para cima, desenho próprio. */
    val Topo = Desenho("Voltar ao topo", listOf(
        Traco("M6,6 H18", 1.6f),
        Traco("M6,16.5 L12,10.5 L18,16.5", 1.6f),
    ))
    val Copiar = Desenho("Copiar", listOf(
        Traco("M11,8.5 H17 A2.5,2.5 0 0 1 19.5,11 V17 A2.5,2.5 0 0 1 17,19.5 H11 A2.5,2.5 0 0 1 8.5,17 V11 A2.5,2.5 0 0 1 11,8.5 Z", 1.6f),
        Traco("M15.5,5.5 A1,1 0 0 0 14.5,4.5 H7 A2.5,2.5 0 0 0 4.5,7 V14.5 A1,1 0 0 0 5.5,15.5", 1.6f),
    ))
    val Adicionar = Desenho("Adicionar", listOf(
        Traco("M12,5 V19", 1.6f),
        Traco("M5,12 H19", 1.6f),
    ))
    val Lista = Desenho("Lista", listOf(
        Traco("M4.45,7 A1.15,1.15 0 1 0 6.75,7 A1.15,1.15 0 1 0 4.45,7 Z", 0f),
        Traco("M4.45,12 A1.15,1.15 0 1 0 6.75,12 A1.15,1.15 0 1 0 4.45,12 Z", 0f),
        Traco("M4.45,17 A1.15,1.15 0 1 0 6.75,17 A1.15,1.15 0 1 0 4.45,17 Z", 0f),
        Traco("M9.25,7 H19", 1.6f),
        Traco("M9.25,12 H19", 1.6f),
        Traco("M9.25,17 H19", 1.6f),
    ))
    val Grade = Desenho("Grade", listOf(
        Traco("M6.25,4.5 H9 A1.75,1.75 0 0 1 10.75,6.25 V9 A1.75,1.75 0 0 1 9,10.75 H6.25 A1.75,1.75 0 0 1 4.5,9 V6.25 A1.75,1.75 0 0 1 6.25,4.5 Z", 1.6f),
        Traco("M15,4.5 H17.75 A1.75,1.75 0 0 1 19.5,6.25 V9 A1.75,1.75 0 0 1 17.75,10.75 H15 A1.75,1.75 0 0 1 13.25,9 V6.25 A1.75,1.75 0 0 1 15,4.5 Z", 1.6f),
        Traco("M6.25,13.25 H9 A1.75,1.75 0 0 1 10.75,15 V17.75 A1.75,1.75 0 0 1 9,19.5 H6.25 A1.75,1.75 0 0 1 4.5,17.75 V15 A1.75,1.75 0 0 1 6.25,13.25 Z", 1.6f),
        Traco("M15,13.25 H17.75 A1.75,1.75 0 0 1 19.5,15 V17.75 A1.75,1.75 0 0 1 17.75,19.5 H15 A1.75,1.75 0 0 1 13.25,17.75 V15 A1.75,1.75 0 0 1 15,13.25 Z", 1.6f),
    ))
    val Relogio = Desenho("Recente", listOf(
        Traco("M3.75,12 A8.25,8.25 0 1 0 20.25,12 A8.25,8.25 0 1 0 3.75,12 Z", 1.6f),
        Traco("M12,7.75 V12 L14.9,13.75", 1.6f),
    ))
    val Configuracoes = Desenho("Configurações", listOf(
        Traco("M9.702,5.92 L10.297,3.775 L13.703,3.775 L14.298,5.92 L14.675,6.076 L16.612,4.979 L19.021,7.388 L17.924,9.325 L18.08,9.702 L20.225,10.297 L20.225,13.703 L18.08,14.298 L17.924,14.675 L19.021,16.612 L16.612,19.021 L14.675,17.924 L14.298,18.08 L13.703,20.225 L10.297,20.225 L9.702,18.08 L9.325,17.924 L7.388,19.021 L4.979,16.612 L6.076,14.675 L5.92,14.298 L3.775,13.703 L3.775,10.297 L5.92,9.702 L6.076,9.325 L4.979,7.388 L7.388,4.979 L9.325,6.076 Z", 1.6f),
        Traco("M9.1,12 A2.9,2.9 0 1 0 14.9,12 A2.9,2.9 0 1 0 9.1,12 Z", 1.6f),
    ))
    val Codigo = Desenho("Código-fonte", listOf(
        Traco("M8,7.25 L3.75,12 L8,16.75", 1.6f),
        Traco("M16,7.25 L20.25,12 L16,16.75", 1.6f),
        Traco("M13.5,5.5 L10.5,18.5", 1.6f),
    ))
    val Abrir = Desenho("Abrir", listOf(
        Traco("M10.25,5.25 H7.5 A2.25,2.25 0 0 0 5.25,7.5 V16.5 A2.25,2.25 0 0 0 7.5,18.75 H16.5 A2.25,2.25 0 0 0 18.75,16.5 V13.75", 1.6f),
        Traco("M14,4.75 H19.25 V10", 1.6f),
        Traco("M19,5 L11.75,12.25", 1.6f),
    ))
    val Salvar = Desenho("Salvar", listOf(
        Traco("M5,13.25 V17 A2.5,2.5 0 0 0 7.5,19.5 H16.5 A2.5,2.5 0 0 0 19,17 V13.25", 1.6f),
        Traco("M12,4.5 V14.9", 1.6f),
        Traco("M8,10.9 L12,14.9 L16,10.9", 1.6f),
    ))
    val Pasta = Desenho("Pasta", listOf(
        Traco("M3.75,7.5 A2.25,2.25 0 0 1 6,5.25 H9.1 L11.35,7.5 H18 A2.25,2.25 0 0 1 20.25,9.75 V16.5 A2.25,2.25 0 0 1 18,18.75 H6 A2.25,2.25 0 0 1 3.75,16.5 Z", 1.6f),
    ))
    val Coracao = Desenho("Favorito", listOf(
        Traco("M12,19.25 C9.1,17.25 4.5,13.9 4.5,9.75 C4.5,7.25 6.35,5.35 8.65,5.35 C10.1,5.35 11.3,6.1 12,7.3 C12.7,6.1 13.9,5.35 15.35,5.35 C17.65,5.35 19.5,7.25 19.5,9.75 C19.5,13.9 14.9,17.25 12,19.25 Z", 1.6f),
    ))

    /** Todos, na ordem do script, para a folha de prévia. */
    val todos: List<Pair<String, Desenho>> = listOf(
        "Voltar" to Voltar,
        "Avancar" to Avancar,
        "Fechar" to Fechar,
        "Lupa" to Lupa,
        "TresPontos" to TresPontos,
        "Ordenar" to Ordenar,
        "Menu" to Menu,
        "Marcar" to Marcar,
        "Compartilhar" to Compartilhar,
        "Excluir" to Excluir,
        "Informacoes" to Informacoes,
        "Alerta" to Alerta,
        "SetaDireita" to SetaDireita,
        "SetaBaixo" to SetaBaixo,
        "SetaCima" to SetaCima,
        "Copiar" to Copiar,
        "Adicionar" to Adicionar,
        "Lista" to Lista,
        "Grade" to Grade,
        "Relogio" to Relogio,
        "Configuracoes" to Configuracoes,
        "Codigo" to Codigo,
        "Abrir" to Abrir,
        "Salvar" to Salvar,
        "Pasta" to Pasta,
        "Coracao" to Coracao,
    )
}
