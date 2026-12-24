# Kolab ProGuard Rules
# Add project specific ProGuard rules here.

# Android Support Libraries
-keep class androidx.appcompat.widget.** { *; }
-keep class androidx.recyclerview.widget.** { *; }
-keep class androidx.fragment.app.** { *; }

# Jetpack Compose
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.material3.** { *; }
-keep class androidx.compose.foundation.** { *; }

# ExoPlayer (Media3)
-keep class androidx.media3.** { *; }
-keep class androidx.media3.common.** { *; }
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.ui.** { *; }
-keep class androidx.media3.datasource.** { *; }
-keep class androidx.media3.decoder.** { *; }
-keep class androidx.media3.extractor.** { *; }
-keep class androidx.media3.source.** { *; }
-keep class androidx.media3.common.util.** { *; }

# FFmpeg-kit
-keep class com.arthenica.ffmpegkit.** { *; }
-keep class com.arthenica.ffmpegkit.config.** { *; }

# Room
-keep class androidx.room.** { *; }
-keep class com.example.data.local.** { *; }

# Coil (image loading)
-keep class coil.** { *; }

# Firebase Messaging
-keep class com.google.firebase.messaging.** { *; }
-keep class com.google.firebase.iid.** { *; }

# Sentry
-keep class io.sentry.** { *; }

# OKHttp
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

# Retrofit
-keep class retrofit2.** { *; }

# Gson
-keep class com.google.gson.** { *; }

# AndroidX Security
-keep class androidx.security.crypto.** { *; }

# Prevent obfuscation of model classes
-keep class com.example.data.** { *; }
-keep class com.kolab.data.** { *; }

# Keep native libraries
-keeplibswithmodes
-keep class org.bytedeco.** { *; }

# Allow JNI
-keepclasseswithmembers class * {
    native <methods>;
}
