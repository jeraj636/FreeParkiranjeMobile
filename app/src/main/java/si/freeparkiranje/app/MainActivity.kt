package si.freeparkiranje.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import si.freeparkiranje.app.logika.prijavniSistem.PrijavniSistem
import si.freeparkiranje.app.ui.theme.FreeParkiranjeTheme
import si.freeparkiranje.app.zasloni.UpraviteljZaslonov
import si.freeparkiranje.app.zasloni.Zaslon
import si.freeparkiranje.app.zasloni.osnova.Ogrodje
import si.freeparkiranje.app.zasloni.zasloniImplementacije.ParkirisceZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.PrijavaSTokenZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.PrijavaZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.RegistracijaZaslon

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreeParkiranjeTheme {
                val context = LocalContext.current

                val registracijaZaslon = RegistracijaZaslon();
                val prijavaSTokenZaslon = PrijavaSTokenZaslon();
                val parkirisceZaslon = ParkirisceZaslon();
                val prijavaZaslon = PrijavaZaslon(registracijaZaslon,parkirisceZaslon,context);

                UpraviteljZaslonov.nastaviZacetniZaslon(prijavaZaslon);

                LaunchedEffect(Unit) {
                    try {
                        if (PrijavniSistem.prijavaSToken(context) == true) {
                            UpraviteljZaslonov.odpri(prijavaZaslon)
                        }
                    } catch (e: PrijavniSistem.NapakaPriPrijavi) {
                        UpraviteljZaslonov.odpri(prijavaZaslon)
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Ogrodje(
                        modifier = Modifier.padding(innerPadding),
                        vsebina = { UpraviteljZaslonov.Izris() },
                        aliSemPrijavljen = PrijavniSistem.aliSemPrijavljen() ?: false
                    )
                }
            }
        }
    }
}


