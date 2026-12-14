package cat.hpc.lamevaveu

data class Branca(val id: String, val text: String, val fragment: String = "", val imatge: String = "", val fills: List<Branca> = emptyList())

object Frases {
    private fun fulla(id: String, text: String, fragment: String, imatge: String = id) = Branca(id, text, fragment, imatge)
    private fun verb(id: String, text: String, fragment: String, fills: List<Branca>, imatge: String = "") = Branca(id, text, fragment, imatge, fills)

    fun arbre(perfil: Perfil): Branca {
        val beure = listOf(fulla("aigua", "AIGUA", "aigua"), fulla("cafe", "CAFÈ", "cafè"))
        val menjar = listOf(fulla("pa", "PA", "pa"), fulla("fruita", "FRUITA", "fruita"))
        val llocs = listOf("casa" to "a casa", "lavabo" to "al lavabo", "parc" to "al parc", "restaurant" to "al restaurant", "supermercat" to "al supermercat", "hospital" to "a l'hospital", "farmacia" to "a la farmàcia", "feina" to "a la feina")
            .map { (id, text) -> fulla(id, text.uppercase(), text) }
        val persones = listOf(fulla("filla", "LA MEVA FILLA", "a la meva filla"), fulla("fill", "EL MEU FILL", "al meu fill"), fulla("parella", "LA MEVA PARELLA", "a la meva parella"), fulla("pares", "ELS MEUS PARES", "als meus pares"))
        val necessitats = listOf(fulla("ajuda", "AJUDA", "ajuda"), fulla("medicacio", "MEDICACIÓ", "la medicació"), fulla("mecanic", "UN MECÀNIC", "un mecànic"), fulla("veterinari", "UN VETERINARI", "un veterinari"))
        val accions = listOf(
            verb("beure", "BEURE", "beure", beure),
            verb("menjar", "MENJAR", "menjar", menjar, "menjar"),
            verb("anar", "ANAR", "anar", llocs, "anar"),
            verb("trucar", "TRUCAR", "trucar", persones, "trucar"),
            fulla("descansar", "DESCANSAR", "descansar"),
            verb("escoltar", "ESCOLTAR", "escoltar", listOf(fulla("musica", "MÚSICA", "música"))),
            verb("veure", "VEURE", "veure", listOf(fulla("futbol", "FUTBOL", "futbol"), fulla("cinema", "UNA PEL·LÍCULA", "una pel·lícula", "cinema")))
        )
        val jo = verb("jo", "JO", "Jo", listOf(
            verb("vull", "VULL", "vull", accions, "voler"),
            verb("necessito", "NECESSITO", "necessito", necessitats, "ajuda"),
            verb("tinc", "TINC", "tinc", listOf(fulla("gana", "GANA", "gana", "menjar"), fulla("set", "SET", "set"), fulla("dolor", "DOLOR", "dolor"))),
            verb("estic", "ESTIC", "estic", listOf(fulla("trist", "TRIST", "trist"), fulla("content", "CONTENT", "content")))
        ))
        val animals = listOf("gat", "gos", "ocell", "conill").map { animal ->
            val nom = if (perfil.te("mascotes", animal.majuscules())) perfil.noms["mascotes:${animal.majuscules()}"].orEmpty().trim() else ""
            val subjecte = "El meu $animal${if (nom.isBlank()) "" else " $nom"}"
            verb(animal, subjecte.majuscules(), subjecte, listOf(
                verb("esta", "ESTÀ", "està", listOf(fulla("malalt", "MALALT", "malalt"), fulla("content", "CONTENT", "content"))),
                verb("necessita", "NECESSITA", "necessita", listOf(fulla("aigua", "AIGUA", "aigua"), fulla("aliment", "MENJAR", "menjar"), fulla("veterinari", "UN VETERINARI", "un veterinari")))
            ), animal)
        }
        val familia = listOf("filla" to "La meva filla", "fill" to "El meu fill", "parella" to "La meva parella").map { (id, nom) ->
            verb(id, nom.majuscules(), nom, listOf(verb("vol", "VOL", "vol", accions, "voler"), verb("necessita", "NECESSITA", "necessita", necessitats, "ajuda")), id)
        }
        return Branca("arrel", "QUI?", fills = listOf(jo,
            Branca("animals", "ANIMALS", imatge = "gat", fills = animals),
            Branca("familia", "FAMÍLIA", imatge = "parella", fills = familia),
            verb("tractor", "EL TRACTOR", "El tractor", listOf(verb("esta", "ESTÀ", "està", listOf(fulla("espatllat", "ESPATLLAT", "espatllat")))), "tractor")
        ))
    }

    fun recorregut(arrel: Branca, ruta: List<String>): List<Branca> {
        val passos = mutableListOf(arrel)
        for (id in ruta) passos.add(passos.last().fills.first { it.id == id })
        return passos
    }

    fun construir(arrel: Branca, ruta: List<String>): String {
        val passos = recorregut(arrel, ruta)
        val text = passos.map { it.fragment }.filter { it.isNotBlank() }.joinToString(" ")
        return text + if (text.isNotEmpty() && passos.last().fills.isEmpty()) "." else ""
    }
}
