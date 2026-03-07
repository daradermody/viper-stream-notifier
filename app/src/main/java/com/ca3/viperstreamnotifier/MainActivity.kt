@file:OptIn(ExperimentalMaterial3Api::class)

package com.ca3.viperstreamnotifier

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ca3.viperstreamnotifier.ui.theme.ViperStreamNotifierTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val CHANNEL_ID = "ViperStreamNotificationChannel"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createNotificationChannel()
        setContent { App() }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Viper is streaming", NotificationManager.IMPORTANCE_HIGH)
        channel.description = "Displays a notification when Francis Higgins starts streaming"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}

@Composable
fun App() {
    ViperStreamNotifierTheme {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(text = "Viper Notifier", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(start = 32.dp, end = 32.dp, top = 64.dp, bottom = 32.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Content()
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun Content() {
    val context = LocalContext.current
    val postNotificationsPermissionState = rememberPermissionState("android.permission.POST_NOTIFICATIONS")
    var notificationListeningGranted by remember { mutableStateOf(NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)) }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    LaunchedEffect(lifecycleState) {
        if (lifecycleState == Lifecycle.State.RESUMED) {
            notificationListeningGranted = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        }
    }

    Column {
        Text(
            text = "This app listens for notifications from YouTube and alerts you when Francis Higgins starts streaming. Make sure you get " +
                    "alerts from his YouTube channel and that you've granted permissions using the buttons below.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.size(20.dp))

        PostNotificationsPermissionButton(permissionState = postNotificationsPermissionState)
        NotificationListenerPermissionButton(isGranted = notificationListeningGranted)
        Spacer(modifier = Modifier.size(20.dp))

        Text(
            text = "Swiping the notification or locking the screen will stop the alert.",
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }

    Column {
        FrancisHigginsYouTubeButton()
        AppNotificationSettingsButton()
        TriggerTestNotificationButton(enabled = postNotificationsPermissionState.status.isGranted && notificationListeningGranted)
    }
}

@Composable
fun FrancisHigginsYouTubeButton() {
    val context = LocalContext.current
    TextButton(
        onClick = {
            val channelId = "UCwDf5MzuhJlo7dtSPOlXkXA"
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, "vnd.youtube://channel/$channelId".toUri()))
            } catch (e: ActivityNotFoundException) {
                context.startActivity(Intent(Intent.ACTION_VIEW, "https://www.youtube.com/channel/$channelId".toUri()))
            }
        },
    ) {
        Text(text = "Francis Higgins' YouTube channel")
    }
}

@Composable
fun AppNotificationSettingsButton() {
    val context = LocalContext.current
    TextButton(
        onClick = {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            context.startActivity(intent)
        }
    ) {
        Text(text = "Notification settings")
    }
}

@Composable
fun TriggerTestNotificationButton(enabled: Boolean) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }

    fun triggerNotification() {
        loading = true
        val intent = Intent(context, UserAlerterService::class.java)
        intent.putExtra("streamId", "18cRTj7AXNU")
        context.startForegroundService(intent)
        coroutineScope.launch {
            delay(1000)
            loading = false
        }
    }

    TextButton(
        enabled = !loading && enabled,
        onClick = { triggerNotification() }
    ) {
        Text(text = if (loading) "Loading..." else "Trigger test notification")
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PostNotificationsPermissionButton(permissionState: PermissionState) {
    val context = LocalContext.current
    val isGranted = permissionState.status.isGranted

    PermissionButton(
        isGranted = isGranted,
        text = if (isGranted) "Notification permission granted" else "Grant notification permission",
        onClick = {
            if (isGranted) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                context.startActivity(intent)
            } else {
                permissionState.launchPermissionRequest()
            }
        }
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun NotificationListenerPermissionButton(isGranted: Boolean) {
    val context = LocalContext.current
    PermissionButton(
        isGranted = isGranted,
        text = if (isGranted) "Notification listening permission granted" else "Grant notification listening permission",
        onClick = {
            if (!isGranted) {
                Toast.makeText(context, "Find \"Viper Stream Notifier\" in the list and enable it.", Toast.LENGTH_LONG).show()
            }
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    )
}

@Composable
fun PermissionButton(isGranted: Boolean, text: String, onClick: () -> Unit) {
    Button(
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isGranted) {
                androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            } else {
                androidx.compose.material3.MaterialTheme.colorScheme.primary
            }
        ),
        onClick = { onClick() }
    ) {
        Text(
            text = text,
            color = if (isGranted) {
                androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            } else {
                androidx.compose.material3.MaterialTheme.colorScheme.background
            }
        )
    }

}