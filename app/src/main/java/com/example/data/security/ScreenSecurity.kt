package com.example.data.security

import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Prevents screenshots and screen recording on Compose screens containing
 * sensitive content (ID verification, payment details, recovery codes, etc.).
 *
 * Usage:
 *   SecureScreen {
 *       // sensitive content here
 *   }
 */
@Composable
fun SecureScreen(content: @Composable () -> Unit) {
    val context = LocalContext.current
    DisposableEffect(context) {
        if (context is Activity) {
            context.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (context is Activity) {
                context.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }
    content()
}

/**
 * Call this when navigating to a sensitive screen to block screenshots
 * immediately without Compose composition.
 */
fun blockScreenshots(activity: Activity) {
    activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
}

/**
 * Call this when leaving a sensitive screen to re-enable screenshots.
 */
fun allowScreenshots(activity: Activity) {
    activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
}
