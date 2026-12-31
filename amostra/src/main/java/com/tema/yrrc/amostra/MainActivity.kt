// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
package com.tema.yrrc.amostra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tema.yrrc.AtrasDoVidro
import com.tema.yrrc.Tema

class MainActivity : ComponentActivity() {
    /** Estado da amostra, à vista dos testes que tiram os prints. */
    val estado = Estado()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Tema { AtrasDoVidro { Amostra(estado) } } }
    }
}
