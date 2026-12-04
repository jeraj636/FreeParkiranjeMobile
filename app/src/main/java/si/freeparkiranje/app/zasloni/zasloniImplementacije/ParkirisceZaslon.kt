package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.freeparkiranje.app.logika.api.api.ApiOdjemalec
import si.freeparkiranje.app.logika.api.modeli.parkirplaci.Mesto
import si.freeparkiranje.app.logika.api.modeli.prostost.ProstostRequest
import si.freeparkiranje.app.logika.api.modeli.rezervacija.RezervacijaRequest
import si.freeparkiranje.app.logika.jaz.Jaz
import si.freeparkiranje.app.zasloni.Zaslon
import si.freeparkiranje.app.zasloni.osnova.LegendaZemljevida
import si.freeparkiranje.app.zasloni.osnova.Zemljevid
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ParkirisceZaslon : Zaslon {

    // Oblika časa, ki jo pričakuje strežnik.
    private val zaStreznik = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    private val zaPrikaz = SimpleDateFormat("d. M. 'ob' HH:mm", Locale.forLanguageTag("sl"))
    private val samoUra = SimpleDateFormat("HH:mm", Locale.forLanguageTag("sl"))

    // Navaden uporabnik lahko rezervira 3 ure vnaprej, VIP (in admin) 6 ur.
    private fun jeVip(): Boolean = Jaz.getRole() == "v" || Jaz.getRole() == "a"
    private fun maxUrVnaprej(): Int = if (jeVip()) 6 else 3

    // Zaokroži čas navzgor na naslednjih 5 minut.
    private fun zaokrozi(t: Long): Long {
        val p = 5 * 60_000L
        return ((t + p - 1) / p) * p
    }

    // Prvi trenutek po "poCasu", ki ima izbrano uro in minuto (danes ali jutri).
    private fun naslednji(ura: Int, minuta: Int, poCasu: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = poCasu
        c.set(Calendar.HOUR_OF_DAY, ura)
        c.set(Calendar.MINUTE, minuta)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        if (c.timeInMillis <= poCasu) c.add(Calendar.DAY_OF_MONTH, 1)
        return c.timeInMillis
    }

    // Preveri pravila. Vrne opis napake ali null, če je vse v redu.
    private fun preveri(prihod: Long, odhod: Long): String? {
        val zdaj = System.currentTimeMillis()
        val max = maxUrVnaprej()
        return when {
            prihod < zdaj - 5 * 60_000L -> "Čas prihoda je že mimo."
            prihod - zdaj > max * 3_600_000L ->
                if (jeVip()) "Rezerviraš lahko največ $max ur vnaprej."
                else "Rezerviraš lahko največ 3 ure vnaprej. VIP uporabniki lahko do 6 ur."
            odhod <= prihod -> "Odhod mora biti po prihodu."
            else -> null
        }
    }

    // Sporočila s strežnika prevede v razumljivo slovenščino.
    private fun prevedi(info: String?): String = when (info) {
        "this is a duplicate" -> "To mesto je v tem času že zasedeno."
        "Invalid car or unauthorized action." -> "Izbrani avto ni tvoj."
        "seja potekla" -> "Seja je potekla, prijavi se znova."
        "Placljivo parkirisce je samo za VIP uporabnike" -> "Plačljivo parkirišče je samo za VIP uporabnike."
        "Rezerviras lahko najvec 3 ure vnaprej" -> "Rezerviraš lahko največ 3 ure vnaprej."
        "VIP lahko rezervira najvec 6 ur vnaprej" -> "VIP lahko rezervira največ 6 ur vnaprej."
        null -> "Napaka na strežniku"
        else -> info
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Izris() {
        val zacetni = remember { zaokrozi(System.currentTimeMillis()) }
        var prihod by remember { mutableLongStateOf(zacetni) }
        var odhod by remember { mutableLongStateOf(zacetni + 2 * 3_600_000L) }
        var urejam by remember { mutableStateOf<String?>(null) }      // "prihod" ali "odhod"
        var vsaMesta by remember { mutableStateOf<List<Mesto>>(emptyList()) }
        var prosta by remember { mutableStateOf<Set<Int>?>(null) }
        var izbranoMesto by remember { mutableStateOf<Mesto?>(null) }
        var napaka by remember { mutableStateOf<String?>(null) }
        var uspeh by remember { mutableStateOf<String?>(null) }
        var nalagam by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        // Vpraša strežnik, katera mesta so prosta v izbranem času.
        fun poisci() {
            val n = preveri(prihod, odhod)
            if (n != null) {
                napaka = n
                prosta = emptySet()
                return
            }
            scope.launch {
                nalagam = true
                napaka = null
                try {
                    val odg = withContext(Dispatchers.IO) {
                        ApiOdjemalec.getApi().prostost(
                            ProstostRequest(zaStreznik.format(Date(prihod)), zaStreznik.format(Date(odhod)))
                        ).execute().body()
                    }
                    if (odg?.ok() == true) prosta = odg.parkirplaci.toSet()
                    else napaka = prevedi(odg?.message)
                } catch (e: Exception) {
                    napaka = "Ni povezave s strežnikom"
                } finally {
                    nalagam = false
                }
            }
        }

        // Pošlje rezervacijo na strežnik.
        fun rezerviraj(mesto: Mesto, registrska: String) {
            scope.launch {
                nalagam = true
                napaka = null
                try {
                    val odg = withContext(Dispatchers.IO) {
                        ApiOdjemalec.getApi().rezervacija(
                            "dodaj",
                            RezervacijaRequest(registrska, zaStreznik.format(Date(prihod)), zaStreznik.format(Date(odhod)), mesto.id)
                        ).execute().body()
                    }
                    if (odg?.ok() == true) {
                        uspeh = "Mesto ${mesto.id} je rezervirano za $registrska, ${zaPrikaz.format(Date(prihod))} – ${samoUra.format(Date(odhod))}."
                    } else {
                        napaka = prevedi(odg?.message)
                    }
                } catch (e: Exception) {
                    napaka = "Ni povezave s strežnikom"
                } finally {
                    nalagam = false
                    izbranoMesto = null
                }
                poisci()
            }
        }

        // Ob odprtju zaslona naloži vsa mesta (položaje) enkrat.
        LaunchedEffect(Unit) {
            try {
                val odg = withContext(Dispatchers.IO) {
                    ApiOdjemalec.getApi().parkirplaci().execute().body()
                }
                if (odg?.ok() == true) vsaMesta = odg.parkirplaci
                else napaka = prevedi(odg?.message)
            } catch (e: Exception) {
                napaka = "Ni povezave s strežnikom"
            }
        }

        // Ob odprtju in ob vsaki spremembi časa poišče prosta mesta.
        LaunchedEffect(prihod, odhod) {
            withContext(Dispatchers.IO) { Jaz.init() }
            poisci()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // --- Izbira časa ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Kdaj prideš?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { urejam = "prihod" }, modifier = Modifier.weight(1f)) {
                            Text("Prihod ${samoUra.format(Date(prihod))}")
                        }
                        OutlinedButton(onClick = { urejam = "odhod" }, modifier = Modifier.weight(1f)) {
                            Text("Odhod ${samoUra.format(Date(odhod))}")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("${zaPrikaz.format(Date(prihod))} – ${zaPrikaz.format(Date(odhod))}")
                    Text(
                        if (jeVip()) "VIP: rezerviraš lahko do 6 ur vnaprej, tudi na plačljivem parkirišču."
                        else "Rezerviraš lahko do 3 ure vnaprej, samo brezplačna mesta. VIP: do 6 ur in plačljivo parkirišče.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            // --- Sporočila ---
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

            // --- Zemljevid ---
            val prostaMesta = prosta ?: emptySet()
            Text(
                "Prosta mesta: ${prostaMesta.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text("Tapni prosto mesto, da ga rezerviraš.", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            LegendaZemljevida()
            Spacer(Modifier.height(8.dp))

            Zemljevid(
                mesta = vsaMesta,
                prosta = prostaMesta,
                izbrano = izbranoMesto?.id,
                onKlik = { m ->
                    uspeh = null
                    if (m.jePlacljivo() && !jeVip()) {
                        napaka = "Mesto ${m.id} je na plačljivem parkirišču, ki je samo za VIP uporabnike."
                    } else {
                        napaka = null
                        izbranoMesto = m
                    }
                }
            )
        }

        // --- Okno za izbiro ure ---
        urejam?.let { kaj ->
            val zacetnaVrednost = if (kaj == "prihod") prihod else odhod
            val cal = Calendar.getInstance().apply { timeInMillis = zacetnaVrednost }
            val stanje = rememberTimePickerState(
                initialHour = cal.get(Calendar.HOUR_OF_DAY),
                initialMinute = cal.get(Calendar.MINUTE),
                is24Hour = true
            )
            AlertDialog(
                onDismissRequest = { urejam = null },
                title = { Text(if (kaj == "prihod") "Čas prihoda" else "Čas odhoda") },
                text = { TimePicker(state = stanje) },
                confirmButton = {
                    TextButton(onClick = {
                        uspeh = null
                        if (kaj == "prihod") {
                            val trajanje = odhod - prihod
                            prihod = naslednji(stanje.hour, stanje.minute, System.currentTimeMillis() - 15 * 60_000L)
                            odhod = prihod + trajanje
                        } else {
                            odhod = naslednji(stanje.hour, stanje.minute, prihod)
                        }
                        urejam = null
                    }) { Text("V redu") }
                },
                dismissButton = { TextButton(onClick = { urejam = null }) { Text("Prekliči") } }
            )
        }

        // --- Okno za potrditev rezervacije ---
        izbranoMesto?.let { mesto ->
            val avti = Jaz.getAvti()
            var izbranAvto by remember(mesto.id) { mutableStateOf(avti.firstOrNull()) }
            AlertDialog(
                onDismissRequest = { izbranoMesto = null },
                title = {
                    Text(if (mesto.jePlacljivo()) "Plačljivo mesto ${mesto.id}" else "Mesto ${mesto.id}")
                },
                text = {
                    Column {
                        Text("${zaPrikaz.format(Date(prihod))} – ${zaPrikaz.format(Date(odhod))}")
                        Spacer(Modifier.height(12.dp))
                        if (avti.isEmpty()) {
                            Text("Najprej dodaj avto v zavihku Avti.")
                        } else {
                            Text("Izberi avto:", fontWeight = FontWeight.Bold)
                            avti.forEach { reg ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = izbranAvto == reg,
                                            onClick = { izbranAvto = reg },
                                            role = Role.RadioButton
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = izbranAvto == reg, onClick = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(reg)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = izbranAvto != null && !nalagam,
                        onClick = { izbranAvto?.let { rezerviraj(mesto, it) } }
                    ) { Text("Rezerviraj") }
                },
                dismissButton = { TextButton(onClick = { izbranoMesto = null }) { Text("Prekliči") } }
            )
        }
    }

    override fun Naslov(): String = "Parkirišče"
}