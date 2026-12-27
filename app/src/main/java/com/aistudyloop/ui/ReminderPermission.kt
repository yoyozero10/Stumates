package com.aistudyloop.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private const val REMINDER_ON = "Đã bật nhắc học, khoảng 20:00 mỗi ngày."
private const val REMINDER_DENIED = "Chưa được cấp quyền thông báo. Có thể bật lại trong Cài đặt Android."

/** The reminder switch: [message] tells the learner how the last [request] went. */
class ReminderPermission(val message: String?, val request: () -> Unit)

/** Asks for the notification permission where Android needs it, then calls [onGranted]. */
@Composable
fun rememberReminderPermission(onGranted: () -> Unit): ReminderPermission {
    var message by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onGranted()
        message = if (granted) REMINDER_ON else REMINDER_DENIED
    }
    return ReminderPermission(message) {
        if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else { onGranted(); message = REMINDER_ON }
    }
}
