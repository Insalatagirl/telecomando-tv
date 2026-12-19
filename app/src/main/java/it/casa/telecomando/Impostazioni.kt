package it.casa.telecomando

import android.content.Context

/** Ricorda le scelte fatte nella schermata "Prova codici". */
class Impostazioni(context: Context) {
    private val prefs = context.getSharedPreferences("impostazioni", Context.MODE_PRIVATE)

    var frequenza: Int
        get() = prefs.getInt("frequenza", 38000)
        set(v) = prefs.edit().putInt("frequenza", v).apply()

    fun codice(tasto: Codici.Tasto): Long {
        val indice = prefs.getInt("variante_" + tasto.name, 0)
        return tasto.varianti.getOrElse(indice) { tasto.varianti[0] }.codice
    }

    fun indiceScelto(tasto: Codici.Tasto): Int = prefs.getInt("variante_" + tasto.name, 0)

    fun scegli(tasto: Codici.Tasto, indice: Int) {
        prefs.edit().putInt("variante_" + tasto.name, indice).apply()
    }
}
