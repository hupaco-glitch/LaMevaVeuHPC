package cat.hpc.lamevaveu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

val Verd = Color(0xFF3A6A66)
val Turquesa = Color(0xFF02DEC4)
val TurquesaClar = Color(0xFF60EADA)
val Fons = Color(0xFFFCFFFF)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Aplicacio() }
    }
}
@Composable
fun Aplicacio() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferencies = remember { Preferencies(context.applicationContext) }
    var error by remember { mutableStateOf<String?>(null) }
    val flux = remember { preferencies.perfil }
    val perfil by flux.collectAsState(initial = null)
    var configurar by rememberSaveable { mutableStateOf(false) }
    var desant by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    MaterialTheme(colorScheme = lightColorScheme(primary = Verd, onPrimary = Color.White, primaryContainer = TurquesaClar, onPrimaryContainer = Color.Black,
        secondary = Turquesa, onSecondary = Color.Black, secondaryContainer = TurquesaClar, onSecondaryContainer = Color.Black,
        tertiary = Verd, onTertiary = Color.White, tertiaryContainer = TurquesaClar, onTertiaryContainer = Color.Black,
        background = Fons, onBackground = Color.Black, surface = Fons, onSurface = Color.Black,
        surfaceVariant = Fons, onSurfaceVariant = Verd, outline = Verd, outlineVariant = Verd,
        error = Verd, onError = Color.White, errorContainer = TurquesaClar, onErrorContainer = Color.Black,
        surfaceContainer = Fons, surfaceContainerHigh = Fons, surfaceContainerHighest = Fons,
        surfaceContainerLow = Fons, surfaceContainerLowest = Fons, surfaceTint = Color.Transparent)) {
        Surface(Modifier.fillMaxSize(), color = Fons) {
            Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                val p = perfil
                if (p == null) {
                    Column(Modifier.padding(24.dp)) { Text("LA MEVA VEU"); Text("Carregant les preferències…") }
                } else if (!p.complet || configurar) {
                    BackHandler(enabled = configurar) { if (!desant) configurar = false }
                    Formulari(p, desar = { nou ->
                        desant = true; error = null
                        scope.launch {
                            try { preferencies.guardar(nou); configurar = false }
                            catch (_: Exception) { error = "No s'han pogut desar els canvis. Torna-ho a provar." }
                            finally { desant = false }
                        }
                    }, sortir = if (p.complet) ({ configurar = false }) else null, desant = desant, error = error)
                } else {
                    Comunicador(p, configurar = { configurar = true })
                }

            }
        }
    }
}
