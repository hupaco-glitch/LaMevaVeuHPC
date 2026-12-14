package cat.hpc.lamevaveu

import org.junit.Assert.*
import org.junit.Test

class FrasesTest {
    private val arrel = Frases.arbre(Perfil())
    @Test fun exemplesAmbVerbs() {
        assertEquals("Jo vull beure aigua.", Frases.construir(arrel, listOf("jo", "vull", "beure", "aigua")))
        assertEquals("Jo necessito ajuda.", Frases.construir(arrel, listOf("jo", "necessito", "ajuda")))
        assertEquals("Jo vull anar al lavabo.", Frases.construir(arrel, listOf("jo", "vull", "anar", "lavabo")))
        assertEquals("El meu gat està malalt.", Frases.construir(arrel, listOf("animals", "gat", "esta", "malalt")))
        assertEquals("El tractor està espatllat.", Frases.construir(arrel, listOf("tractor", "esta", "espatllat")))
    }
    @Test fun arbreGuiaSenseBarrejarBranques() {
        val beure = Frases.recorregut(arrel, listOf("jo", "vull", "beure")).last()
        assertEquals(listOf("aigua", "cafe"), beure.fills.map { it.id })
        assertEquals("Jo vull beure", Frases.construir(arrel, listOf("jo", "vull", "beure")))
        assertFalse(beure.fills.any { it.id == "tractor" })
        assertEquals("", Frases.construir(arrel, emptyList()))
    }
    @Test fun totesLesFullesTenenFraseIVerb() {
        fun comprovar(n: Branca, ruta: List<String>) {
            assertEquals(n.fills.size, n.fills.map { it.id }.distinct().size)
            if (n.fills.isEmpty()) {
                val frase = Frases.construir(arrel, ruta)
                assertTrue(frase.endsWith("."))
                assertTrue(frase.split(" ").size >= 3)
                assertTrue(Frases.recorregut(arrel, ruta).any { it.id in listOf("vull", "necessito", "tinc", "estic", "esta", "necessita", "vol") })
            } else n.fills.forEach { comprovar(it, ruta + it.id) }
        }
        comprovar(arrel, emptyList())
    }
    @Test fun mascotesIPersistencia() {
        val perfil = Perfil(respostes = mapOf("mascotes" to listOf("GAT")), noms = mapOf("mascotes:GAT" to "Mixu"))
        assertEquals(perfil, Perfil.llegir(perfil.json()))
        assertEquals("El meu gat Mixu està malalt.", Frases.construir(Frases.arbre(perfil), listOf("animals", "gat", "esta", "malalt")))
    }
}
