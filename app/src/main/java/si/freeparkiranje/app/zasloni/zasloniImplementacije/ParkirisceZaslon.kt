package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import si.freeparkiranje.app.logika.jaz.Jaz
import si.freeparkiranje.app.zasloni.Zaslon

class ParkirisceZaslon : Zaslon {
    @Composable
    override fun Izris(){
        Text("Parkirisce")
    }
    override fun Naslov(): String{return "Parkirišče"}
}