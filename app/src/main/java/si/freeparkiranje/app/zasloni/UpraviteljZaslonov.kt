package si.freeparkiranje.app.zasloni

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.compose.runtime.*

object UpraviteljZaslonov : Zaslon {

    var trenutniZaslon by mutableStateOf<Zaslon?>(null)
        private set
    fun nastaviZacetniZaslon(zaslon: Zaslon) {
        trenutniZaslon = zaslon
    }


    fun odpri(zaslon: Zaslon) {
        trenutniZaslon = zaslon
    }

    @Composable
    override fun Izris() {
        trenutniZaslon?.Izris()
    }
    override fun Naslov(): String {
        return trenutniZaslon?.Naslov() ?: ""
    }
}