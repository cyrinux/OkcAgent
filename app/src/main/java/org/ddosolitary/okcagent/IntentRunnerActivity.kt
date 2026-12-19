package org.ddosolitary.okcagent

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.lifecycle.ViewModel

class IntentRunnerActivity : AppCompatActivity() {
	companion object {
		const val ACTION_RUN_PENDING_INTENT = "org.ddosolitary.okcagent.action.RUN_PENDING_INTENT"
		const val ACTION_FINISH = "org.ddosolitary.okcagent.action.FINISH"
		const val EXTRA_API_INTENT = "org.ddosolitary.okcagent.extra.API_INTENT"
		const val EXTRA_CALLBACK_INTENT = "org.ddosolitary.okcagent.extra.CALLBACK_INTENT"
		const val EXTRA_RESULT_INTENT = "org.ddosolitary.okcagent.extra.RESULT_INTENT"
	}

	class RequestsViewModel : ViewModel() {
		var reqIntent: Intent? = null
	}

	private val vm: RequestsViewModel by viewModels()

	private val launcher = registerForActivityResult(
		ActivityResultContracts.StartIntentSenderForResult()
	) { result ->
		val res = if (result.resultCode == Activity.RESULT_OK) result.data else null
		vm.reqIntent?.let { sendCallback(it, res) }
		vm.reqIntent = null
		finish()
	}

	private fun sendCallback(reqIntent: Intent, result: Intent?) {
		val cbIntent = IntentCompat.getParcelableExtra(reqIntent, EXTRA_CALLBACK_INTENT, Intent::class.java)
			?: return
		startService(cbIntent.apply { putExtra(EXTRA_RESULT_INTENT, result) })
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_intent_runner)
		if (intent.action != ACTION_RUN_PENDING_INTENT) {
			finish()
			return
		}
		// Only launch once; after a configuration change the pending result is redelivered.
		if (savedInstanceState != null) return
		val apiIntent = IntentCompat.getParcelableExtra(intent, EXTRA_API_INTENT, PendingIntent::class.java)
		if (apiIntent == null) {
			finish()
			return
		}
		vm.reqIntent = intent
		launcher.launch(IntentSenderRequest.Builder(apiIntent.intentSender).build())
	}

	override fun onDestroy() {
		if (!isChangingConfigurations) {
			vm.reqIntent?.let { sendCallback(it, null) }
			vm.reqIntent = null
		}
		super.onDestroy()
	}
}
