package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import si.freeparkiranje.app.zasloni.Zaslon

class RezervacijaZaslon: Zaslon {
    @Composable
    override fun Izris(){
        Text("rezervacije")
    }
    override fun Naslov(): String{return "Rezervacije"}
}