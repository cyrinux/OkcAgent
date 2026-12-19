package org.ddosolitary.okcagent

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/**
 * Since targetSdk 35 activities are drawn edge-to-edge, so the app bar and content have to
 * pad themselves away from the status/navigation bars and display cutouts.
 */
fun applySystemBarInsets(appBar: View, content: View) {
	val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
	val contentStart = content.paddingStart
	val contentEnd = content.paddingEnd
	val contentBottom = content.paddingBottom
	ViewCompat.setOnApplyWindowInsetsListener(appBar) { v, insets ->
		val bars = insets.getInsets(types)
		v.updatePadding(left = bars.left, top = bars.top, right = bars.right)
		insets
	}
	ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->
		val bars = insets.getInsets(types)
		v.updatePadding(
			left = contentStart + bars.left,
			right = contentEnd + bars.right,
			bottom = contentBottom + bars.bottom,
		)
		insets
	}
}
