package si.freeparkiranje.app.zasloni.osnova

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import si.freeparkiranje.app.R
import si.freeparkiranje.app.logika.jaz.Jaz
import si.freeparkiranje.app.logika.prijavniSistem.PrijavniSistem
import si.freeparkiranje.app.zasloni.UpraviteljZaslonov
import si.freeparkiranje.app.zasloni.Zaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.AdminZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.AvtiZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.ParkirisceZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.PogovorZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.RezervacijaZaslon
import si.freeparkiranje.app.zasloni.zasloniImplementacije.VipZaslon

@Composable
fun Zgoraj(prijavaZaslon: Zaslon, con: Context, naslov: String, adminZaslon: AdminZaslon) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(15.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween, // Besedilo levo, gumb desno
            verticalAlignment = Alignment.CenterVertically   // Poravnava po sredini po višini
        ) {
            Text(
                text = naslov,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Column {
                Row {
                    if (Jaz.getRole() == "a") {
                        IconButton(onClick = {
                            UpraviteljZaslonov.odpri(adminZaslon)
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.cog),
                                contentDescription = "zobnik",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = {
                        PrijavniSistem.odjaviMe(con)
                        UpraviteljZaslonov.odpri(prijavaZaslon)
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.logout),
                            contentDescription = "logout",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SpodnjiGumb(onClick: () -> Unit, incon: Int, modifier: Modifier, ime: String) {
    Column(
        modifier = modifier.clickable(enabled = true, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = incon),
            contentDescription = ime,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = ime,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun Spodaj(
    parkirisceZaslon: ParkirisceZaslon,
    avtiZaslon: AvtiZaslon,
    rezervacijaZaslon: RezervacijaZaslon,
    pogovorZaslon: PogovorZaslon,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val modifier = Modifier.weight(1f)
            SpodnjiGumb({ UpraviteljZaslonov.odpri(parkirisceZaslon) }, R.drawable.parking, modifier, "Parkirišče")
            SpodnjiGumb({ UpraviteljZaslonov.odpri(avtiZaslon) }, R.drawable.car, modifier, "Avti")
            SpodnjiGumb({ UpraviteljZaslonov.odpri(rezervacijaZaslon) }, R.drawable.monitor_small, modifier, "Rezervacije")
            SpodnjiGumb({ UpraviteljZaslonov.odpri(VipZaslon) }, R.drawable.crown, modifier, "VIP")

            Spacer(Modifier.height(15.dp))
        }
    }
}

@Composable
fun Ogrodje(
    modifier: Modifier,
    vsebina: @Composable () -> Unit,
    naslov: String,
    aliSemPrijavljen: Boolean,
    prijavaZaslon: Zaslon,
    con: Context,
    parkirisceZaslon: ParkirisceZaslon,
    avtiZaslon: AvtiZaslon,
    rezervacijaZaslon: RezervacijaZaslon,
    pogovorZaslon: PogovorZaslon,
    adminZaslon: AdminZaslon
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (aliSemPrijavljen) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Zgoraj(prijavaZaslon, con, naslov = naslov, adminZaslon)
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            vsebina()
        }
        if (aliSemPrijavljen) {
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Spodaj(
                    parkirisceZaslon = parkirisceZaslon,
                    avtiZaslon = avtiZaslon,
                    rezervacijaZaslon = rezervacijaZaslon,
                    pogovorZaslon = pogovorZaslon
                )
            }
        }
    }
}