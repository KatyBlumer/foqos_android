package dev.ambitionsoftware.foqos

import android.content.Intent
import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.ambitionsoftware.foqos.ui.FoqosApp
import dev.ambitionsoftware.foqos.ui.theme.FoqosTheme
import dev.ambitionsoftware.foqos.ui.viewmodel.MainViewModel
import dev.ambitionsoftware.foqos.ui.viewmodel.MainViewModelFactory
import dev.ambitionsoftware.foqos.util.NFCManager

class MainActivity : ComponentActivity() {
    private lateinit var nfcManager: NFCManager
    private var viewModel: MainViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        nfcManager = NFCManager(this)

        setContent {
            FoqosTheme {
                val app = application as FoqosApplication
                val vm: MainViewModel = viewModel(
                    factory = MainViewModelFactory(app.database, application)
                )
                viewModel = vm

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FoqosApp(viewModel = vm, nfcManager = nfcManager)
                }
            }

            // Handle deep links
            LaunchedEffect(intent) {
                handleIntent(intent)
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { handleIntent(it) }
    }

    private fun handleIntent(intent: Intent) {
        when (intent.action) {
            NfcAdapter.ACTION_NDEF_DISCOVERED,
            NfcAdapter.ACTION_TAG_DISCOVERED -> {
                val tagData = nfcManager.readTag(intent)
                tagData?.let {
                    viewModel?.handleNfcTag(it)
                }
            }
            Intent.ACTION_VIEW -> {
                intent.data?.let { uri ->
                    val profileId = uri.lastPathSegment
                    profileId?.let {
                        viewModel?.handleDeepLink(it)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        nfcManager.enableForegroundDispatch()
    }

    override fun onPause() {
        super.onPause()
        nfcManager.disableForegroundDispatch()
    }
}
