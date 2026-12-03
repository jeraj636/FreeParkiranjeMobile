package si.freeparkiranje.app.zasloni.osnova

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import si.freeparkiranje.app.zasloni.Zaslon

@Composable
fun Zgoraj() {
    Text("neki")
}

@Composable
fun Spodaj() {
    Text("neki")
}

@Composable
fun Ogrodje(modifier: Modifier, vsebina: @Composable ()-> Unit, aliSemPrijavljen: Boolean) {

    Column(modifier = modifier.fillMaxWidth()) {
        if (aliSemPrijavljen)
            Row(modifier = Modifier.fillMaxWidth()) {
                Zgoraj()
            }
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            vsebina();
        }
        if (aliSemPrijavljen)
            Row(modifier = Modifier.fillMaxWidth()) {
                Spodaj()
            }
    }
}