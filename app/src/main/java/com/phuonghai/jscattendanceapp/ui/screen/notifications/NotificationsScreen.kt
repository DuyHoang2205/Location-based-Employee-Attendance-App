//package com.phuonghai.jscattendanceapp.ui.screen.notifications
//
//import android.Manifest
//import android.content.pm.PackageManager
//import android.os.Build
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.outlined.Notifications
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.runtime.saveable.rememberSaveable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.core.content.ContextCompat
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewmodel.compose.viewModel
//import java.text.DateFormat
//import java.util.*
//
//data class AppNotification(
//    val id: String = UUID.randomUUID().toString(),
//    val title: String,
//    val message: String,
//    val time: Long = System.currentTimeMillis()
//)
//
//class NotificationsViewModel : ViewModel() {
//    val items = mutableStateListOf<AppNotification>()
//    fun addLocal(title: String, msg: String) {
//        items.add(0, AppNotification(title = title, message = msg))
//    }
//}
//
//@Composable
//fun NotificationsScreen(vm: NotificationsViewModel = viewModel()) {
//    val ctx = LocalContext.current
//
//    // ====== MASTER TOGGLE (on/off) ======
//    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }
//
//    // ====== Permission handling (Android 13+) ======
//    val is33Plus = Build.VERSION.SDK_INT >= 33
//    var hasNotifPermission by remember {
//        mutableStateOf(
//            !is33Plus || ContextCompat.checkSelfPermission(
//                ctx, Manifest.permission.POST_NOTIFICATIONS
//            ) == PackageManager.PERMISSION_GRANTED
//        )
//    }
//    val permissionLauncher = rememberLauncherForActivityResult(
//        ActivityResultContracts.RequestPermission()
//    ) { granted -> hasNotifPermission = granted }
//    val needsPermission = is33Plus && !hasNotifPermission
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        verticalArrangement = Arrangement.spacedBy(12.dp)
//    ) {
//        // Header row: title, toggle, enable-permission, send-test
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(8.dp),
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Notifications", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
//
//            // On/Off toggle
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                Text("On", style = MaterialTheme.typography.labelLarge)
//                Spacer(Modifier.width(6.dp))
//                Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
//            }
//
//            // Ask permission only when enabled & needed
//            if (notificationsEnabled && needsPermission) {
//                OutlinedButton(onClick = {
//                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
//                }) { Text("Enable") }
//            }
//
//            Button(onClick = {
//                val title = "Hello"
//                val msg = "This is a test notification"
//
//                // Always add to in-app list so user can "see" it here
//                vm.addLocal(title, msg)
//
//                // Only post a system notification when enabled
//                if (notificationsEnabled) {
//                    if (needsPermission) {
//                        // request permission on demand
//                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
//                    } else {
//                        Notifier.notify(ctx, title, msg)
//                    }
//                }
//            }) { Text("Send test") }
//        }
//
//        if (vm.items.isEmpty()) {
//            AssistChip(
//                onClick = { /* no-op */ },
//                label = { Text(if (notificationsEnabled) "No notifications yet" else "Notifications are OFF") },
//                leadingIcon = { Icon(Icons.Outlined.Notifications, contentDescription = null) }
//            )
//        }
//
//        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//            items(vm.items, key = { it.id }) { n ->
//                NotificationRow(n)
//            }
//        }
//    }
//}
//
//@Composable
//private fun NotificationRow(n: AppNotification) {
//    OutlinedCard {
//        ListItem(
//            headlineContent = { Text(n.title) },
//            supportingContent = {
//                val time = remember(n.time) {
//                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(n.time))
//                }
//                Text("${n.message}\n$time")
//            }
//        )
//    }
//}
