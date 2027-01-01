// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tema.yrrc.valores.Medidas
import com.tema.yrrc.valores.Texto

/**
 * Tela Sobre: voltar à esquerda e ⓘ à direita (abre a página do app nas configurações do Android); no centro, o nome
 * em 40 sp Light, "Versão x.y.z" em 16 sp cinza e uma frase do que o app faz em 14 sp cinza; embaixo, as pílulas de
 * licenças e de código-fonte. Chega-se a ela pelo menu dos três pontos ou por Configurações.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TelaSobre(
    nome: String, versao: String, frase: String,
    aoVoltar: () -> Unit, aoLicencas: () -> Unit,
    aoInformacoes: (() -> Unit)? = null, aoCodigo: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().background(cs.background).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(Medidas.BARRA_RECOLHIDA.dp).padding(horizontal = Medidas.BARRA_TOPO_FOLGA.dp),
            verticalAlignment = Alignment.CenterVertically) {
            BotaoIcone(Icones.Voltar, aoVoltar)
            Spacer(Modifier.weight(1f))
            if (aoInformacoes != null) BotaoIcone(Icones.Informacoes.chamado("Informações do app"), aoInformacoes)
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = Medidas.TEXTO_BORDA.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(nome, fontSize = Texto.TituloGrande.sp.sp, fontWeight = FontWeight.Light, color = cs.onBackground,
                textAlign = TextAlign.Center, lineHeight = 46.sp)
            Spacer(Modifier.height(10.dp))
            Text("Versão $versao", fontSize = Texto.Apoio.sp.sp, color = cs.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(frase, fontSize = Texto.Grupo.sp.sp, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        FlowRow(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BotaoPilula("Licenças de código aberto", aoLicencas, principal = false)
            if (aoCodigo != null) BotaoPilula("Código-fonte no GitHub", aoCodigo, principal = false)
        }
    }
}

/** Um componente na lista de licenças. */
class Licenca(val nome: String, val autor: String, val licenca: String, val texto: String)

/**
 * Lista de licenças: um cartão com cada componente (nome em 18 sp, autor · licença em 13 sp cinza) e a seta que abre
 * o texto em 11 sp monoespaçado.
 */
@Composable
fun TelaLicencas(licencas: List<Licenca>, aoVoltar: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val estado = rememberListaComCabecalho("tema.licencas")
    var aberta by rememberSaveable { mutableIntStateOf(-1) }
    Box(modifier.fillMaxSize().background(cs.background)) {
        LazyColumn(Modifier.fillMaxSize(), state = estado,
            contentPadding = PaddingValues(start = margemLateral(), end = margemLateral(), bottom = 40.dp)) {
            item { CabecalhoTitulo() }
            item {
                Cartao {
                    Column(Modifier.padding(vertical = 6.dp)) {
                        licencas.forEachIndexed { i, l ->
                            if (i > 0) Divisoria(20.dp)
                            val giro by animateFloatAsState(if (aberta == i) 180f else 0f, basica(), label = "seta")
                            Column(Modifier.fillMaxWidth().animateContentSize(basica())) {
                                Row(Modifier.fillMaxWidth().clickable { aberta = if (aberta == i) -1 else i }.padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(l.nome, fontSize = Texto.Item.sp.sp, color = cs.onBackground)
                                        Text(detalhe(l.autor, l.licenca), fontSize = Texto.Detalhe.sp.sp, color = cs.onSurfaceVariant)
                                    }
                                    Icone(Icones.SetaBaixo.chamado(if (aberta == i) "Esconder o texto" else "Ver o texto"),
                                        Modifier.rotate(giro), cs.onSurfaceVariant, Medidas.ICONE_PEQUENO.dp)
                                }
                                if (aberta == i) Text(l.texto, Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
                                    fontSize = Texto.Licenca.sp.sp, lineHeight = 15.sp, fontFamily = FontFamily.Monospace, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item { EspacoRolagem(estado) }
        }
        BarraTopo("Licenças", null, estado, aoVoltar = aoVoltar)
    }
}
