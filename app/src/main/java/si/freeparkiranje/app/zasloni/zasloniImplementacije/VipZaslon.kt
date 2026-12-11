
package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.freeparkiranje.app.logika.api.api.ApiOdjemalec
import si.freeparkiranje.app.logika.jaz.Jaz
import si.freeparkiranje.app.zasloni.Zaslon
import java.util.Calendar

// "object" pomeni, da obstaja samo en VIP zaslon in ga lahko odpremo od koderkoli:
// UpraviteljZaslonov.odpri(VipZaslon)
object VipZaslon : Zaslon {

    private data class Paket(val ime: String, val cena: String, val opis: String)

    private val paketi = listOf(
        Paket("Mesečni", "4,99 €", "na mesec"),
        Paket("Letni", "39,99 €", "na leto, 2 meseca gratis")
    )

    // Luhnov algoritem: preveri, ali je številka kartice lahko veljavna.
    private fun luhn(stevilka: String): Boolean {
        val s = stevilka.filter { it.isDigit() }
        if (s.length !in 13..19) return false
        var vsota = 0
        s.reversed().forEachIndexed { i, znak ->
            var d = znak - '0'
            if (i % 2 == 1) {
                d *= 2
                if (d > 9) d -= 9
            }
            vsota += d
        }
        return vsota % 10 == 0
    }

    // Preveri podatke kartice. Vrne opis napake ali null.
    private fun preveriKartico(ime: String, stevilka: String, veljavnost: String, cvc: String): String? {
        if (ime.isBlank()) return "Vpiši ime na kartici."
        if (!luhn(stevilka)) return "Številka kartice ni veljavna."
        val deli = veljavnost.split("/")
        val mesec = deli.getOrNull(0)?.toIntOrNull()
        val leto = deli.getOrNull(1)?.toIntOrNull()
        if (deli.size != 2 || mesec == null || leto == null || mesec !in 1..12) return "Veljavnost vpiši kot MM/LL."
        val zdaj = Calendar.getInstance()
        val letoZdaj = zdaj.get(Calendar.YEAR) % 100
        val mesecZdaj = zdaj.get(Calendar.MONTH) + 1
        if (leto < letoZdaj || (leto == letoZdaj && mesec < mesecZdaj)) return "Kartica je potekla."
        if (cvc.length !in 3..4) return "CVC mora imeti 3 ali 4 števke."
        return null
    }

    @Composable
    override fun Izris() {
        val jeVip = Jaz.getRole() == "v" || Jaz.getRole() == "a"
        var izbranPaket by remember { mutableIntStateOf(0) }
        var ime by remember { mutableStateOf("") }
        var stevilka by remember { mutableStateOf("") }
        var veljavnost by remember { mutableStateOf("") }
        var cvc by remember { mutableStateOf("") }
        var napaka by remember { mutableStateOf<String?>(null) }
        var placujem by remember { mutableStateOf(false) }
        var uspeh by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        fun placaj() {
            napaka = preveriKartico(ime, stevilka, veljavnost, cvc)
            if (napaka != null) return
            scope.launch {
                placujem = true
                try {
                    delay(1500) // simulacija obdelave plačila pri banki
                    val odg = withContext(Dispatchers.IO) {
                        ApiOdjemalec.getApi().postaniVip().execute().body()
                    }
                    if (odg?.ok() == true) {
                        withContext(Dispatchers.IO) { Jaz.init() } // osveži vlogo
                        uspeh = true
                    } else {
                        napaka = odg?.message ?: "Napaka na strežniku"
                    }
                } catch (e: Exception) {
                    napaka = "Ni povezave s strežnikom"
                } finally {
                    placujem = false
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // --- Že VIP ---
            if (jeVip) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3C4))
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            if (uspeh) "Plačilo uspešno! Zdaj si VIP." else "Si VIP uporabnik.",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6B4E00)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("• Rezerviraš lahko do 6 ur vnaprej.", color = Color(0xFF6B4E00))
                        Text("• Parkiraš lahko tudi na plačljivem parkirišču pod vhodom.", color = Color(0xFF6B4E00))
                    }
                }
                return@Column
            }

            // --- Ugodnosti ---
            Text("Postani VIP", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Kaj dobiš:", fontWeight = FontWeight.Bold)
                    Text("• Rezervacija do 6 ur vnaprej (namesto 3).")
                    Text("• Dostop do plačljivega parkirišča pod vhodom (60 mest).")
                    Text("• Večja možnost, da dobiš mesto tudi ob konicah.")
                }
            }
            Spacer(Modifier.height(16.dp))

            // --- Izbira paketa ---
            Text("Izberi paket", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                paketi.forEachIndexed { i, p ->
                    val izbran = izbranPaket == i
                    OutlinedCard(
                        onClick = { izbranPaket = i },
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = if (izbran) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(p.ime, fontWeight = FontWeight.Bold)
                            Text(p.cena, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(p.opis, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            // --- Podatki kartice ---
            Text("Plačilo s kartico", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = ime,
                onValueChange = { ime = it },
                label = { Text("Ime na kartici") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = stevilka,
                onValueChange = { v -> stevilka = v.filter { it.isDigit() }.take(19) },
                label = { Text("Številka kartice") },
                placeholder = { Text("4242424242424242") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = veljavnost,
                    onValueChange = { v ->
                        // Samodejno vstavi "/" po mesecu: 1228 -> 12/28
                        val stevke = v.filter { it.isDigit() }.take(4)
                        veljavnost = if (stevke.length > 2) stevke.substring(0, 2) + "/" + stevke.substring(2) else stevke
                    },
                    label = { Text("MM/LL") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cvc,
                    onValueChange = { v -> cvc = v.filter { it.isDigit() }.take(4) },
                    label = { Text("CVC") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Plačilo je simulirano, denar se ne bremeni. Testna kartica: 4242 4242 4242 4242, " +
                        "poljubna prihodnja veljavnost in CVC.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )

            napaka?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { placaj() },
                enabled = !placujem,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (placujem) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Obdelujem plačilo ...")
                } else {
                    Text("Plačaj ${paketi[izbranPaket].cena}")
                }
            }
        }
    }

    override fun Naslov(): String = "VIP"
}