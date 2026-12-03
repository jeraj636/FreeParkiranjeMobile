package si.freeparkiranje.app.zasloni

import androidx.compose.runtime.Composable

interface Zaslon {
    @Composable
    public fun Izris();

    public fun Naslov(): String;

}