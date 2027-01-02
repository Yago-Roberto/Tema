// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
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
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.size
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.ui.graphics.takeOrElse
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
import com.tema.yrrc.valores.Movimento
import com.tema.yrrc.valores.Regras
import com.tema.yrrc.valores.Texto

/**
 * Uma aba da barra de baixo: ícone de contorno com rótulo, e o ícone [cheio] quando escolhida, como nos apps da
 * Samsung. A página oficial pede só texto (https://developer.samsung.com/one-ui/comp/bottom-navigation.html), mas o
 * Yago preferiu o que os apps fazem.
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

/** Largura das abas: 82 dp, ou o rótulo mais largo + 16 dp quando ele não cabe. Todas ficam iguais. */
@Composable
private fun larguraDasAbas(rotulos: List<String>, tamanho: Float = Texto.RotuloBarra.sp): Dp {
    val medidor = rememberTextMeasurer()
    val dens = LocalDensity.current
    val estilo = TextStyle(fontSize = tamanho.sp, fontWeight = FontWeight(Texto.PESO_ROTULO_ATIVO))
    val maior = remember(rotulos, dens) {
        rotulos.maxOfOrNull { medidor.measure(it, estilo, maxLines = 1).size.width } ?: 0
    }
    return Regras.larguraAba(with(dens) { maior.toDp().value }).dp
}

/**
 * Barra de baixo das abas principais, menos de 4 e no máximo 5, trocadas por toque e nunca por deslize
 * (https://developer.samsung.com/one-ui/comp/bottom-navigation.html). Medidas e cores do Telefone da Samsung, a
 * referência escolhida pelo Yago: cada aba tem ícone e rótulo pequeno; a escolhida fica com o ícone cheio e o texto na
 * cor viva do app, e só ela tem a pílula atrás, na mesma cor a 15%; as outras ficam na cor do texto a 70%, sem fundo.
 * Vidro de 56 dp e pílula de 48 × 80 dp, a 4 dp da borda em volta toda. Some no modo de seleção. Em tela média ou maior,
 * use o [TrilhoDeAbas] no lugar.
 */
@Composable
fun BarraPilula(itens: List<ItemBarra>, escolhido: Int, aoTocar: (Int) -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val aba = larguraDasAbas(itens.map { it.rotulo })
    val x by animateFloatAsState(escolhido.toFloat(), basica(), label = "indicador")
    val indicador = corDaAba(true).copy(alpha = Cores.ALFA_INDICADOR_COR)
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
            ItemDaBarra(if (sel) item.cheio else item.desenho, item.rotulo, corDaAba(sel), sel,
                Modifier.width(aba).selectable(sel, role = Role.Tab, interactionSource = null, indication = null) { aoTocar(i) })
        }
    }
}

/**
 * As abas principais numa coluna na lateral, para tela média ou maior, que pede trilho de navegação no lugar da barra
 * de baixo (https://developer.samsung.com/one-ui/largescreen-and-foldable/intro.html). Ícone e rótulo, como a barra.
 */
@Composable
fun TrilhoDeAbas(itens: List<ItemBarra>, escolhido: Int, aoTocar: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
        itens.forEachIndexed { i, item ->
            val sel = i == escolhido
            ItemDaBarra(if (sel) item.cheio else item.desenho, item.rotulo, corDaAba(sel), sel,
                Modifier.fillMaxWidth().clip(CircleShape).then(if (sel) Modifier.background(corDaAba(true).copy(alpha = Cores.ALFA_INDICADOR_COR)) else Modifier)
                    .selectable(sel, role = Role.Tab) { aoTocar(i) })
        }
    }
}

/** Cor da aba: a viva do app na escolhida, com 4,5:1 sobre a pílula; a do texto a 70% nas outras. */
@Composable
private fun corDaAba(escolhida: Boolean): Color {
    val cs = MaterialTheme.colorScheme
    val viva = LocalCorDaAba.current.takeOrElse { LocalCorDoTitulo.current.takeOrElse { cs.primary } }
    val cor by animateColorAsState(if (escolhida) viva else cs.onBackground.copy(alpha = Cores.ALFA_ABA_INATIVA), basica(Movimento.CURTA), label = "aba")
    return cor
}

/**
 * Ícone com rótulo, da barra de ações: cada botão leva ícone e texto (https://developer.samsung.com/one-ui/comp/bottom-bar.html).
 * [destaque] põe o fundo cinza do indicador atrás do item.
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
            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, lineHeight = 12.sp)
    }
}

/**
 * Barra de ações do modo de seleção, no lugar da barra de abas e do mesmo tamanho dela, com ícone e texto. Até 5
 * ações; com mais, as 4 primeiras (ponha as mais usadas antes) e "Mais" no extremo direito, que abre as outras num
 * menu. Com uma ação só, a barra não aparece, porque a página não deixa (https://developer.samsung.com/one-ui/comp/bottom-bar.html):
 * ponha essa ação no topo. Entra quando [visivel] (algum item marcado) e some quando nada está marcado.
 */
@Composable
fun BarraAcoes(acoes: List<Acao>, visivel: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val divisao = Regras.dividirAcoes(acoes.size)
    val aba = larguraDasAbas(acoes.map { it.rotulo } + (if (divisao.temMais) listOf("Mais") else emptyList()))
    var menu by remember { mutableStateOf(false) }
    AnimatedVisibility(visivel && Regras.mostraBarraDeAcoes(acoes.size), modifier,
        enter = slideInVertically(basica(Movimento.LONGA)) { it } + fadeIn(linear()),
        exit = slideOutVertically(basica(Movimento.LONGA)) { it } + fadeOut(linear())) {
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

/**
 * Botão redondo de voltar ao topo, para listas longas: aparece depois de [aPartirDe] itens, centrado acima da barra de
 * baixo, e leva a lista ao começo. Vidro como o dos botões do topo e ícone de seta com traço, como no Telefone da
 * Samsung (referência do Yago); a página oficial não tem esse botão. Use dentro de um Box, com
 * `align(Alignment.BottomCenter)` e [acimaDaBarra].
 */
@Composable
fun BotaoVoltarAoTopo(estado: LazyListState, modifier: Modifier = Modifier, aPartirDe: Int = 8) {
    val cs = MaterialTheme.colorScheme
    val visivel by remember(estado, aPartirDe) { derivedStateOf { estado.canScrollBackward && Regras.mostraVoltarAoTopo(estado.firstVisibleItemIndex, aPartirDe) } }
    val escopo = rememberCoroutineScope()
    AnimatedVisibility(visivel, modifier,
        enter = fadeIn(basica(Movimento.CURTA)) + scaleIn(basica(Movimento.CURTA), initialScale = 0.8f),
        exit = fadeOut(basica(Movimento.CURTA)) + scaleOut(basica(Movimento.CURTA), targetScale = 0.8f)) {
        Box(
            Modifier.size(Medidas.BOTAO_TOPO.dp)
                .shadow(6.dp, CircleShape, clip = false, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.18f))
                .vidro(CircleShape, tom = cs.surfaceContainerLowest, opacidade = 0.82f),
            contentAlignment = Alignment.Center,
        ) { BotaoIcone(Icones.Topo, { escopo.launch { estado.animateScrollToItem(0) } }, tamanho = Medidas.BOTAO_TOPO.dp) }
    }
}

/** Distância do pé da tela até o botão de voltar ao topo, logo acima da barra de baixo. */
@Composable
fun Modifier.acimaDaBarra(): Modifier {
    val area = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return padding(bottom = Regras.acimaDaBarra(area.value).dp)
}
