package teste.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.tema.yrrc.AtrasDoVidro
import com.tema.yrrc.BarraPilula
import com.tema.yrrc.Icones
import com.tema.yrrc.ItemBarra
import com.tema.yrrc.Tema
import com.tema.yrrc.valores.Cores

class Principal : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        check(Cores.Fundo.escuro == 0xFF000000)
        setContent { Tema { AtrasDoVidro { BarraPilula(listOf(ItemBarra(Icones.Lista, "Lista"), ItemBarra(Icones.Grade, "Grade")), 0, {}) } } }
    }
}
