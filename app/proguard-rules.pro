# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Users\Vanshika\AppData\Local\Android\Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# Room Database Proguard Rules
-keepclassmembers class * extends androidx.room.RoomDatabase {
    static <fields>;
    <init>();
}
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Dagger / Hilt
-keep class * extends dagger.hilt.internal.GeneratedComponent
-keep class * extends dagger.hilt.internal.GeneratedComponentManager
-keepnames class com.aura.habittracker.**

# Kotlin Serialization / Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontnote kotlinx.serialization.SerializationKt

# Data Models Keep Rules
-keep class com.aura.habittracker.domain.model.** { *; }
-keep class com.aura.habittracker.data.local.entity.** { *; }
-keepclassmembers class com.aura.habittracker.domain.model.** { *; }

# Compose Keep Rules
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
    androidx.compose.runtime.RecomposeScopeImpl *;
}
