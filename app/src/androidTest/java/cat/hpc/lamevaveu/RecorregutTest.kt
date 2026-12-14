package cat.hpc.lamevaveu

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class RecorregutTest {
    @get:Rule val pantalla = createAndroidComposeRule<MainActivity>()
    private fun tocar(text: String) {
        val node = pantalla.onNodeWithText(text)
        runCatching { node.performScrollTo() }
        node.performClick()
        pantalla.waitForIdle()
    }
    @Test fun crearMostrarITornar() {
        pantalla.waitUntil(10000) { pantalla.onAllNodesWithText("FORMAR FRASES").fetchSemanticsNodes().isNotEmpty() }
        tocar("FORMAR FRASES")
        pantalla.onNodeWithText("MOSTRAR EN GRAN").assertIsNotEnabled()
        tocar("JO"); tocar("VULL"); tocar("BEURE"); tocar("AIGUA")
        pantalla.onNodeWithText("Jo vull beure aigua.").assertIsDisplayed()
        tocar("MOSTRAR EN GRAN")
        pantalla.onNodeWithText("Jo vull beure aigua.").assertIsDisplayed()
        pantalla.onNodeWithText("ESBORRAR").assertDoesNotExist()
        pantalla.activityRule.scenario.recreate()
        pantalla.onNodeWithText("TORNAR").assertExists()
        tocar("TORNAR")
        pantalla.onNodeWithText("Jo vull beure aigua.").assertIsDisplayed()
        tocar("ENRERE")
        pantalla.onNodeWithText("MOSTRAR EN GRAN").assertIsNotEnabled()
        tocar("AIGUA")
        tocar("COMENÇAR DE NOU")
        pantalla.onNodeWithText("Comença triant de qui vols parlar.").assertIsDisplayed()
    }
    @Test fun fraseFetaEnGran() {
        pantalla.waitUntil(10000) { pantalla.onAllNodesWithText("FRASES FETES").fetchSemanticsNodes().isNotEmpty() }
        tocar("FRASES FETES")
        tocar("Tinc set.")
        pantalla.onNodeWithText("Tinc set.").assertIsDisplayed()
        tocar("TORNAR")
        pantalla.onNodeWithText("FRASES FETES").assertIsDisplayed()
    }
}
