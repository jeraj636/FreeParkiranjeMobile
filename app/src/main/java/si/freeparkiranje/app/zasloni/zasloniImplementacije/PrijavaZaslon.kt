package si.freeparkiranje.app.zasloni.zasloniImplementacije

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import si.freeparkiranje.app.logika.jaz.Jaz
import si.freeparkiranje.app.logika.prijavniSistem.PrijavniSistem
import si.freeparkiranje.app.zasloni.UpraviteljZaslonov
import si.freeparkiranje.app.zasloni.Zaslon

class PrijavaZaslon(
    val registracijaZaslon: RegistracijaZaslon,
    val parkirisceZaslon: ParkirisceZaslon,

    val con: Context
) : Zaslon {

    @Composable
    override fun Izris() {
        var upIme by remember { mutableStateOf("") }
        var upGeslo by remember { mutableStateOf("") }
        var napakaSporocilo by remember { mutableStateOf<String?>(null) }

        val coroutineScope = rememberCoroutineScope()

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Column {
                    Text("Prijava:", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = upIme,
                        onValueChange = { upIme = it },
                        placeholder = { Text("Uporabniško ime") },
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = upGeslo,
                        onValueChange = { upGeslo = it },
                        placeholder = { Text("Geslo") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(10.dp))

                    if (napakaSporocilo != null) {
                        Text(text = napakaSporocilo!!, color = Color.Red)
                        Spacer(Modifier.height(10.dp))
                    }

                    TextButton(onClick = {
                        UpraviteljZaslonov.odpri(registracijaZaslon)
                    }) {
                        Text("Še nimaš uporabniškega računa, prijavi se")
                    }

                    Spacer(Modifier.height(10.dp))

                    TextButton(onClick = {
                        coroutineScope.launch {
                            try {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    napakaSporocilo = null
                                }

                                withContext(Dispatchers.IO) {
                                    PrijavniSistem.prijaviMe(upIme, upGeslo, con)
                                }

                                withContext(Dispatchers.Main) {
                                    UpraviteljZaslonov.odpri(parkirisceZaslon)
                                }
                            } catch (e: PrijavniSistem.NapakaPriPrijavi) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    napakaSporocilo = e.message ?: "Napaka pri prijavi"
                                }
                            } catch (e: Exception) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    napakaSporocilo = "Prišlo je do napake."
                                    android.util.Log.e("PRIJAVA_NAPAKA", "Napaka: ${e.javaClass.simpleName} - ${e.message}", e)
                                    withContext(Dispatchers.Main) {
                                        napakaSporocilo = "Prišlo je do napake: ${e.localizedMessage}"
                                    }
                                }
                            }
                        }
                    }) {
                        Text("Prijavi se")
                    }
                }
            }
        }
    }
    override fun Naslov(): String{return "Prijava"}

}