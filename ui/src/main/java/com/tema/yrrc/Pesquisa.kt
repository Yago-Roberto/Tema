// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tema.yrrc.valores.Movimento
import com.tema.yrrc.valores.Medidas
import com.tema.yrrc.valores.Texto

/** Histórico de buscas de uma tela, guardado no aparelho. [nome] separa o histórico de cada tela. */
@Composable
fun rememberHistoricoBusca(nome: String): HistoricoEstado {
    val ctx = LocalContext.current
    return remember(nome) { HistoricoEstado(ctx.applicationContext, nome) }
}

/** O histórico que a tela observa. */
class HistoricoEstado internal constructor(ctx: Context, nome: String) {
    private val prefs = ctx.getSharedPreferences("tema_buscas", Context.MODE_PRIVATE)
    private val chave = nome
    var itens by mutableStateOf(HistoricoBusca.ler(prefs.getString(chave, null)))
        private set
    private val historico = HistoricoBusca(itens) { novos ->
        itens = novos
        prefs.edit().putString(chave, HistoricoBusca.escrever(novos)).apply()
    }

    fun adicionar(termo: String) = historico.adicionar(termo)
    fun remover(termo: String) = historico.remover(termo)
    fun limpar() = historico.limpar()
}

/**
 * Tela de pesquisa: voltar à esquerda e campo em pílula de 46 dp com a lupa de 20 dp e o X para limpar. Antes de
 * digitar, mostra as buscas recentes (cada uma com X, e "Limpar histórico" no fim) e as [sugestoes] do contexto.
 * Enquanto digita, mostra as palavras que completam o termo ([completar]) e os [resultados], que a tela monta com
 * [Busca.filtrar] para incluir itens relacionados. Abre com o teclado já aberto.
 */
@Composable
fun TelaPesquisa(
    texto: String,
    aoMudar: (String) -> Unit,
    aoVoltar: () -> Unit,
    historico: HistoricoEstado,
    modifier: Modifier = Modifier,
    dica: String = "Pesquisar",
    completar: (String) -> List<String> = { emptyList() },
    sugestoes: (LazyListScope.() -> Unit)? = null,
    resultados: LazyListScope.() -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val foco = remember { FocusRequester() }
    val teclado = LocalSoftwareKeyboardController.current
    val entrada = remember { MutableTransitionState(false).apply { targetState = true } }
    LaunchedEffect(Unit) { foco.requestFocus() }
    fun buscar(t: String) { aoMudar(t); historico.adicionar(t); teclado?.hide() }
    AnimatedVisibility(entrada, modifier, enter = fadeIn(linear(Movimento.MEDIA))) {
        Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().imePadding()) {
            Row(Modifier.fillMaxWidth().height(Medidas.BARRA_RECOLHIDA.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                BotaoIcone(Icones.Voltar, aoVoltar)
                Spacer(Modifier.width(4.dp))
                AnimatedVisibility(entrada, Modifier.weight(1f), enter = scaleIn(basica(), initialScale = 0.9f, transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0.5f)) + fadeIn(linear(Movimento.MEDIA))) {
                    CampoBusca(texto, aoMudar, dica, Modifier.focusRequester(foco), aoEnviar = { buscar(texto) })
                }
                Spacer(Modifier.width(6.dp))
            }
            val vazio = texto.isBlank()
            val completa = if (vazio) emptyList() else completar(texto)
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = 40.dp)) {
                if (vazio) {
                    if (historico.itens.isNotEmpty()) {
                        item { RotuloSecao("Pesquisas recentes") }
                        items(historico.itens, key = { "r:$it" }) { termo ->
                            LinhaSugestao(Icones.Relogio, termo, { buscar(termo) }) {
                                BotaoIcone(Icones.Fechar.chamado("Remover"), { historico.remover(termo) }, cor = cs.onSurfaceVariant, tamanho = 40.dp)
                            }
                        }
                        item {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                BotaoTexto("Limpar histórico", { historico.limpar() })
                            }
                        }
                    }
                    sugestoes?.invoke(this)
                } else {
                    items(completa, key = { "c:$it" }) { termo ->
                        LinhaSugestao(Icones.Lupa, termo, { buscar(termo) })
                    }
                    resultados()
                }
            }
        }
    }
}

/** Campo de pesquisa em pílula: 46 dp, canto inteiro, lupa de 20 dp em cinza e o X só quando há texto. */
@Composable
fun CampoBusca(texto: String, aoMudar: (String) -> Unit, dica: String, modifier: Modifier = Modifier, aoEnviar: () -> Unit = {}) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().height(Medidas.CAMPO_BUSCA.dp).clip(CircleShape).background(cs.surfaceContainerHigh).padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icone(Icones.Lupa, cor = cs.onSurfaceVariant, tamanho = Medidas.ICONE_PEQUENO.dp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (texto.isEmpty()) Text(dica, fontSize = Texto.Apoio.sp.sp, color = cs.onSurfaceVariant, maxLines = 1)
            BasicTextField(texto, aoMudar, modifier.fillMaxWidth().semantics { contentDescription = dica }, singleLine = true,
                textStyle = TextStyle(fontSize = Texto.Apoio.sp.sp, color = cs.onBackground, fontFamily = MaterialTheme.typography.bodyLarge.fontFamily),
                cursorBrush = SolidColor(cs.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { aoEnviar() }))
        }
        if (texto.isNotEmpty()) BotaoIcone(Icones.Fechar.chamado("Limpar"), { aoMudar("") }, cor = cs.onSurfaceVariant, tamanho = 38.dp)
        else Spacer(Modifier.width(10.dp))
    }
}

@Composable
private fun LinhaSugestao(desenho: Desenho, texto: String, aoTocar: () -> Unit, fim: @Composable () -> Unit = {}) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().clickable(onClick = aoTocar).padding(start = 24.dp, end = 12.dp).height(52.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icone(desenho, cor = cs.onSurfaceVariant, tamanho = Medidas.ICONE_PEQUENO.dp)
        Spacer(Modifier.width(18.dp))
        Text(texto, Modifier.weight(1f), fontSize = 17.sp, color = cs.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
        fim()
    }
}
