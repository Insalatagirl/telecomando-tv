package it.casa.telecomando

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.WindowInsets

/**
 * Disegna l'app a tutto schermo e sposta il contenuto quanto basta
 * per non finire sotto la fotocamera, la barra di stato o quella di navigazione.
 */
object Bordi {
    @Suppress("DEPRECATION")
    fun applica(activity: Activity, radice: View) {
        val window = activity.window
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
        } else {
            window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        }
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
        }
        val base = intArrayOf(radice.paddingLeft, radice.paddingTop, radice.paddingRight, radice.paddingBottom)
        radice.setOnApplyWindowInsetsListener { v, insets ->
            val l: Int; val t: Int; val r: Int; val b: Int
            if (Build.VERSION.SDK_INT >= 30) {
                val i = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                l = i.left; t = i.top; r = i.right; b = i.bottom
            } else {
                var cl = 0; var ct = 0; var cr = 0; var cb = 0
                if (Build.VERSION.SDK_INT >= 28) {
                    insets.displayCutout?.let {
                        cl = it.safeInsetLeft; ct = it.safeInsetTop; cr = it.safeInsetRight; cb = it.safeInsetBottom
                    }
                }
                l = maxOf(insets.systemWindowInsetLeft, cl)
                t = maxOf(insets.systemWindowInsetTop, ct)
                r = maxOf(insets.systemWindowInsetRight, cr)
                b = maxOf(insets.systemWindowInsetBottom, cb)
            }
            v.setPadding(base[0] + l, base[1] + t, base[2] + r, base[3] + b)
            insets
        }
        radice.requestApplyInsets()
    }
}
