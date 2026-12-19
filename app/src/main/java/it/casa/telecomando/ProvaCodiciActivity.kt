package it.casa.telecomando

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Schermata per trovare il codice giusto dei tasti che non funzionavano.
 * Si preme "Prova" guardando la TV, poi "Usa questo" su quello che funziona.
 */
class ProvaCodiciActivity : Activity() {

    private lateinit var ir: IrSamsung
    private lateinit var impostazioni: Impostazioni
    private lateinit var contenitore: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ir = IrSamsung(this)
        impostazioni = Impostazioni(this)
        ir.frequenza = impostazioni.frequenza

        contenitore = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        val radice = ScrollView(this).apply {
            clipToPadding = false
            addView(contenitore)
        }
        setContentView(radice)
        Bordi.applica(this, radice)
        disegna()
    }

    private fun disegna() {
        contenitore.removeAllViews()
        contenitore.addView(testo("Prova codici", 24f, grassetto = true))
        contenitore.addView(testo(
            "Punta il telefono verso la TV e premi \"Prova\". Quando la TV reagisce, " +
            "premi \"Usa questo\": il telecomando userà quel codice.", 15f))

        contenitore.addView(testo("Frequenza infrarossi", 19f, grassetto = true))
        contenitore.addView(testo("Cambiala solo se nessun tasto funziona. Normale: 38 kHz.", 14f))
        val rigaFreq = riga()
        for (f in intArrayOf(36000, 38000, 40000)) {
            rigaFreq.addView(bottone("${f / 1000} kHz", scelto = impostazioni.frequenza == f) {
                impostazioni.frequenza = f
                ir.frequenza = f
                disegna()
            })
        }
        contenitore.addView(rigaFreq)

        for (tasto in Codici.Tasto.entries) {
            contenitore.addView(testo(tasto.etichetta, 19f, grassetto = true))
            tasto.varianti.forEachIndexed { i, variante ->
                val scelto = impostazioni.indiceScelto(tasto) == i
                val r = riga()
                r.addView(testo((if (scelto) "✓ " else "") + variante.nome, 15f).apply {
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f)
                })
                r.addView(bottone("Prova") {
                    it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    if (!ir.invia(variante.codice)) avvisa("Infrarosso non disponibile")
                })
                r.addView(bottone("Usa questo", scelto = scelto) {
                    impostazioni.scegli(tasto, i)
                    avvisa("${tasto.etichetta}: uso \"${variante.nome}\"")
                    disegna()
                })
                contenitore.addView(r)
            }
        }
    }

    private fun avvisa(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun riga() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun testo(t: String, size: Float, grassetto: Boolean = false) = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(Color.parseColor("#F2F2F2"))
        if (grassetto) {
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(6))
        } else {
            setPadding(0, dp(4), 0, dp(4))
        }
    }

    private fun bottone(t: String, scelto: Boolean = false, azione: (android.view.View) -> Unit) =
        Button(this).apply {
            text = t
            isAllCaps = false
            setTextColor(Color.parseColor("#F2F2F2"))
            setBackgroundResource(if (scelto) R.drawable.tasto_ok_rett else R.drawable.tasto)
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
            setOnClickListener(azione)
        }
}
