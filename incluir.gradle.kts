// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
//
// Inclui as duas partes do tema num app. No settings.gradle.kts do app, com o submódulo na pasta "tema":
//
//     apply(from = "tema/incluir.gradle.kts")
//
// e, no build.gradle.kts do app: implementation(project(":tema-ui")), ou só project(":tema-valores")
// para quem não usa Compose. Outra pasta: -Ptema.pasta=caminho, ou tema.pasta=caminho no gradle.properties.
// O build.gradle.kts da raiz do app precisa declarar o plugin com.android.library (apply false).

val pastaTema: File = providers.gradleProperty("tema.pasta").orNull?.let { File(settingsDir, it) }
    ?: if (File(settingsDir, "valores/build.gradle.kts").exists() && File(settingsDir, "incluir.gradle.kts").exists()) settingsDir
    else File(settingsDir, "tema")

include(":tema-valores")
project(":tema-valores").projectDir = File(pastaTema, "valores")
include(":tema-ui")
project(":tema-ui").projectDir = File(pastaTema, "ui")
