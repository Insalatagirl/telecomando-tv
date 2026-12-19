package it.casa.telecomando

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var ir: IrSamsung
    private lateinit var impostazioni: Impostazioni
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Bordi.applica(this, findViewById(R.id.radice))
        ir = IrSamsung(this)
        impostazioni = Impostazioni(this)

        tasto(R.id.accensione) { Codici.ACCENSIONE }
        tasto(R.id.sorgente) { impostazioni.codice(Codici.Tasto.SORGENTE) }
        tasto(R.id.muto) { impostazioni.codice(Codici.Tasto.MUTO) }
        tasto(R.id.menu) { impostazioni.codice(Codici.Tasto.MENU) }
        tasto(R.id.indietro) { impostazioni.codice(Codici.Tasto.INDIETRO) }
        tasto(R.id.info) { Codici.INFO }
        tasto(R.id.esci) { Codici.ESCI }
        tasto(R.id.tools) { Codici.TOOLS }
        tasto(R.id.guida) { Codici.GUIDA }
        tasto(R.id.precedente) { Codici.CANALE_PRECEDENTE }
        tasto(R.id.ok) { Codici.OK }

        // Tenendo premuti questi tasti il comando si ripete.
        tastoRipetuto(R.id.volume_su, Codici.VOLUME_SU)
        tastoRipetuto(R.id.volume_giu, Codici.VOLUME_GIU)
        tastoRipetuto(R.id.canale_su, Codici.CANALE_SU)
        tastoRipetuto(R.id.canale_giu, Codici.CANALE_GIU)
        tastoRipetuto(R.id.su, Codici.SU)
        tastoRipetuto(R.id.giu, Codici.GIU)
        tastoRipetuto(R.id.sinistra, Codici.SINISTRA)
        tastoRipetuto(R.id.destra, Codici.DESTRA)

        val numeri = intArrayOf(R.id.n0, R.id.n1, R.id.n2, R.id.n3, R.id.n4,
            R.id.n5, R.id.n6, R.id.n7, R.id.n8, R.id.n9)
        numeri.forEachIndexed { i, id -> tasto(id) { Codici.NUMERI[i] } }

        findViewById<View>(R.id.prova_codici).setOnClickListener {
            startActivity(Intent(this, ProvaCodiciActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        ir.frequenza = impostazioni.frequenza
        val avviso = findViewById<TextView>(R.id.avviso)
        if (!ir.disponibile) {
            avviso.text = "Questo telefono non ha il trasmettitore a infrarossi, quindi non può comandare la TV."
            avviso.visibility = View.VISIBLE
        } else {
            avviso.visibility = View.GONE
        }
    }

    private fun invia(v: View, codice: Long) {
        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        ir.invia(codice)
    }

    private fun tasto(id: Int, codice: () -> Long) {
        findViewById<View>(id).setOnClickListener { invia(it, codice()) }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun tastoRipetuto(id: Int, codice: Long) {
        val vista = findViewById<View>(id)
        val ripeti = object : Runnable {
            override fun run() {
                ir.invia(codice)
                handler.postDelayed(this, 150)
            }
        }
        vista.setOnTouchListener { v, evento ->
            when (evento.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.isPressed = true
                    invia(v, codice)
                    handler.postDelayed(ripeti, 450)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.isPressed = false
                    handler.removeCallbacks(ripeti)
                    if (evento.action == MotionEvent.ACTION_UP) v.performClick()
                }
            }
            true
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacksAndMessages(null)
    }
}
