package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import si.freeparkiranje.app.zasloni.Zaslon

class AvtiZaslon : Zaslon{

    @Composable
    override fun Izris(){
        Text("Avti")
    }
    override fun Naslov(): String{return "Avtomobili"}
}