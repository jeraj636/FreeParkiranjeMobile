package si.freeparkiranje.app

import android.os.Bundle
import android.util.Log.e
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import si.freeparkiranje.app.logika.prijavniSistem.PrijavniSistem
import si.freeparkiranje.app.ui.theme.FreeParkiranjeTheme
import si.freeparkiranje.app.zasloni.UpraviteljZaslonov
import si.freeparkiranje.app.zasloni.osnova.Ogrodje
import si.freeparkiranje.app.zasloni.zasloniImplementacije.AdminZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.AvtiZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.ParkirisceZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.PogovorZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.PrijavaSTokenZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.PrijavaZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.RegistracijaZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.RezervacijaZaslon

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreeParkiranjeTheme {
                val context = LocalContext.current

                val prijavaSTokenZaslon = PrijavaSTokenZaslon()
                val parkirisceZaslon = ParkirisceZaslon()
                val adminZaslon = AdminZaslon()
                val avtiZaslon = AvtiZaslon()
                val pogovorZaslon = PogovorZaslon()
                val rezervacijaZaslon = RezervacijaZaslon()

                val registracijaZaslon = RegistracijaZaslon(parkirisceZaslon)
                val prijavaZaslon = PrijavaZaslon(registracijaZaslon, parkirisceZaslon, context)
                registracijaZaslon.prijavaZaslon = prijavaZaslon

                UpraviteljZaslonov.nastaviZacetniZaslon(prijavaSTokenZaslon);
                val coroutineScope = rememberCoroutineScope()
                LaunchedEffect(Unit) {
                    coroutineScope.launch(Dispatchers.IO) {
                        try {
                            if (PrijavniSistem.prijavaSToken(context) == true) {
                                UpraviteljZaslonov.odpri(parkirisceZaslon)
                            }else{
                                UpraviteljZaslonov.odpri(prijavaZaslon)
                            }
                        } catch (e: PrijavniSistem.NapakaPriPrijavi) {
                            UpraviteljZaslonov.odpri(prijavaZaslon)
                        }
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Ogrodje(
                        modifier = Modifier.padding(innerPadding),
                        vsebina = { UpraviteljZaslonov.Izris() },
                        aliSemPrijavljen = PrijavniSistem.aliSemPrijavljen() ?: false,
                        prijavaZaslon = prijavaZaslon,
                        con = context,
                        naslov = UpraviteljZaslonov.Naslov(),
                        parkirisceZaslon = parkirisceZaslon,
                        avtiZaslon =  avtiZaslon,
                        rezervacijaZaslon = rezervacijaZaslon,
                        pogovorZaslon = pogovorZaslon,
                        adminZaslon = adminZaslon
                    )
                }
            }
        }
    }
}


