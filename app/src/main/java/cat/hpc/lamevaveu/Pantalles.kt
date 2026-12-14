package cat.hpc.lamevaveu

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Boto(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, clic: () -> Unit) {
    Button(onClick = clic, enabled = enabled, modifier = modifier.heightIn(min = 56.dp), shape = RoundedCornerShape(10.dp)) { Text(text, fontSize = 18.sp) }
}
@Composable
fun Pictograma(c: Concepte, gran: Boolean) {
    val context = LocalContext.current
    val imatge = remember(c.pictograma) { context.assets.open(c.pictograma).use { BitmapFactory.decodeStream(it).asImageBitmap() } }
    Image(imatge, contentDescription = null, modifier = Modifier.size(if (gran) 76.dp else 54.dp).background(Fons, RoundedCornerShape(8.dp)), contentScale = ContentScale.Fit)
}
@Composable
fun Paraula(text: String, c: Concepte?, perfil: Perfil, triat: Boolean = false, clic: () -> Unit) {
    OutlinedButton(onClick = clic, modifier = Modifier.fillMaxWidth().heightIn(min = if (perfil.pictogramesGrans) 96.dp else 76.dp).semantics { selected = triat }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = if (triat) TurquesaClar else Fons, contentColor = Verd), contentPadding = PaddingValues(10.dp)) {
        if (c != null) Pictograma(c, perfil.pictogramesGrans)
        Spacer(Modifier.width(14.dp))
        Text(text, fontSize = if (perfil.textGran) 24.sp else 20.sp, modifier = Modifier.weight(1f))
        if (triat) Text("✓", fontSize = 24.sp)
    }
}
@Composable
fun Comunicador(perfil: Perfil, configurar: () -> Unit) {
    val context = LocalContext.current
    val conceptes = remember { Diccionari.carregar(context) }
    var pantalla by rememberSaveable { mutableStateOf("inici") }
    var anterior by rememberSaveable { mutableStateOf("paraules") }
    val arrel = remember(perfil) { Frases.arbre(perfil) }
    val perId = remember { conceptes.associateBy { it.id } }
    var ruta by rememberSaveable { mutableStateOf(listOf<String>()) }
    var fraseFeta by rememberSaveable { mutableStateOf("") }
    val passos = Frases.recorregut(arrel, ruta)
    val actual = passos.last()
    val completa = actual.fills.isEmpty()
    val frase = if (pantalla == "rapides" || (pantalla == "gran" && anterior == "rapides")) fraseFeta else Frases.construir(arrel, ruta)
    fun mostrar() { anterior = pantalla; pantalla = "gran" }
    fun tornar() {
        if (pantalla == "gran") pantalla = anterior
        else if (pantalla == "paraules" && ruta.isNotEmpty()) ruta = ruta.dropLast(1)
        else pantalla = "inici"
    }
    BackHandler(enabled = pantalla != "inici") { tornar() }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (pantalla == "gran") {
            Box(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                Text(frase, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), fontSize = 44.sp, lineHeight = 56.sp, textAlign = TextAlign.Center, color = Verd)
            }
            Boto("TORNAR", Modifier.fillMaxWidth()) { tornar() }
        } else {
            Text(if (pantalla == "inici") "LA MEVA VEU" else if (pantalla == "paraules") "FORMAR FRASES" else "FRASES FETES", fontSize = 26.sp, color = Verd)
            if (pantalla != "inici") Boto("INICI", Modifier.fillMaxWidth()) { pantalla = "inici" }
            when (pantalla) {
                "inici" -> {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Què vols dir?", fontSize = 24.sp)
                        Boto("FORMAR FRASES", Modifier.fillMaxWidth().heightIn(min = 96.dp)) { pantalla = "paraules" }
                        Boto("FRASES FETES", Modifier.fillMaxWidth().heightIn(min = 96.dp)) { pantalla = "rapides" }
                        Boto("CONFIGURACIÓ", Modifier.fillMaxWidth()) { configurar() }
                    }
                    Text("Pictogrames: Sergio Palao · ARASAAC · Govern d'Aragó · CC BY-NC-SA 4.0 · arasaac.org", fontSize = 12.sp)
                }
                "rapides" -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(Diccionari.rapides) { text ->
                        Boto(text, Modifier.fillMaxWidth()) { fraseFeta = text; mostrar() }
                    }
                }
                "paraules" -> {
                    Text(if (completa) "Frase acabada. Ja la pots mostrar en gran." else "Tria una opció per continuar la frase.", fontSize = 18.sp)
                    if (ruta.isNotEmpty()) Text(passos.drop(1).joinToString(" → ") { it.text }, fontSize = 16.sp, color = Verd, modifier = Modifier.fillMaxWidth().heightIn(max = 70.dp).verticalScroll(rememberScrollState()))
                    Text(when {
                        completa -> "LA TEVA FRASE"
                        actual.fragment.isBlank() -> actual.text
                        ruta == listOf("jo") || actual.id in listOf("gat", "gos", "ocell", "conill", "filla", "fill", "parella", "tractor") -> "QUÈ FA O QUÈ NECESSITA?"
                        else -> "CONTINUA LA FRASE"
                    }, fontSize = 22.sp, color = Verd)
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(actual.fills, key = { it.id }) { branca ->
                            Paraula(branca.text, perId[branca.imatge], perfil) { ruta = ruta + branca.id }
                        }
                    }
                    Surface(color = TurquesaClar, shape = RoundedCornerShape(10.dp)) {
                        Text(frase.ifEmpty { "Comença triant de qui vols parlar." }, fontSize = 24.sp, modifier = Modifier.fillMaxWidth().heightIn(max = 140.dp).verticalScroll(rememberScrollState()).padding(12.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Boto("ENRERE", Modifier.weight(1f), ruta.isNotEmpty()) { ruta = ruta.dropLast(1) }
                        Boto("COMENÇAR DE NOU", Modifier.weight(1f), ruta.isNotEmpty()) { ruta = emptyList() }
                    }
                    Boto("MOSTRAR EN GRAN", Modifier.fillMaxWidth(), completa) { mostrar() }
                }
            }
        }
    }
}
