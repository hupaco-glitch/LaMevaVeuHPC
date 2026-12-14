package cat.hpc.lamevaveu

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class Concepte(val id: String, val paraula: String, val categoria: String, val pictograma: String, val contextos: List<String>)
data class Perfil(val complet: Boolean = false, val nom: String = "", val tracte: String = "", val respostes: Map<String, List<String>> = emptyMap(), val noms: Map<String, String> = emptyMap(), val textGran: Boolean = true, val pictogramesGrans: Boolean = true, val poquesOpcions: Boolean = true) {
    fun opcions(clau: String) = respostes[clau].orEmpty()
    fun te(clau: String, valor: String) = valor in opcions(clau)
    fun json(): String = JSONObject().apply {
        put("complet", complet); put("nom", nom); put("tracte", tracte)
        put("respostes", JSONObject().apply { respostes.forEach { (k,v) -> put(k, JSONArray(v)) } })
        put("noms", JSONObject(noms)); put("textGran", textGran)
        put("pictogramesGrans", pictogramesGrans); put("poquesOpcions", poquesOpcions)
    }.toString()
    companion object {
        fun llegir(text: String): Perfil {
            if (text.isBlank()) return Perfil()
            val o = JSONObject(text)
            val respostes = o.optJSONObject("respostes") ?: JSONObject()
            val noms = o.optJSONObject("noms") ?: JSONObject()
            return Perfil(o.optBoolean("complet"), o.optString("nom"), o.optString("tracte"),
                respostes.keys().asSequence().associateWith { k -> respostes.getJSONArray(k).let { a -> (0 until a.length()).map { a.getString(it) } } },
                noms.keys().asSequence().associateWith { noms.getString(it) },
                o.optBoolean("textGran", true), o.optBoolean("pictogramesGrans", true), o.optBoolean("poquesOpcions", true))
        }
    }
}

data class Categoria(val id: String, val titol: String, val imatge: String)
object Diccionari {
    val categories = listOf(
        Categoria("necessitats", "NECESSITATS", "ajuda"), Categoria("casa", "CASA", "casa"),
        Categoria("feina", "FEINA", "feina"), Categoria("compres", "COMPRES", "supermercat"),
        Categoria("oci", "OCI", "parc"), Categoria("persones", "PERSONES", "parella"),
        Categoria("salut", "SALUT", "hospital"), Categoria("conversa", "CONVERSA", "trucar"),
        Categoria("animals", "ANIMALS", "gat"), Categoria("pesca", "PESCA", "pesca"))
    val rapides = listOf("Tinc set.", "Tinc gana.", "Necessito ajuda.", "Vull anar al lavabo.", "Em fa mal el cap.", "Vull descansar.", "No ho entenc.", "Repeteix-ho, si us plau.")
    fun carregar(context: Context): List<Concepte> {
        val a = JSONArray(context.assets.open("diccionari.json").bufferedReader().use { it.readText() })
        return (0 until a.length()).map { i -> a.getJSONObject(i).let { o ->
            val c = o.getJSONArray("contextos")
            Concepte(o.getString("id"), o.getString("paraula"), o.getString("categoria"), o.getString("pictograma"), (0 until c.length()).map { c.getString(it) })
        } }
    }
    fun menu(perfil: Perfil): List<Categoria> {
        val preferides = mutableListOf("necessitats")
        if (perfil.opcions("aficions").isNotEmpty() || perfil.opcions("transport").isNotEmpty()) preferides.add("oci")
        if (perfil.opcions("casa").isNotEmpty()) preferides.add("casa")
        if (perfil.opcions("menjar").isNotEmpty() || perfil.te("llocs", "SUPERMERCAT")) preferides.add("compres")
        if (perfil.opcions("comunicacio").any { it in listOf("FER PREGUNTES", "EXPRESSAR EMOCIONS", "DEMANAR COSES") }) preferides.add("conversa")
        if (perfil.opcions("professio").any { it != "CAP" }) preferides.add("feina")
        if (perfil.opcions("mascotes").any { it != "NO" }) preferides.add("animals")
        if (perfil.te("aficions", "PESCA")) preferides.add("pesca")
        if (perfil.opcions("familia").isNotEmpty() || perfil.te("comunicacio", "PARLAR AMB LA FAMÍLIA")) preferides.add("persones")
        if (perfil.opcions("salut").any { it in listOf("EXPRESSAR DOLOR", "MEDICACIÓ") }) preferides.add("salut")
        val disponibles = categories.filter { it.id != "animals" || perfil.opcions("mascotes").any { x -> x != "NO" } || perfil.te("professio", "PAGÈS") }
            .filter { it.id != "pesca" || perfil.te("aficions", "PESCA") }
        return disponibles.sortedBy { preferides.indexOf(it.id).let { n -> if (n < 0) 100 + categories.indexOf(it) else n } }
    }
    fun prioritat(c: Concepte, p: Perfil): Int {
        val salut = mapOf("DEMANAR AJUDA" to "ajuda", "EXPRESSAR DOLOR" to "dolor", "MENJAR" to "menjar", "BEURE" to "aigua", "DESCANSAR" to "descansar", "ANAR AL LAVABO" to "lavabo", "MEDICACIÓ" to "medicacio")
        val destacats = p.opcions("salut").mapNotNull { salut[it] }
        if (c.id in destacats) return destacats.indexOf(c.id)
        val text = c.paraula
        if (p.respostes.values.flatten().any { it == text }) return 20
        if (c.categoria == "casa" && p.te("casa", "VIUS SOL/A")) return 20
        if (c.id == "autobus" && p.te("transport", "TRANSPORT PÚBLIC")) return 20
        if (c.id == "anar" && p.te("transport", "CAMINAR")) return 20
        if (c.id == "jardi" && p.te("aficions", "JARDINERIA")) return 20
        if (c.id in listOf("malalt", "espatllat", "ajuda") && p.te("comunicacio", "EXPLICAR PROBLEMES")) return 20
        if (c.id == "jardi" && p.te("casa", "TENS JARDÍ")) return 20
        if (c.id == "terrassa" && p.te("casa", "TENS TERRASSA")) return 20
        if (c.id in listOf("pares", "parella", "fill", "filla") && p.te("casa", "VIUS AMB LA FAMÍLIA")) return 20
        if (p.te("comunicacio", "EXPRESSAR EMOCIONS") && c.id in listOf("trist", "content")) return 20
        return 50
    }
}
fun String.majuscules() = uppercase(Locale.forLanguageTag("ca"))
