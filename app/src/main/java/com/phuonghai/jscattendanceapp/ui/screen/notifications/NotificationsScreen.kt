package com.phuonghai.jscattendanceapp.ui.screen.notifications

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.phuonghai.jscattendanceapp.ui.screen.notifications.Notifier
import java.text.DateFormat
import java.util.*

data class AppNotification(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val time: Long = System.currentTimeMillis()
)

class NotificationsViewModel : ViewModel() {
    val items = mutableStateListOf<AppNotification>()

    fun addLocal(title: String, msg: String) {
        items.add(0, AppNotification(title = title, message = msg))
    }
}

@Composable
fun NotificationsScreen(vm: NotificationsViewModel = viewModel()) {
    val ctx = LocalContext.current

    // Android 13+ permission (POST_NOTIFICATIONS)
    val needsPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no-op */ }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Notifications", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            if (Build.VERSION.SDK_INT >= 33 && needsPermission) {
                OutlinedButton(onClick = {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text("Enable") }
            }
            Button(onClick = {
                val title = "Hello"
                val msg = "This is a test notification"
                vm.addLocal(title, msg)
                Notifier.notify(ctx, title, msg)
            }) { Text("Send test") }
        }

        if (vm.items.isEmpty()) {
            AssistChip(
                onClick = { /* no-op */ },
                label = { Text("No notifications yet") },
                leadingIcon = { Icon(Icons.Outlined.Notifications, contentDescription = null) }
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.items, key = { it.id }) { n ->
                NotificationRow(n)
            }
        }
    }
}

@Composable
private fun NotificationRow(n: AppNotification) {
    OutlinedCard {
        ListItem(
            headlineContent = { Text(n.title) },
            supportingContent = {
                val time = remember(n.time) {
                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(n.time))
                }
                Text("${n.message}\n$time")
            }
        )
    }
}
