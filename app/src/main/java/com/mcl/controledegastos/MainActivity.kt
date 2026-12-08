package com.mcl.controledegastos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mcl.controledegastos.ui.navegacao.Navegacao
import com.mcl.controledegastos.ui.tema.ControleDeGastosTema

/** Única Activity do app. Tudo que aparece na tela é Compose. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ControleDeGastosTema {
                Navegacao()
            }
        }
    }
}
