// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import android.content.Context
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tema.yrrc.valores.Movimento
import com.tema.yrrc.valores.Medidas
import com.tema.yrrc.valores.Regras
import com.tema.yrrc.valores.Texto

/** Um botão de ação da tela no cabeçalho, como o + de criar. */
class AcaoTopo(val desenho: Desenho, val aoTocar: () -> Unit, val nome: String = desenho.nome)

/** Alturas em pixels: barra de status, barra recolhida, cabeçalho inteiro e faixa que recolhe. */
class MedidasTopo(val topo: Float, val barra: Float, val total: Float) {
    val faixa get() = (total - topo - barra).coerceAtLeast(0f)
}

/**
 * O cabeçalho só abre quando a tela tem mais de 580 dp de altura e não é um celular deitado (02 Expandable app bar,
 * p. 19 e 28). Ocupa 39,67% da altura no celular e 18,78% no tablet. Numa tela dividida já nasce recolhido.
 */
@Composable
fun medidasTopo(): MedidasTopo {
    val dens = LocalDensity.current
    val janela = tamanhoJanela()
    val parte = LocalParte.current
    val topo = if (parte?.embaixo == true) 0.dp else WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val inteira = parte == null
    return remember(janela, topo, dens, inteira) {
        with(dens) {
            val hDp = janela.height / density
            val wDp = janela.width / density
            val expande = inteira && hDp >= Medidas.CABECALHO_ALTURA_MINIMA_TELA && (hDp > wDp || wDp >= 840f)
            val fracao = if (minOf(hDp, wDp) >= 600f) Medidas.CABECALHO_FRACAO_TABLET else Medidas.CABECALHO_FRACAO
            val t = topo.toPx(); val b = Medidas.BARRA_RECOLHIDA.dp.toPx()
            val total = if (expande) maxOf(janela.height * fracao, t + b) else t + b
            MedidasTopo(t, b, total)
        }
    }
}

/** De 0 (cabeçalho aberto) a 1 (recolhido), seguindo a rolagem da lista. */
@Composable
fun progressoTitulo(estado: LazyListState): State<Float> {
    val faixa = medidasTopo().faixa
    return remember(estado, faixa) {
        derivedStateOf {
            when {
                faixa <= 0f || estado.firstVisibleItemIndex > 0 -> 1f
                else -> (estado.firstVisibleItemScrollOffset / faixa).coerceIn(0f, 1f)
            }
        }
    }
}

/* ---------- estado lembrado ---------- */

/** Guarda, por tela, se a pessoa deixou o cabeçalho aberto ou recolhido. */
object EstadoDosCabecalhos {
    private const val ARQUIVO = "tema_cabecalhos"
    private fun prefs(ctx: Context) = ctx.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)
    fun recolhido(ctx: Context, tela: String): Boolean = prefs(ctx).getBoolean(tela, false)
    fun guardar(ctx: Context, tela: String, recolhido: Boolean) { prefs(ctx).edit().putBoolean(tela, recolhido).apply() }
}

/**
 * Estado da lista de uma tela com cabeçalho que recolhe. Ao reabrir a tela, o cabeçalho volta aberto ou recolhido,
 * como a pessoa deixou ([tela] é o nome que identifica a tela).
 */
@Composable
fun rememberListaComCabecalho(tela: String): LazyListState {
    val ctx = LocalContext.current
    val faixa = medidasTopo().faixa
    val estado = rememberSaveable(tela, saver = LazyListState.Saver) {
        LazyListState(0, if (faixa > 0f && EstadoDosCabecalhos.recolhido(ctx, tela)) faixa.toInt() else 0)
    }
    DisposableEffect(estado, tela, faixa) {
        onDispose {
            if (faixa > 0f) {
                val p = if (estado.firstVisibleItemIndex > 0) 1f else estado.firstVisibleItemScrollOffset / faixa
                EstadoDosCabecalhos.guardar(ctx, tela, Regras.cabecalhoRecolhido(p))
            }
        }
    }
    return estado
}

/* ---------- peças da lista ---------- */

/** Primeiro item da lista: reserva a altura do cabeçalho aberto. */
@Composable
fun CabecalhoTitulo() {
    val total = with(LocalDensity.current) { medidasTopo().total.toDp() }
    Spacer(Modifier.fillMaxWidth().height(total))
}

/** Último item da lista: completa a altura quando há poucos itens, para o cabeçalho sempre poder recolher. */
@Composable
fun EspacoRolagem(estado: LazyListState) {
    val faixa = medidasTopo().faixa
    val ultimo = remember { IntArray(1) }
    val falta by remember(estado, faixa) {
        derivedStateOf {
            val info = estado.layoutInfo
            val itens = info.visibleItemsInfo
            val total = info.totalItemsCount
            if (itens.isNotEmpty() && itens.first().index == 0 && itens.last().index >= total - 2) {
                val outros = itens.filter { it.index < total - 1 }.sumOf { it.size }
                ultimo[0] = (info.viewportSize.height + faixa.toInt() - outros -
                    info.beforeContentPadding - info.afterContentPadding).coerceAtLeast(0)
            }
            ultimo[0]
        }
    }
    val altura = with(LocalDensity.current) { falta.toDp() }
    Spacer(Modifier.fillMaxWidth().height(altura))
}

/** A One UI não põe fundo no cabeçalho: só apaga aos poucos o que passa atrás do título. */
@Composable
fun Modifier.sombraDoTopo(ate: Float = 0.72f, forca: Float = 0.96f): Modifier {
    val f = MaterialTheme.colorScheme.background
    return background(Brush.verticalGradient(0f to f, ate to f.copy(alpha = forca), 1f to f.copy(alpha = 0f)))
}

/* ---------- cabeçalho ---------- */

/**
 * Cabeçalho que recolhe. Aberto, mostra o título de 40 sp, forte e na cor de destaque do sistema, centralizado e a linha de apoio de 16 sp; ao rolar, o
 * título encolhe e desliza até a barra recolhida de 56 dp (19 sp, 24 dp da borda ou 66 dp com voltar). Soltar no meio
 * termina de abrir ou fechar.
 *
 * Botões: voltar à esquerda; à direita, no máximo 3 ícones soltos, nesta ordem: [acoes] da tela, a lupa ([aoBuscar])
 * e os três pontos por último ([menu] e [fimDoMenu], ver [BotaoMenu]). Ações que não cabem vão para o menu. Quando a
 * barra recolhe sobre a lista, a fila de botões ganha uma pílula de vidro. [extras] é para um botão que precisa de
 * algo próprio, como um menu de escolhas; ele entra antes das ações e conta no limite de 3, que fica com quem chama.
 *
 * Com o celular deitado, as telas principais (sem voltar) ficam sem título, só com os botões, como a Galeria.
 *
 * Use com [CabecalhoTitulo] como primeiro item e [EspacoRolagem] como último da mesma lista, e com
 * [rememberListaComCabecalho] para lembrar o estado.
 */
@Composable
fun BarraTopo(
    titulo: String, apoio: String?, estado: LazyListState, modifier: Modifier = Modifier,
    aoVoltar: (() -> Unit)? = null,
    inicio: (@Composable () -> Unit)? = null,
    acoes: List<AcaoTopo> = emptyList(),
    aoBuscar: (() -> Unit)? = null,
    menu: List<ItemDeMenu> = emptyList(),
    fimDoMenu: ItemDeMenu? = null,
    extras: (@Composable RowScope.() -> Unit)? = null,
    /** Título na cor viva da paleta, aberto e recolhido, como nos apps da Samsung; no modo de seleção fica na cor do texto. */
    tituloDestaque: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    val m = medidasTopo()
    // Na tela dividida, a parte sabe se mostra a seta, o X ou nada
    val parte = LocalParte.current
    val volta: Desenho? = when {
        aoVoltar == null -> null
        parte == null || parte.volta == Volta.Seta -> Icones.Voltar
        parte.volta == Volta.Fechar -> Icones.Fechar
        else -> null
    }
    val temMenu = menu.isNotEmpty() || fimDoMenu != null
    val cabem = Regras.acoesNoTopo(acoes.size, aoBuscar != null, temMenu)
    val noMenu = menu + acoes.drop(cabem).map { ItemDeMenu(it.nome, aoTocar = it.aoTocar) }
    val botoes = extras != null || cabem > 0 || aoBuscar != null || noMenu.isNotEmpty() || fimDoMenu != null
    // A barra que não abre tem lugar para a linha de apoio; a que recolhe ao rolar, não
    val fixa = m.faixa <= 0f && !apoio.isNullOrEmpty()
    val progresso = progressoTitulo(estado)
    val preso = aoVoltar != null
    val dens = LocalDensity.current
    // Celular deitado: as telas principais ficam só com os botões no topo, como a Galeria
    val janela = tamanhoJanela()
    val soBotoes = parte == null && inicio == null && with(dens) {
        Regras.soBotoesNoTopo(janela.width.toDp().value, janela.height.toDp().value, preso)
    }
    LaunchedEffect(estado, m.faixa) {
        val faixa = m.faixa
        if (faixa <= 0f) return@LaunchedEffect
        snapshotFlow { estado.isScrollInProgress }.collect { rolando ->
            if (rolando || estado.firstVisibleItemIndex != 0) return@collect
            val o = estado.firstVisibleItemScrollOffset.toFloat()
            if (o <= 0f || o >= faixa) return@collect
            // Termina de abrir ou fechar na curva básica (https://developer.samsung.com/one-ui/motion/basic.html)
            if (o < faixa / 2) estado.animateScrollBy(-o, basica(Movimento.LONGA))
            else if (estado.canScrollForward) estado.animateScrollBy(faixa - o, basica(Movimento.LONGA))
        }
    }
    // Sem cabeçalho que abre, a sombra e a pílula aparecem quando algo passa atrás da barra
    fun Modifier.aparece(de: Float, ate: Float) = graphicsLayer {
        alpha = if (m.faixa > 0f) ((progresso.value - de) / (ate - de)).coerceIn(0f, 1f)
        else if (estado.firstVisibleItemIndex > 0) 1f else (estado.firstVisibleItemScrollOffset / 24.dp.toPx()).coerceIn(0f, 1f)
    }
    val alturaBarraDp = with(dens) { (m.topo + m.barra).toDp() + 20.dp }
    val alturaTotalDp = with(dens) { m.total.toDp() }
    Layout(
        content = {
            Box(Modifier.fillMaxWidth().height(alturaBarraDp).aparece(0f, 1f).sombraDoTopo())
            Box {
                if (volta != null && aoVoltar != null) BotaoIcone(volta, aoVoltar) else inicio?.invoke()
            }
            Box(contentAlignment = Alignment.Center) {
                if (botoes) {
                    Box(
                        Modifier.matchParentSize().aparece(0.5f, 0.95f)
                            .shadow(6.dp, CircleShape, clip = false, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.18f))
                            .vidro(CircleShape, tom = cs.surfaceContainerLowest, opacidade = 0.82f)
                    )
                    // Com um botão só, a pílula de vidro vira um círculo do tamanho dele; com mais, ganha folga nas pontas
                    // Pílula de 48 dp de altura, com 36 dp por botão, como no Telefone; um botão só vira círculo de 48 dp
                    val quantos = cabem + (if (aoBuscar != null) 1 else 0) + (if (noMenu.isNotEmpty() || fimDoMenu != null) 1 else 0)
                    val medida = if (quantos <= 1 && extras == null) DpSize(Medidas.BOTAO_TOPO_ALTURA.dp, Medidas.BOTAO_TOPO_ALTURA.dp)
                        else DpSize(Medidas.BOTAO_TOPO_LARGURA.dp, Medidas.BOTAO_TOPO_ALTURA.dp)
                    CompositionLocalProvider(LocalBotaoDoTopo provides medida) {
                        Row(Modifier.layout { medidaRow, limites ->
                            val p = medidaRow.measure(limites)
                            val folga = if (p.width > p.height * 1.3f) 6.dp.roundToPx() else 0
                            layout(p.width + 2 * folga, p.height) { p.placeRelative(folga, 0) }
                        }, verticalAlignment = Alignment.CenterVertically) {
                            extras?.invoke(this)
                            acoes.take(cabem).forEach { BotaoIcone(it.desenho, it.aoTocar, nome = it.nome) }
                            if (aoBuscar != null) BotaoIcone(Icones.Lupa, aoBuscar)
                            if (noMenu.isNotEmpty() || fimDoMenu != null) BotaoMenu(noMenu, fimDoMenu)
                        }
                    }
                }
            }
            // O título fica no mesmo tom aberto e recolhido, como nos apps da Samsung
            val corTitulo = if (tituloDestaque) LocalCorDoTitulo.current.takeOrElse { cs.onBackground } else cs.onBackground
            Text(titulo, fontSize = Texto.TituloGrande.sp.sp, fontWeight = FontWeight(Texto.TituloGrande.peso),
                color = corTitulo,
                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 46.sp,
                autoSize = encolhe(Texto.TituloGrande.sp).takeIf { titulo.length > 14 })
            Text(apoio ?: "", fontSize = Texto.Apoio.sp.sp, color = cs.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2)
            androidx.compose.foundation.layout.Column {
                Text(titulo, fontSize = Texto.TituloBarra.sp.sp, color = corTitulo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (fixa) Text(apoio ?: "", fontSize = Texto.Detalhe.sp.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        modifier = modifier.fillMaxWidth().height(alturaTotalDp),
    ) { ms, c ->
        val w = c.maxWidth
        val margem = Medidas.TEXTO_BORDA.dp.roundToPx()
        val folga = Medidas.BARRA_TOPO_FOLGA.dp.roundToPx()
        val temEsquerda = volta != null || inicio != null
        val xPequeno = (if (temEsquerda) Medidas.TITULO_X_COM_VOLTAR else Medidas.TITULO_X).dp.toPx()
        val fundo = ms[0].measure(Constraints.fixedWidth(w))
        val esquerda = ms[1].measure(Constraints())
        val direita = ms[2].measure(Constraints())
        val grande = ms[3].measure(Constraints(maxWidth = (w - 2 * margem).coerceAtLeast(0)))
        val sub = ms[4].measure(Constraints(maxWidth = (w - 2 * margem).coerceAtLeast(0)))
        val pequeno = ms[5].measure(Constraints(maxWidth = (w - xPequeno.toInt() - direita.width - folga - 8.dp.roundToPx()).coerceAtLeast(0)))
        layout(w, m.total.toInt()) {
            val p = progresso.value
            val f = p * p * (3f - 2f * p)
            fun faixaAlfa(de: Float, ate: Float) = ((f - de) / (ate - de)).coerceIn(0f, 1f)
            fundo.place(0, 0)
            // Botões: presos no alto nas telas de dentro; nas principais, sobem junto com a lista, do pé da área
            // aberta até a barra recolhida
            val yLinha = if (preso) m.topo else m.topo + m.faixa * (1f - p)
            val meio = m.barra / 2f
            esquerda.place(folga, (yLinha + meio - esquerda.height / 2f).toInt())
            direita.place(w - direita.width - folga, (yLinha + meio - direita.height / 2f).toInt())
            // Título grande centralizado na área aberta, com a linha de apoio embaixo
            val vao = if (apoio.isNullOrEmpty()) 0 else 8.dp.roundToPx()
            val bloco = grande.height + vao + (if (apoio.isNullOrEmpty()) 0 else sub.height)
            val xG = (w - grande.width) / 2f
            val yG = m.topo + (m.faixa + (if (preso) m.barra else 0f) - bloco) / 2f
            val escalaFinal = Texto.TituloBarra.sp / Texto.TituloGrande.sp
            val escala = 1f + (escalaFinal - 1f) * f
            val yFinal = m.topo + (m.barra - pequeno.height) / 2f
            val x = xG + (xPequeno - xG) * f
            val y = yG + (yFinal - yG) * f
            if (soBotoes) return@layout
            grande.placeWithLayer(x.toInt(), y.toInt()) {
                scaleX = escala; scaleY = escala; transformOrigin = TransformOrigin(0f, 0f)
                alpha = 1f - faixaAlfa(0.55f, 0.9f)
            }
            if (!apoio.isNullOrEmpty()) sub.placeWithLayer(((w - sub.width) / 2f).toInt(), (y + grande.height * escala + vao).toInt()) {
                alpha = (1f - p * 2f).coerceIn(0f, 1f)
            }
            val escalaPequeno = escala / escalaFinal
            pequeno.placeWithLayer(x.toInt(), y.toInt()) {
                scaleX = escalaPequeno; scaleY = escalaPequeno; transformOrigin = TransformOrigin(0f, 0f)
                alpha = faixaAlfa(0.55f, 0.9f)
            }
        }
    }
}

/** Cabeçalho do modo de seleção: "3 selecionados" com o círculo "Tudo" à esquerda. */
@Composable
fun TopoSelecao(marcados: Int, todos: Boolean, aoMarcarTudo: () -> Unit, estado: LazyListState, apoio: String? = null) =
    BarraTopo(Regras.tituloSelecao(marcados), apoio, estado, inicio = { MarcarTudo(todos, aoMarcarTudo) }, tituloDestaque = false)

/**
 * Linha de botões de 44 dp no topo, para as telas sem cabeçalho grande, em que a tela inteira é a ferramenta
 * (Calculadora, Câmera).
 */
@Composable
fun LinhaDeBotoes(modifier: Modifier = Modifier, inicio: @Composable RowScope.() -> Unit = {}, fim: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth().statusBarsPadding().height(Medidas.LINHA_BOTOES.dp).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        inicio()
        Spacer(Modifier.weight(1f))
        fim()
    }
}
