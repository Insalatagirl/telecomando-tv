package it.casa.telecomando

/** Codici del telecomando Samsung AA59-00741A (serie LE..D450). */
object Codici {
    const val ACCENSIONE = 0xE0E040BFL
    const val VOLUME_SU = 0xE0E0E01FL
    const val VOLUME_GIU = 0xE0E0D02FL
    const val CANALE_SU = 0xE0E048B7L
    const val CANALE_GIU = 0xE0E008F7L
    const val SU = 0xE0E006F9L
    const val GIU = 0xE0E08679L
    const val SINISTRA = 0xE0E0A659L
    const val DESTRA = 0xE0E046B9L
    const val OK = 0xE0E016E9L
    const val ESCI = 0xE0E0B44BL
    const val INFO = 0xE0E0F807L
    const val TOOLS = 0xE0E0D22DL
    const val GUIDA = 0xE0E0F20DL
    const val CANALE_PRECEDENTE = 0xE0E0C837L

    val NUMERI = longArrayOf(
        0xE0E08877L, // 0
        0xE0E020DFL, // 1
        0xE0E0A05FL, // 2
        0xE0E0609FL, // 3
        0xE0E010EFL, // 4
        0xE0E0906FL, // 5
        0xE0E050AFL, // 6
        0xE0E030CFL, // 7
        0xE0E0B04FL, // 8
        0xE0E0708FL, // 9
    )

    /** Una variante di codice che si può provare per un tasto. */
    data class Variante(val nome: String, val codice: Long)

    /**
     * I tasti che non funzionavano con Mi Remote. Per ognuno ci sono più
     * varianti: nella schermata "Prova codici" si sceglie quella giusta.
     */
    enum class Tasto(val etichetta: String, val varianti: List<Variante>) {
        SORGENTE("Sorgente", listOf(
            Variante("Source (standard)", 0xE0E0807FL),
            Variante("TV / antenna", 0xE0E0D827L),
            Variante("HDMI diretto", 0xE0E0D12EL),
        )),
        INDIETRO("Indietro", listOf(
            Variante("Return (standard)", 0xE0E01AE5L),
            Variante("Exit", 0xE0E0B44BL),
            Variante("Canale precedente", 0xE0E0C837L),
        )),
        MENU("Menu", listOf(
            Variante("Menu (standard)", 0xE0E058A7L),
            Variante("Tools", 0xE0E0D22DL),
            Variante("Contenuti / Home", 0xE0E09E61L),
        )),
        MUTO("Muto", listOf(
            Variante("Mute (standard)", 0xE0E0F00FL),
        )),
    }
}
