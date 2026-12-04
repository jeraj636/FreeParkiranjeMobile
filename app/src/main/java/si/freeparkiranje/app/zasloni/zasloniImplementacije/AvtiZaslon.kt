package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.freeparkiranje.app.logika.api.api.ApiOdjemalec
import si.freeparkiranje.app.logika.api.modeli.avto.AvtoRequest
import si.freeparkiranje.app.logika.jaz.Jaz
import si.freeparkiranje.app.zasloni.Zaslon

class AvtiZaslon : Zaslon {

    @Composable
    override fun Izris() {
        var avti by remember { mutableStateOf(Jaz.getAvti().toList()) }
        var nova by remember { mutableStateOf("") }
        var napaka by remember { mutableStateOf<String?>(null) }
        var nalagam by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        // Ponovno prebere podatke o uporabniku (tudi seznam avtov) s strežnika.
        suspend fun osvezi() {
            withContext(Dispatchers.IO) { Jaz.init() }
            avti = Jaz.getAvti().toList()
        }

        LaunchedEffect(Unit) { osvezi() }

        // Pošlje "dodaj" ali "skenslaj" na strežnik.
        fun izvedi(akcija: String, registrska: String) {
            scope.launch {
                nalagam = true
                napaka = null
                try {
                    val response = withContext(Dispatchers.IO) {
                        ApiOdjemalec.getApi().avto(akcija, AvtoRequest(registrska)).execute()
                    }
                    val odgovor = response.body()
                    when {
                        odgovor?.ok() == true -> {
                            if (akcija == "dodaj") nova = ""
                            osvezi()
                        }
                        akcija == "dodaj" && (!response.isSuccessful || odgovor?.message?.contains("že obstaja") == true) ->
                            napaka = "Registrska $registrska že obstaja v sistemu."
                        !response.isSuccessful ->
                            napaka = "Napaka na strežniku (koda ${response.code()})"
                        else ->
                            napaka = odgovor?.message ?: "Neznana napaka"
                    }
                } catch (e: Exception) {
                    napaka = "Ni povezave s strežnikom"
                } finally {
                    nalagam = false
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = nova,
                    onValueChange = { vnos ->
                        nova = vnos.uppercase().filter { it.isLetterOrDigit() }.take(10)
                    },
                    label = { Text("Registrska številka") },
                    placeholder = { Text("LJAB123") },
                    supportingText = { Text("Brez pomišljajev in presledkov, npr. LJAB123") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = !nalagam && nova.isNotBlank(),
                    onClick = { izvedi("dodaj", nova.trim()) }
                ) { Text("Dodaj") }
            }

            napaka?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))

            if (avti.isEmpty()) {
                Text("Nimaš še dodanega avtomobila.")
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(avti) { registrska ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                registrska,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                enabled = !nalagam,
                                onClick = { izvedi("skenslaj", registrska) }
                            ) { Text("Izbriši") }
                        }
                    }
                }
            }
        }
    }

    override fun Naslov(): String = "Avtomobili"
}