package si.freeparkiranje.app.zasloni.zasloniImplementacije

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.freeparkiranje.app.logika.prijavniSistem.PrijavniSistem
import si.freeparkiranje.app.zasloni.UpraviteljZaslonov
import si.freeparkiranje.app.zasloni.Zaslon

class RegistracijaZaslon(
    val parkirisceZaslon: ParkirisceZaslon
) : Zaslon {

    // Nastavi se v MainActivity (PrijavaZaslon že potrebuje RegistracijaZaslon).
    var prijavaZaslon: Zaslon? = null

    @Composable
    override fun Izris() {
        val con = LocalContext.current
        var upIme by remember { mutableStateOf("") }
        var geslo by remember { mutableStateOf("") }
        var geslo2 by remember { mutableStateOf("") }
        var napaka by remember { mutableStateOf<String?>(null) }
        var nalagam by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Registracija:",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = upIme, onValueChange = { upIme = it },
                placeholder = { Text("Uporabniško ime") }, singleLine = true
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = geslo, onValueChange = { geslo = it },
                placeholder = { Text("Geslo") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = geslo2, onValueChange = { geslo2 = it },
                placeholder = { Text("Ponovi geslo") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(Modifier.height(10.dp))

            napaka?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(10.dp))
            }

            Button(
                enabled = !nalagam,
                onClick = {
                    napaka = when {
                        upIme.isBlank() || geslo.isBlank() -> "Izpolni vsa polja"
                        geslo != geslo2 -> "Gesli se ne ujemata"
                        else -> null
                    }
                    if (napaka != null) return@Button

                    nalagam = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                PrijavniSistem.registrirajMe(upIme, geslo, con)
                            }
                            UpraviteljZaslonov.odpri(parkirisceZaslon)
                        } catch (e: Exception) {
                            napaka = e.message ?: "Registracija ni uspela"
                        } finally {
                            nalagam = false
                        }
                    }
                }
            ) { Text(if (nalagam) "Pošiljam ..." else "Registriraj se") }

            TextButton(onClick = { prijavaZaslon?.let { UpraviteljZaslonov.odpri(it) } }) {
                Text("Že imaš račun? Prijavi se")
            }
        }
    }

    override fun Naslov(): String = "Registracija"
}