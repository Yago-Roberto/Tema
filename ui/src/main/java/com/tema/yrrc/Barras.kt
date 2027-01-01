// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tema.yrrc.valores.Cores
import com.tema.yrrc.valores.Medidas
import com.tema.yrrc.valores.Regras
import com.tema.yrrc.valores.Texto

/**
 * Uma aba da barra de baixo. [cheio] é o ícone da aba ativa; por padrão, as formas fechadas de [desenho] preenchidas
 * ([Desenho.cheio]). Um app pode passar o seu quando o preenchimento automático não serve (uma forma com furo).
 */
class ItemBarra(val desenho: Desenho, val rotulo: String, val cheio: Desenho = desenho.cheio())

/** Uma ação da barra de seleção. */
class Acao(val desenho: Desenho, val rotulo: String, val ativa: Boolean = true, val aoTocar: () -> Unit)

/**
 * Distância da barra de baixo até o pé da tela: 8 dp da borda com gestos, como na Galeria, ou 8 dp acima dos 3 botões.
 * Use dentro de um Box, junto com `align(Alignment.BottomCenter)`.
 */
@Composable
fun Modifier.noPe(): Modifier {
    val area = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return padding(bottom = Regras.distanciaDoPe(area.value).dp)
}

/** Altura que a lista reserva embaixo para não ficar escondida atrás da barra de baixo. */
@Composable
fun espacoDaBarra(): Dp {
    val area = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return (Regras.distanciaDoPe(area.value) + Regras.alturaBarra + 24f).dp
}

/** Largura das abas: 77 dp, ou o rótulo mais largo + 16 dp quando ele não cabe. Todas ficam iguais. */
@Composable
private fun larguraDasAbas(rotulos: List<String>): Dp {
    val medidor = rememberTextMeasurer()
    val dens = LocalDensity.current
    val estilo = TextStyle(fontSize = Texto.RotuloBarra.sp.sp, fontWeight = FontWeight(Texto.PESO_ROTULO_ATIVO))
    val maior = remember(rotulos, dens) {
        rotulos.maxOfOrNull { medidor.measure(it, estilo, maxLines = 1).size.width } ?: 0
    }
    return Regras.larguraAba(with(dens) { maior.toDp().value }).dp
}

/**
 * Barra de baixo das abas principais, no padrão da Galeria: pílula de vidro fosco de 60 dp, aba de 77 dp, indicador
 * de 85 × 45 dp em cinza neutro, rótulo de 11 sp, com a mesma folga de 7,5 dp entre o indicador e a borda em volta toda. Ativa em branco (preto no claro), com o ícone
 * cheio, as outras em cinza e de contorno; nunca na cor da paleta. Tocar troca a aba e só o indicador desliza. Até 5 abas (ideal 4). Some no modo de seleção.
 */
@Composable
fun BarraPilula(itens: List<ItemBarra>, escolhido: Int, aoTocar: (Int) -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val aba = larguraDasAbas(itens.map { it.rotulo })
    val x by animateFloatAsState(escolhido.toFloat(), spring(0.8f, Spring.StiffnessMediumLow), label = "indicador")
    val indicador = cs.onBackground.copy(alpha = Cores.ALFA_INDICADOR)
    Row(
        modifier.vidro(CircleShape)
            .padding(horizontal = Medidas.BARRA_FOLGA_LATERAL.dp, vertical = Medidas.BARRA_FOLGA_VERTICAL.dp)
            .drawBehind {
                // O indicador acompanha a largura da aba, com a mesma folga até a borda em cima, embaixo e nas pontas
                val l = Regras.larguraIndicador(aba.value).dp.toPx()
                val a = Medidas.INDICADOR_ALTURA.dp.toPx()
                val centro = aba.toPx() * (x + 0.5f)
                drawRoundRect(indicador, Offset(centro - l / 2, (size.height - a) / 2), Size(l, a), CornerRadius(a / 2))
            },
    ) {
        itens.forEachIndexed { i, item ->
            val sel = i == escolhido
            val cor = if (sel) cs.onBackground else cs.onBackground.copy(alpha = Cores.ALFA_ABA_INATIVA)
            ItemDaBarra(if (sel) item.cheio else item.desenho, item.rotulo, cor, sel,
                Modifier.width(aba).selectable(sel, role = Role.Tab, interactionSource = null, indication = null) { aoTocar(i) })
        }
    }
}

/**
 * Ícone com rótulo, das barras de abas e de ações. Também serve a um trilho de abas na lateral da tela, com
 * [destaque] no lugar do indicador que desliza.
 */
@Composable
fun ItemDaBarra(desenho: Desenho, rotulo: String, cor: Color, forte: Boolean, modifier: Modifier, destaque: Boolean = false) {
    Column(
        modifier.height(Medidas.BARRA_ITEM.dp)
            .then(if (destaque) Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.onBackground.copy(alpha = Cores.ALFA_INDICADOR)) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Icone(desenho, cor = cor)
        Spacer(Modifier.height(Medidas.ICONE_ATE_TEXTO.dp - 2.dp))
        Text(rotulo, Modifier.padding(horizontal = 6.dp), color = cor, autoSize = encolhe(Texto.RotuloBarra.sp),
            fontWeight = FontWeight(if (forte) Texto.PESO_ROTULO_ATIVO else Texto.RotuloBarra.peso),
            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, lineHeight = 13.sp)
    }
}

/**
 * Barra de ações do modo de seleção, no lugar da barra de abas e do mesmo tamanho dela, com ícone e texto. Até 5
 * ações; com mais, as 4 primeiras (ponha as mais usadas antes) e "Mais" no extremo direito, que abre as outras num
 * menu. O guia pede pelo menos 2 ações. Entra quando [visivel] (algum item marcado) e some quando nada está marcado.
 */
@Composable
fun BarraAcoes(acoes: List<Acao>, visivel: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val divisao = Regras.dividirAcoes(acoes.size)
    val aba = larguraDasAbas(acoes.map { it.rotulo } + (if (divisao.temMais) listOf("Mais") else emptyList()))
    var menu by remember { mutableStateOf(false) }
    AnimatedVisibility(visivel, modifier, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
        Row(
            Modifier.vidro(CircleShape)
                .padding(horizontal = Medidas.BARRA_FOLGA_LATERAL.dp, vertical = Medidas.BARRA_FOLGA_VERTICAL.dp),
        ) {
            acoes.take(divisao.visiveis).forEach { a ->
                val cor = if (a.ativa) cs.onBackground else cs.onBackground.copy(alpha = Cores.ALFA_DESLIGADO)
                ItemDaBarra(a.desenho, a.rotulo, cor, false,
                    Modifier.width(aba).clip(CircleShape).clickable(a.ativa, role = Role.Button, onClick = a.aoTocar))
            }
            if (divisao.temMais) Box {
                ItemDaBarra(Icones.TresPontos, "Mais", cs.onBackground, false,
                    Modifier.width(aba).clip(CircleShape).clickable(role = Role.Button) { menu = true })
                Menu(menu, { menu = false }) {
                    acoes.drop(divisao.visiveis).forEach { a ->
                        ItemMenu(a.rotulo, { menu = false; a.aoTocar() }, ativo = a.ativa)
                    }
                }
            }
        }
    }
}
