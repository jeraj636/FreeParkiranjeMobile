package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import si.freeparkiranje.app.zasloni.Zaslon

class AdminZaslon : Zaslon {
    @Composable
    override fun Izris(){
        Text("admin")
    }
    override fun Naslov(): String{return "Admin"}
}