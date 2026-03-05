@file:OptIn(ExperimentalMaterial3Api::class)

package com.ca3.viperstreamnotifier

import android.app.NotificationChannel
import android.app.NotificationManager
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
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ca3.viperstreamnotifier.ui.theme.ViperStreamNotifierTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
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
                    .padding(start = 32.dp, end = 32.dp, bottom = 100.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Content()
            }
        }
    }
}

@Composable
fun Content() {
    var loading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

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

    Button(
        modifier = Modifier
            .height(60.dp)
            .fillMaxWidth(),
        enabled = !loading,
        onClick = { triggerNotification() }
    ) {
        Text(
            fontSize = 18.sp,
            text = if (loading) "Loading..." else "Trigger notification"
        )
    }

    TextButton(onClick = {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        context.startActivity(intent)
    }) {
        Text(text = "Notification settings")
    }

    Spacer(modifier = Modifier.size(100.dp))

    PostNotificationsPermissionButton()
    NotificationListenerPermissionButton()
}


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PostNotificationsPermissionButton() {
    val context = LocalContext.current
    val postNotificationsPermissionState = rememberPermissionState("android.permission.POST_NOTIFICATIONS")
    val isGranted = postNotificationsPermissionState.status.isGranted

    PermissionButton(
        isGranted = isGranted,
        text = if (isGranted) "Notification permission granted" else "Grant notification permission",
        onClick = {
            if (isGranted) {
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                context.startActivity(intent)
            } else {
                postNotificationsPermissionState.launchPermissionRequest()
            }
        }
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun NotificationListenerPermissionButton() {
    val context = LocalContext.current
    var isGranted by remember { mutableStateOf(NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)) }

    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    LaunchedEffect(lifecycleState) {
        if (lifecycleState == Lifecycle.State.RESUMED) {
            isGranted = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        }
    }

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