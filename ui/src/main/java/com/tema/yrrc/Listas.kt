// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tema.yrrc.valores.Movimento
import com.tema.yrrc.valores.Cores
import com.tema.yrrc.valores.Medidas
import com.tema.yrrc.valores.Texto

/** Cartão de lista: canto de 26 dp, 12 dp das bordas, no tom de cartão. Itens relacionados vão num cartão só. */
@Composable
fun Cartao(modifier: Modifier = Modifier, conteudo: @Composable () -> Unit) {
    Box(
        modifier.fillMaxWidth().padding(horizontal = Medidas.CARTAO_BORDA.dp) // 24 dp: https://developer.samsung.com/one-ui/layout/grid.html
            .clip(RoundedCornerShape(Medidas.CANTO_CARTAO.dp)).background(MaterialTheme.colorScheme.surfaceContainer)
    ) { conteudo() }
}

/**
 * Linha fina entre os itens de um [Cartao]: começa onde começa o texto do item (68 dp, com ícone) e para 18 dp antes
 * da borda.
 */
@Composable
fun Divisoria(inicio: Dp = Medidas.DIVISORIA_INICIO.dp) {
    Box(Modifier.padding(start = inicio, end = Medidas.DIVISORIA_FIM.dp).fillMaxWidth().height(1.dp)
        .background(MaterialTheme.colorScheme.onBackground.copy(alpha = Cores.ALFA_DIVISORIA)))
}

/** Título de grupo: 14 sp Medium, em cinza, nunca na cor de destaque. */
@Composable
fun RotuloSecao(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto, modifier.padding(start = Medidas.TEXTO_BORDA.dp, end = Medidas.TEXTO_BORDA.dp, top = 22.dp, bottom = 10.dp),
        fontSize = Texto.Grupo.sp.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Título de grupo que recolhe, como "Hoje · 6 itens", com a seta à direita. */
@Composable
fun TituloGrupo(texto: String, aberto: Boolean, aoTocar: () -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val giro by animateFloatAsState(if (aberto) 0f else -90f, basica(), label = "seta")
    Row(
        modifier.fillMaxWidth().clickable(onClickLabel = if (aberto) "Recolher" else "Abrir", onClick = aoTocar)
            .padding(start = Medidas.TEXTO_BORDA.dp, end = 18.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(texto, Modifier.weight(1f), fontSize = Texto.Grupo.sp.sp, fontWeight = FontWeight.Medium, color = cs.onSurfaceVariant)
        Icone(Icones.SetaBaixo, Modifier.rotate(giro), cs.onSurfaceVariant, Medidas.ICONE_PEQUENO.dp)
    }
}

/**
 * Item de lista: ícone ou miniatura à esquerda, nome de 18 sp e detalhe de 13 sp em cinza, com os campos separados
 * por " · ". O guia pede nomes de até 31 caracteres; o que passar disso é cortado com reticências.
 */
@Composable
fun Linha(
    titulo: String, detalhe: String?, aoTocar: () -> Unit, modifier: Modifier = Modifier,
    aoSegurar: (() -> Unit)? = null, margem: Dp = 20.dp,
    inicio: (@Composable () -> Unit)? = null, fim: @Composable RowScope.() -> Unit = {},
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth()
            .then(if (aoSegurar != null) Modifier.combinedClickable(onClick = aoTocar, onLongClick = aoSegurar) else Modifier.clickable(onClick = aoTocar))
            .padding(horizontal = margem, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (inicio != null) { inicio(); Spacer(Modifier.width(16.dp)) }
        Column(Modifier.weight(1f)) {
            Text(titulo, fontSize = Texto.Item.sp.sp, color = cs.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!detalhe.isNullOrEmpty()) Text(detalhe, fontSize = Texto.Detalhe.sp.sp, color = cs.onSurfaceVariant,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        fim()
    }
}

/** Junta os campos do detalhe de um item com " · ", sem os vazios. */
fun detalhe(vararg campos: String?): String = campos.filterNot { it.isNullOrBlank() }.joinToString(" · ")

/** Linha com título, explicação e interruptor à direita, dentro de um [Cartao]. A linha inteira é tocável. */
@Composable
fun LinhaChave(titulo: String, apoio: String?, ligada: Boolean, modifier: Modifier = Modifier, aoMudar: (Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().toggleable(ligada, role = Role.Switch, onValueChange = aoMudar).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(titulo, color = cs.onBackground, fontSize = Texto.Item.sp.sp)
            if (apoio != null) Text(apoio, color = cs.onSurfaceVariant, fontSize = Texto.Detalhe.sp.sp)
        }
        Chave(ligada)
    }
}

/** Interruptor: trilha de 32 × 20 dp com a bolinha branca, na cor de destaque quando ligado. */
@Composable
fun Chave(ligada: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    // Cor do controle ativado do Tema (https://developer.samsung.com/one-ui/color/system.html)
    val destaque = LocalCorDeControle.current.takeOrElse { if (cs.escuro) lerp(cs.primary, cs.inversePrimary, 0.35f) else cs.primary }
    val trilha by animateColorAsState(if (ligada) destaque else cs.onSurface.copy(alpha = if (cs.escuro) 0.3f else 0.24f), basica(), label = "trilha")
    val x by animateDpAsState(if (ligada) 14.dp else 2.dp, basica(), label = "bolinha")
    Box(modifier.size(32.dp, 20.dp).background(trilha, CircleShape)) {
        Box(Modifier.offset { IntOffset(x.roundToPx(), 2.dp.roundToPx()) }.size(16.dp).background(Color.White, CircleShape))
    }
}

/** Escolha única dentro de um cartão, com botões de rádio. */
@Composable
fun <T> GrupoOpcoes(opcoes: List<Pair<T, String>>, escolhida: T, modifier: Modifier = Modifier, aoEscolher: (T) -> Unit) {
    Cartao(modifier) {
        Column(Modifier.padding(vertical = 6.dp)) {
            opcoes.forEachIndexed { i, (v, t) ->
                if (i > 0) Divisoria(56.dp)
                LinhaRadio(t, v == escolhida) { aoEscolher(v) }
            }
        }
    }
}

/** Uma opção com botão de rádio, para listas de escolha única dentro de cartões e folhas. */
@Composable
fun LinhaRadio(texto: String, escolhida: Boolean, apoio: String? = null, aoTocar: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().selectable(escolhida, role = Role.RadioButton, onClick = aoTocar).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(escolhida, null, colors = RadioButtonDefaults.colors(unselectedColor = cs.onSurfaceVariant))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(texto, fontSize = Texto.Item.sp.sp, color = cs.onBackground)
            if (apoio != null) Text(apoio, fontSize = Texto.Detalhe.sp.sp, color = cs.onSurfaceVariant)
        }
    }
}

/** Lista vazia: ícone grande em cinza, uma frase do que falta e, se houver, um botão para resolver. */
@Composable
fun Vazio(desenho: Desenho, texto: String, apoio: String? = null, modifier: Modifier = Modifier,
          botao: String? = null, aoTocar: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icone(desenho, cor = cs.onSurfaceVariant.copy(alpha = 0.7f), tamanho = 64.dp)
        Spacer(Modifier.height(16.dp))
        Text(texto, fontSize = Texto.Item.sp.sp, color = cs.onBackground, textAlign = TextAlign.Center)
        if (apoio != null) {
            Spacer(Modifier.height(6.dp))
            Text(apoio, fontSize = Texto.Grupo.sp.sp, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        if (botao != null && aoTocar != null) {
            Spacer(Modifier.height(20.dp))
            BotaoPilula(botao, aoTocar, principal = false)
        }
    }
}

/** Caixa de seleção redonda: contorno vazio ou círculo cheio na cor de destaque, com o visto. */
@Composable
fun Marca(marcada: Boolean, modifier: Modifier = Modifier, tamanho: Dp = 24.dp) {
    val cs = MaterialTheme.colorScheme
    val ligada = LocalCorDeControle.current.takeOrElse { cs.primary }
    val fundo by animateColorAsState(if (marcada) ligada else Color.Transparent, basica(Movimento.CURTA), label = "marca")
    Canvas(modifier.size(tamanho).semantics { contentDescription = if (marcada) "Selecionado" else "Não selecionado" }) {
        val r = size.minDimension / 2f
        if (marcada) {
            drawCircle(fundo, r)
            val k = size.minDimension / 24f
            val p = Path().apply { moveTo(7f * k, 12.5f * k); lineTo(10.5f * k, 16f * k); lineTo(17f * k, 8.5f * k) }
            drawPath(p, Color(Cores.textoSobre(ligada.toArgb().toLong() and 0xFFFFFFFFL)), style = Stroke(2.2f * k, cap = StrokeCap.Round, join = StrokeJoin.Miter))
        } else {
            drawCircle(cs.onSurfaceVariant, r - 1.dp.toPx(), style = Stroke(1.6.dp.toPx()))
        }
    }
}

/** Círculo "Tudo" do cabeçalho no modo de seleção, com o rótulo embaixo. */
@Composable
fun MarcarTudo(marcada: Boolean, aoTocar: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Checkbox, onClick = aoTocar).padding(horizontal = 10.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Marca(marcada, tamanho = 22.dp)
        Text("Tudo", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
