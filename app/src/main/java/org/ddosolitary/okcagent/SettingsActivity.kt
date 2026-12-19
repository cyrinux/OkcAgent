package org.ddosolitary.okcagent

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		enableEdgeToEdge()
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_settings)
		applySystemBarInsets(findViewById(R.id.app_bar), findViewById(R.id.fragment_view_settings))
		setSupportActionBar(findViewById(R.id.toolbar))
	}
}
