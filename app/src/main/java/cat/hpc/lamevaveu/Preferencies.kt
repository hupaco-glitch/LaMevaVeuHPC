package cat.hpc.lamevaveu

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.magatzem by preferencesDataStore("perfil_local")
class Preferencies(private val context: Context) {
    private val clau = stringPreferencesKey("perfil")
    val perfil = context.magatzem.data.map { Perfil.llegir(it[clau].orEmpty()) }
    suspend fun guardar(perfil: Perfil) { context.magatzem.edit { it[clau] = perfil.json() } }
}
