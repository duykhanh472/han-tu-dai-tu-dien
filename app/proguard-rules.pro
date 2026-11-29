# Proguard Rules for Han Nôm Dictionary

# SQLDelight
-keep class com.hungngo.hannomdicts.data.db.** { *; }
-keep interface app.cash.sqldelight.** { *; }

# Google ML Kit Digital Ink
-keep class com.google.mlkit.vision.digitalink.** { *; }
-keep class com.google.mlkit.common.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Preserve Data Classes
-keep class com.hungngo.hannomdicts.data.model.** { *; }
