// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc

import android.content.Context
import android.graphics.Typeface
import android.view.ContextThemeWrapper
import android.widget.TextView
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.tema.yrrc.valores.Cores
import com.tema.yrrc.valores.Texto

/**
 * Tema comum: a paleta dinâmica do aparelho para a cor de destaque e os tons fixos do guia para fundo, cartões e
 * texto. Claro e escuro seguem o sistema, sem opção no app.
 */
@Composable
fun Tema(escuro: Boolean = isSystemInDarkTheme(), conteudo: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val esquema = remember(ctx, escuro) { esquemaDoGuia(if (escuro) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx), escuro) }
    // Trocar a fonte nas configurações recria a tela, então basta ler uma vez por configuração
    val config = LocalConfiguration.current
    val letras = remember(ctx, config) { tipografia(familiaDoSistema(ctx)) }
    val titulo = remember(ctx, config, escuro) { destaqueDoSistema(ctx) } ?: esquema.primary
    MaterialTheme(colorScheme = esquema, typography = letras) {
        CompositionLocalProvider(LocalCorDoTitulo provides titulo) { ProvideTextStyle(textoPadrao(letras), conteudo) }
    }
}

/**
 * Cor do título grande do cabeçalho: a cor de destaque do tema do aparelho, a mesma das Configurações da One UI (mais
 * viva que o primary do Material). Fora de um [Tema], a cor do texto.
 */
val LocalCorDoTitulo = staticCompositionLocalOf { Color.Unspecified }

/** A cor de destaque do tema do fabricante (colorAccent do DeviceDefault), ou nulo se o aparelho não tiver. */
private fun destaqueDoSistema(ctx: Context): Color? = runCatching {
    val tema = ContextThemeWrapper(ctx, android.R.style.Theme_DeviceDefault_DayNight)
    val a = tema.obtainStyledAttributes(intArrayOf(android.R.attr.colorAccent))
    try { if (a.hasValue(0)) Color(a.getColor(0, 0)) else null } finally { a.recycle() }
}.getOrNull()

/** A paleta do aparelho com os tons neutros do guia por cima. */
fun esquemaDoGuia(base: ColorScheme, escuro: Boolean): ColorScheme {
    fun c(p: Cores.Par) = Color(p.de(escuro))
    return base.copy(
        background = c(Cores.Fundo),
        surface = c(Cores.Fundo),
        onBackground = c(Cores.Texto),
        onSurface = c(Cores.Texto),
        onSurfaceVariant = c(Cores.Apoio),
        surfaceContainerLowest = c(Cores.SuperficieMinima),
        surfaceContainerLow = c(Cores.SuperficieBaixa),
        surfaceContainer = c(Cores.Cartao),
        surfaceContainerHigh = c(Cores.Pilula),
        surfaceContainerHighest = c(Cores.SuperficieMaxima),
    )
}

/** O tema atual é o escuro. */
val ColorScheme.escuro: Boolean get() = background.luminance() < 0.5f

/** Cor de um papel fixo do guia no modo atual. */
@Composable
@ReadOnlyComposable
fun cor(papel: Cores.Par): Color = Color(papel.de(MaterialTheme.colorScheme.escuro))

/** Tamanho e peso de um estilo do guia. A cor fica com quem desenha. */
fun Texto.Estilo.estilo(): TextStyle = TextStyle(fontSize = sp.sp, fontWeight = FontWeight(peso))

/* ---------- fonte do sistema ---------- */

/**
 * Fonte da interface do aparelho. O Compose usa Roboto por conta própria; aqui a fonte vem do tema do fabricante,
 * que é o que os apps do sistema seguem. Na One UI, "sec" é o nome da família One UI Sans.
 */
private fun fonteDoSistema(ctx: Context): Typeface {
    val doTema = runCatching {
        TextView(ContextThemeWrapper(ctx, android.R.style.Theme_DeviceDefault_DayNight)).typeface
    }.getOrNull()
    if (doTema != null && doTema != Typeface.DEFAULT) return doTema
    // Família que não existe no aparelho volta como a fonte padrão
    return Typeface.create("sec", Typeface.NORMAL) ?: Typeface.DEFAULT
}

private class CarregaFonte(private val base: Typeface) : AndroidFont.TypefaceLoader {
    override fun loadBlocking(context: Context, font: AndroidFont): Typeface =
        Typeface.create(base, font.weight.weight, font.style == FontStyle.Italic)

    override suspend fun awaitLoad(context: Context, font: AndroidFont): Typeface = loadBlocking(context, font)
}

private class FonteSistema(override val weight: FontWeight, override val style: FontStyle, carrega: CarregaFonte) :
    AndroidFont(FontLoadingStrategy.Blocking, carrega, FontVariation.Settings())

/** Família com todos os pesos, para o título fino e os rótulos em negrito saírem na mesma fonte. */
fun familiaDoSistema(ctx: Context): FontFamily {
    val carrega = CarregaFonte(fonteDoSistema(ctx))
    return FontFamily((100..900 step 100).flatMap { p ->
        listOf(FontStyle.Normal, FontStyle.Italic).map { FonteSistema(FontWeight(p), it, carrega) }
    })
}

/** Estilos do Material com a fonte do sistema e sem o espaço extra entre letras, que a One UI não usa. */
fun tipografia(f: FontFamily): Typography {
    fun TextStyle.s() = copy(fontFamily = f, letterSpacing = 0.sp)
    return Typography().run {
        copy(
            displayLarge = displayLarge.s(), displayMedium = displayMedium.s(), displaySmall = displaySmall.s(),
            headlineLarge = headlineLarge.s(), headlineMedium = headlineMedium.s(), headlineSmall = headlineSmall.s(),
            titleLarge = titleLarge.s(), titleMedium = titleMedium.s(), titleSmall = titleSmall.s(),
            bodyLarge = bodyLarge.s(), bodyMedium = bodyMedium.s(), bodySmall = bodySmall.s(),
            labelLarge = labelLarge.s(), labelMedium = labelMedium.s(), labelSmall = labelSmall.s(),
        )
    }
}

/**
 * Estilo de todo Text sem estilo próprio, com a linha em proporção à letra. A linha fixa de 24 sp do bodyLarge
 * sobrava nas letras pequenas e desalinhava ícone e rótulo nas barras.
 */
fun textoPadrao(t: Typography): TextStyle = t.bodyLarge.copy(
    lineHeight = Texto.ALTURA_LINHA.em,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)
