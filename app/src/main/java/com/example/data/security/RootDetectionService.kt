package com.example.data.security

import android.content.Context
import android.content.pm.PackageManager
import java.io.File

/**
 * Root detection for Android devices.
 *
 * Rooted devices can extract encryption keys, intercept network traffic, and
 * bypass app controls. This service detects common root indicators so the app
 * can restrict sensitive features (deals, withdrawals, ID verification).
 *
 * False positives are possible on custom ROMs. When in doubt, warn the user
 * rather than hard-blocking.
 */
object RootDetectionService {

    private val rootPackages = listOf(
        "com.noshufou.android.su", "com.noshufou.android.su.elite",
        "com.koushikdutta.superuser", "com.thirdparty.superuser",
        "com.yellowes.su", "com.topjohnwu.magisk", "com.zachspong.temprootremove",
        "com.amphoras.hidemyroot", "com.amphoras.hidemyroot.adfree",
        "com.formyhm.hideroot", "com.davideamadei.rootmanager",
        "com.adamvilla.rootmanager", "com.jmfapps.rootmanager"
    )

    private val suPaths = listOf(
        "/system/bin/su", "/system/xbin/su", "/system/sbin/su", "/sbin/su",
        "/system/bin/failsafe/su", "/data/local/su", "/data/local/bin/su",
        "/data/local/xbin/su", "/app/bin/su", "/system/sd/xbin/su",
        "/system/bin/failsafe/su", "/data/local/su", "/system/bin/.ext/.su"
    )

    /**
     * Returns true if the device appears to be rooted.
     */
    fun isDeviceRooted(context: Context): Boolean {
        return checkSuBinaries() ||
               checkRootManagementApps(context) ||
               checkBuildTags() ||
               checkRootCloakingApps(context)
    }

    private fun checkSuBinaries(): Boolean {
        return suPaths.any { File(it).exists() }
    }

    private fun checkRootManagementApps(context: Context): Boolean {
        val pm = context.packageManager
        return rootPackages.any { pkg ->
            try {
                pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES) != null
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
        }
    }

    private fun checkBuildTags(): Boolean {
        val tags = android.os.Build.TAGS
        return tags != null && tags.contains("test-keys")
    }

    private fun checkRootCloakingApps(context: Context): Boolean {
        val pm = context.packageManager
        val cloakingPackages = listOf(
            "com.devadvance.rootcloak", "com.devadvance.rootcloakplus",
            "com.zachspong.temprootremove", "com.amphoras.hidemyroot"
        )
        return cloakingPackages.any { pkg ->
            try {
                pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES) != null
            } catch (e: PackageManager.NameNotFoundException) {
                false
            }
        }
    }
}
