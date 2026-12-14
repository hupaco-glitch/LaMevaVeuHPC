package cat.hpc.lamevaveu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Apartat(val id: String, val titol: String, val pregunta: String, val opcions: List<String>)
val apartats = listOf(
    Apartat("personal", "DADES PERSONALS", "Com et dius?", emptyList()),
    Apartat("familia", "FAMÍLIA", "Quines persones vols tenir a prop?", listOf("PARELLA", "FILLS", "PARES", "GERMANS", "NETS", "ALTRES")),
    Apartat("mascotes", "MASCOTES", "Tens mascotes?", listOf("GOS", "GAT", "OCELL", "CONILL", "ALTRES", "NO")),
    Apartat("professio", "PROFESSIÓ", "Quina és o era la teva professió?", listOf("PAGÈS", "AGENT IMMOBILIARI/ÀRIA", "ALTRES", "CAP")),
    Apartat("casa", "CASA", "Com és casa teva?", listOf("VIUS SOL/A", "VIUS AMB LA FAMÍLIA", "TENS JARDÍ", "TENS TERRASSA")),
    Apartat("salut", "SALUT I NECESSITATS", "Què vols tenir més accessible?", listOf("DEMANAR AJUDA", "EXPRESSAR DOLOR", "MENJAR", "BEURE", "DESCANSAR", "ANAR AL LAVABO", "MEDICACIÓ")),
    Apartat("aficions", "AFICIONS", "Què t'agrada?", listOf("FUTBOL", "PESCA", "MÚSICA", "CINEMA", "VIDEOJOCS", "CUINA", "JARDINERIA", "LECTURA")),
    Apartat("transport", "TRANSPORT", "Com et desplaces?", listOf("COTXE", "MOTO", "BICICLETA", "TRANSPORT PÚBLIC", "CAMINAR")),
    Apartat("llocs", "LLOCS HABITUALS", "On acostumes a anar?", listOf("CASA", "FEINA", "SUPERMERCAT", "RESTAURANT", "HOSPITAL", "FARMÀCIA", "PARC")),
    Apartat("menjar", "MENJAR I BEGUDES", "Què prens habitualment?", listOf("AIGUA", "CAFÈ", "PA", "FRUITA", "CARN", "PEIX", "VERDURES")),
    Apartat("comunicacio", "COMUNICACIÓ", "Què necessites comunicar més sovint?", listOf("DEMANAR COSES", "FER PREGUNTES", "EXPLICAR PROBLEMES", "EXPRESSAR EMOCIONS", "PARLAR AMB LA FAMÍLIA")),
    Apartat("accessibilitat", "ACCESSIBILITAT", "Com vols veure les opcions?", emptyList())
)

@Composable
fun Formulari(inicial: Perfil, desar: (Perfil) -> Unit, sortir: (() -> Unit)?, desant: Boolean, error: String?) {
    var pas by rememberSaveable { mutableIntStateOf(0) }
    var esborrany by rememberSaveable { mutableStateOf(inicial.json()) }
    val perfil = Perfil.llegir(esborrany)
    val apartat = apartats[pas]
    fun canviar(p: Perfil) { esborrany = p.json() }
    Column(Modifier.fillMaxSize().imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("LA MEVA VEU", style = MaterialTheme.typography.headlineSmall, color = Verd)
        Text("${pas + 1} / ${apartats.size} · ${apartat.titol}", fontSize = 23.sp)
        LinearProgressIndicator(progress = { (pas + 1f) / apartats.size }, modifier = Modifier.fillMaxWidth())
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(apartat.pregunta, fontSize = 22.sp)
            if (pas == 0) {
                Camp("Com et dius? (opcional)", perfil.nom) { canviar(perfil.copy(nom = it)) }
                Camp("Com vols que ens dirigim a tu? (opcional)", perfil.tracte) { canviar(perfil.copy(tracte = it)) }
            }
            for (opcio in apartat.opcions) {
                Opcio(opcio, perfil.te(apartat.id, opcio)) {
                    var llista = perfil.opcions(apartat.id).toMutableList()
                    if (apartat.id == "professio") llista = mutableListOf(opcio)
                    else if (opcio in llista) llista.remove(opcio) else {
                        if (apartat.id == "mascotes") {
                            if (opcio == "NO") llista.clear() else llista.remove("NO")
                        }
                        if (apartat.id == "casa" && opcio in listOf("VIUS SOL/A", "VIUS AMB LA FAMÍLIA")) llista.removeAll(listOf("VIUS SOL/A", "VIUS AMB LA FAMÍLIA"))
                        llista.add(opcio)
                    }
                    canviar(perfil.copy(respostes = perfil.respostes + (apartat.id to llista)))
                }
            }
            if (apartat.id in listOf("familia", "mascotes")) {
                perfil.opcions(apartat.id).filter { it != "NO" }.forEach { opcio ->
                    val clau = "${apartat.id}:$opcio"
                    Camp("$opcio · NOM${if (apartat.id == "familia") "S" else ""} (OPCIONAL)", perfil.noms[clau].orEmpty()) { valor -> canviar(perfil.copy(noms = perfil.noms + (clau to valor))) }
                    if (apartat.id == "familia") Text("Pots separar els noms amb comes.", fontSize = 17.sp)
                }
            }
            if (pas == 11) {
                Text("MIDA DEL TEXT", fontSize = 21.sp)
                Opcio("NORMAL", !perfil.textGran) { canviar(perfil.copy(textGran = false)) }
                Opcio("GRAN", perfil.textGran) { canviar(perfil.copy(textGran = true)) }
                Text("MIDA DELS PICTOGRAMES", fontSize = 21.sp)
                Opcio("NORMALS", !perfil.pictogramesGrans) { canviar(perfil.copy(pictogramesGrans = false)) }
                Opcio("GRANS", perfil.pictogramesGrans) { canviar(perfil.copy(pictogramesGrans = true)) }
                Text("OPCIONS PER PÀGINA", fontSize = 21.sp)
                Opcio("POQUES OPCIONS", perfil.poquesOpcions) { canviar(perfil.copy(poquesOpcions = true)) }
                Opcio("MÉS OPCIONS", !perfil.poquesOpcions) { canviar(perfil.copy(poquesOpcions = false)) }
            }
            if (pas == 5) Text("Les necessitats essencials sempre estaran disponibles.", fontSize = 18.sp)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Boto("ENRERE", Modifier.weight(1f), enabled = pas > 0 && !desant) { pas-- }
            Boto(if (pas == 11) "ACABAR" else "SEGÜENT", Modifier.weight(1f), enabled = !desant) {
                if (pas == 11) desar(perfil.copy(complet = true, nom = perfil.nom.trim(), tracte = perfil.tracte.trim())) else pas++
            }
        }
        if (pas < 11) OutlinedButton(onClick = { pas++ }, enabled = !desant, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("OMETRE AQUEST APARTAT") }
        if (sortir != null) TextButton(onClick = sortir, enabled = !desant, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("CANCEL·LAR ELS CANVIS") }
    }
}
@Composable
fun Camp(titol: String, valor: String, canvi: (String) -> Unit) {
    OutlinedTextField(value = valor, onValueChange = { canvi(it.take(80)) }, label = { Text(titol) }, singleLine = true, modifier = Modifier.fillMaxWidth(), textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 22.sp))
}
@Composable
fun Opcio(text: String, triada: Boolean, clic: () -> Unit) {
    OutlinedButton(onClick = clic, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = if (triada) TurquesaClar else Fons, contentColor = Verd)) {
        Text(if (triada) "✓  $text" else text, fontSize = 21.sp, modifier = Modifier.fillMaxWidth())
    }
}
