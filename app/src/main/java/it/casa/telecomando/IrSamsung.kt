package it.casa.telecomando

import android.content.Context
import android.hardware.ConsumerIrManager

/**
 * Invia codici infrarossi nel protocollo Samsung (32 bit),
 * quello usato dai televisori Samsung come la LE32D450.
 */
class IrSamsung(context: Context) {

    private val ir = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    val disponibile: Boolean get() = ir?.hasIrEmitter() == true

    /** Frequenza portante in Hz (le TV Samsung usano 38 kHz). */
    var frequenza: Int = 38000

    /** Restituisce false se il telefono non ha l'infrarosso. */
    fun invia(codice: Long): Boolean {
        val manager = ir ?: return false
        if (!manager.hasIrEmitter()) return false
        manager.transmit(frequenza, schema(codice))
        return true
    }

    companion object {
        private const val INTESTAZIONE = 4500
        private const val IMPULSO = 560
        private const val PAUSA_UNO = 1690
        private const val PAUSA_ZERO = 560

        /** Durate in microsecondi: acceso, spento, acceso, spento... */
        fun schema(codice: Long): IntArray {
            val durate = ArrayList<Int>(68)
            durate += INTESTAZIONE
            durate += INTESTAZIONE
            for (i in 31 downTo 0) {
                val bit = (codice shr i) and 1L
                durate += IMPULSO
                durate += if (bit == 1L) PAUSA_UNO else PAUSA_ZERO
            }
            durate += IMPULSO
            return durate.toIntArray()
        }
    }
}
