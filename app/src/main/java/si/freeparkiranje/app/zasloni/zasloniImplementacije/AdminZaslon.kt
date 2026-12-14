package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.freeparkiranje.app.logika.api.api.ApiOdjemalec
import si.freeparkiranje.app.logika.api.modeli.rezervacija.RezervacijaIdRequest
import si.freeparkiranje.app.logika.api.modeli.rezervacija.RezervacijePrihodnjeResponse.Rezervacija
import si.freeparkiranje.app.zasloni.Zaslon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminZaslon : Zaslon {

    private val sl = Locale.forLanguageTag("sl")
    private val izStreznika = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    private val zaDatum = SimpleDateFormat("EEEE, d. M.", sl)
    private val zaUro = SimpleDateFormat("HH:mm", sl)

    // "2026-12-06 08:00:00" -> čas v milisekundah
    private fun cas(besedilo: String?): Long =
        try { izStreznika.parse(besedilo ?: "")?.time ?: 0L } catch (e: Exception) { 0L }

    @Composable
    override fun Izris() {
        var rezervacije by remember { mutableStateOf<List<Rezervacija>>(emptyList()) }
        var nalagam by remember { mutableStateOf(true) }
        var napaka by remember { mutableStateOf<String?>(null) }
        var uspeh by remember { mutableStateOf<String?>(null) }
        var preklicujem by remember { mutableStateOf<Rezervacija?>(null) }
        val scope = rememberCoroutineScope()

        // Naloži prihodnje rezervacije s strežnika.
        fun nalozi() {
            scope.launch {
                nalagam = true
                try {
                    val odg = withContext(Dispatchers.IO) {
                        ApiOdjemalec.getApi().adminRezervacije(RezervacijaIdRequest()).execute().body()
                    }
                    if (odg?.ok() == true) {
                        val zdaj = System.currentTimeMillis()
                        // Pokažemo samo tiste, ki se še niso končale, urejene po začetku.
                        rezervacije = odg.rezervacije
                            .filter { cas(it.kon) > zdaj }
                            .sortedBy { cas(it.zac) }
                    } else {
                        napaka = odg?.message ?: "Napaka na strežniku"
                    }
                } catch (e: Exception) {
                    napaka = "Ni povezave s strežnikom"
                } finally {
                    nalagam = false
                }
            }
        }

        // Prekliče izbrano rezervacijo.
        fun preklici(r: Rezervacija) {
            scope.launch {
                nalagam = true
                napaka = null
                try {
                    val odg = withContext(Dispatchers.IO) {
                        ApiOdjemalec.getApi().preklicRezervacijeA(RezervacijaIdRequest(r.id)).execute().body()
                    }
                    if (odg?.ok() == true) uspeh = "Rezervacija mesta ${r.parkingID} je preklicana."
                    else napaka = odg?.message ?: "Preklic ni uspel"
                } catch (e: Exception) {
                    napaka = "Ni povezave s strežnikom"
                } finally {
                    preklicujem = null
                    nalagam = false
                }
                nalozi()
            }
        }

        LaunchedEffect(Unit) { nalozi() }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            uspeh?.let {
                Text(it, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
            }
            napaka?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            if (nalagam) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
            }
            if (!nalagam && rezervacije.isEmpty()) {
                Text("Ni prihodnjih rezervacij.")
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rezervacije, key = { it.id }) { r ->
                    val zacetek = cas(r.zac)
                    val konec = cas(r.kon)
                    val vTeku = System.currentTimeMillis() in zacetek until konec

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Mesto ${r.parkingID}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(zaDatum.format(Date(zacetek)))
                                Text("${zaUro.format(Date(zacetek))} – ${zaUro.format(Date(konec))}")
                                Text(
                                    "Avto: ${r.registrska}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (vTeku) {
                                Text("V teku", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                            } else {
                                TextButton(
                                    enabled = !nalagam,
                                    onClick = { uspeh = null; preklicujem = r }
                                ) { Text("Prekliči") }
                            }
                        }
                    }
                }
            }
        }

        // Potrditev preklica.
        preklicujem?.let { r ->
            AlertDialog(
                onDismissRequest = { preklicujem = null },
                title = { Text("Prekliči rezervacijo?") },
                text = {
                    Text("Mesto ${r.parkingID}, ${zaDatum.format(Date(cas(r.zac)))} " +
                            "${zaUro.format(Date(cas(r.zac)))} – ${zaUro.format(Date(cas(r.kon)))}")
                },
                confirmButton = {
                    TextButton(onClick = { preklici(r) }) { Text("Prekliči rezervacijo") }
                },
                dismissButton = {
                    TextButton(onClick = { preklicujem = null }) { Text("Nazaj") }
                }
            )
        }
    }

    override fun Naslov(): String = "Rezervacije"
}