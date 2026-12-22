package it.casa.telecomando

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout

/**
 * Contenitore che fa stare sempre tutto il telecomando nello spazio visibile:
 * se il telefono è più basso del telecomando (per esempio con la barra dei
 * tre tasti fissa), rimpicciolisce il contenuto invece di farlo finire sotto la barra.
 */
class AdattaSchermo @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val larghezza = MeasureSpec.getSize(widthMeasureSpec)
        val altezza = MeasureSpec.getSize(heightMeasureSpec)
        val interna = larghezza - paddingLeft - paddingRight
        val figlio = if (childCount > 0) getChildAt(0) else null
        figlio?.measure(
            MeasureSpec.makeMeasureSpec(interna, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        setMeasuredDimension(larghezza, altezza)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val figlio: View = (if (childCount > 0) getChildAt(0) else null) ?: return
        val disponibile = (b - t) - paddingTop - paddingBottom
        val alto = figlio.measuredHeight
        val largo = figlio.measuredWidth
        val scala = if (alto > disponibile && alto > 0) disponibile.toFloat() / alto else 1f
        val spazio = disponibile - (alto * scala).toInt()
        val sopra = paddingTop + spazio / 2
        figlio.layout(paddingLeft, sopra, paddingLeft + largo, sopra + alto)
        figlio.pivotX = largo / 2f
        figlio.pivotY = 0f
        figlio.scaleX = scala
        figlio.scaleY = scala
    }
}
