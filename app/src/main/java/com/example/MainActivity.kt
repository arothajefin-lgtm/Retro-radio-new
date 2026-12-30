package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RadioViewModel
import com.example.ui.RetroRadioScreen
import com.example.ui.theme.CreamLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSection
import com.example.ui.theme.RetroRadioTheme
import com.example.ui.theme.RetroSerifFontFamily
import com.example.ui.theme.WalnutDark
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdateInstaller
import com.example.update.AvailableUpdate
import com.example.update.DownloadStartResult

class MainActivity : ComponentActivity() {
    private val updateInstaller by lazy { AppUpdateInstaller(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            RetroRadioTheme {
                val viewModel: RadioViewModel = viewModel()
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current
                var availableUpdate by remember { mutableStateOf<AvailableUpdate?>(null) }

                // Request notification permission on Android 13+ so background media controls appear in notification shade
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                    onResult = {}
                )
                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

                    // Check GitHub Releases for a newer version once per session on a background thread
                    if (!hasCheckedForUpdate) {
                        hasCheckedForUpdate = true
                        availableUpdate = AppUpdateChecker.checkForUpdate()
                    }
                }

                // Pause UI VU metering immediately when app is backgrounded to eliminate background CPU/battery drain
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_START -> viewModel.setUiVisible(true)
                            Lifecycle.Event.ON_STOP -> viewModel.setUiVisible(false)
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                RetroRadioScreen(viewModel = viewModel)

                availableUpdate?.let { update ->
                    AlertDialog(
                        onDismissRequest = { availableUpdate = null },
                        containerColor = CreamLight,
                        titleContentColor = InkDark,
                        textContentColor = InkSection,
                        title = {
                            Text(
                                text = stringResource(R.string.update_dialog_title),
                                fontFamily = RetroSerifFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.update_dialog_message),
                                fontFamily = RetroSerifFontFamily
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    when (updateInstaller.startDownload(update)) {
                                        is DownloadStartResult.Started -> {
                                            availableUpdate = null
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.update_toast_downloading),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }

                                        DownloadStartResult.NeedsInstallPermission -> {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.update_toast_permission_needed),
                                                Toast.LENGTH_LONG
                                            ).show()
                                            runCatching {
                                                startActivity(updateInstaller.createUnknownSourcesSettingsIntent())
                                            }
                                        }

                                        is DownloadStartResult.Failed -> {
                                            availableUpdate = null
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.update_toast_failed),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("update_confirm_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.update_action_update),
                                    fontFamily = RetroSerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = WalnutDark
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { availableUpdate = null },
                                modifier = Modifier.testTag("update_later_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.update_action_later),
                                    fontFamily = RetroSerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = InkSection
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        updateInstaller.unregisterReceiver()
        super.onDestroy()
    }

    companion object {
        private var hasCheckedForUpdate: Boolean = false
    }
}
