package si.freeparkiranje.app.zasloni.osnova

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.freeparkiranje.app.logika.api.modeli.parkirplaci.Mesto
import si.freeparkiranje.app.zasloni.osnova.BarvaIzbrano
import si.freeparkiranje.app.zasloni.osnova.BarvaPlacljivo
import si.freeparkiranje.app.zasloni.osnova.BarvaProsto
import si.freeparkiranje.app.zasloni.osnova.BarvaZasedeno

// Barve mest na zemljevidu.
val BarvaProsto = Color(0xFF4ADE80)       // brezplačno, prosto
val BarvaPlacljivo = Color(0xFFFBBF24)    // plačljivo, prosto
val BarvaZasedeno = Color(0xFFF87171)     // zasedeno
val BarvaIzbrano = Color(0xFF3B82F6)      // izbrano

/**
- Nariše parkirišče iz položajev mest (x, y, smer).
- Ena "enota" je širina navpičnega mesta; navpično mesto je 1 x 2, vodoravno 2 x 1.
 */
@Composable
fun Zemljevid(
    mesta: List<Mesto>,
    prosta: Set<Int>,
    izbrano: Int?,
    onKlik: (Mesto) -> Unit,
    modifier: Modifier = Modifier
) {
    if (mesta.isEmpty()) return

    // Velikost celotnega zemljevida v enotah.
    val sirina = mesta.maxOf { it.x + it.sirina }
    val visina = mesta.maxOf { it.y + it.visina }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val enota = maxWidth / sirina

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(enota * visina)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
        ) {
            // Vhod (levo spodaj pri brezplačnem parkirišču).
            Box(
                modifier = Modifier
                    .offset(x = 0.dp, y = enota * 13)
                    .size(enota * 3, enota)
                    .background(Color(0xFFFACC15), RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("VHOD", fontSize = 7.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }

            // Parkirna mesta.
            mesta.forEach { m ->
                val barva = when {
                    m.id == izbrano -> BarvaIzbrano
                    m.id !in prosta -> BarvaZasedeno
                    m.jePlacljivo() -> BarvaPlacljivo
                    else -> BarvaProsto
                }
                Box(
                    modifier = Modifier
                        .offset(x = enota * m.x, y = enota * m.y)
                        .size(enota * m.sirina, enota * m.visina)
                        .padding(1.dp)
                        .background(barva, RoundedCornerShape(2.dp))
                        .clickable(enabled = m.id in prosta) { onKlik(m) }
                )
            }
        }
    }
}

/** Legenda barv pod zemljevidom. */
@Composable
fun LegendaZemljevida() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(
            BarvaProsto to "prosto",
            BarvaPlacljivo to "plačljivo (VIP)",
            BarvaZasedeno to "zasedeno",
            BarvaIzbrano to "izbrano"
        ).forEach { (barva, ime) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(barva, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Text(ime, fontSize = 11.sp)
            }
        }
    }
}