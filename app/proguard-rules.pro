# Conservative ProGuard/R8 keep rules for SmartFinancePlanner.
# Purpose: keep reflection-sensitive and framework-integrated classes/entries intact
# while still letting R8 minify/shrink the rest of the app.
# NOTE: rules intentionally permissive to avoid runtime crashes; minimal optimisation.

# ---------- Kotlin ----------
-keep class kotlin.** { *; }
-keep class kotlin.reflect.** { *; }
-keep class kotlin.jvm.internal.** { *; }
# Keep Kotlin metadata so reflection/metadata lookups work.
-keepattributes *Annotation*,InnerClasses,EnclosingMethod,Signature,OptionalAnnotation
-dontoptimize
-dontwarn kotlin.**

# ---------- Jetpack Compose ----------
# Compose uses metadata + annotations for compiler/inspector reflection.
-keep class androidx.compose.** { *; }
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.material.** { *; }
-keep class androidx.compose.material3.** { *; }
-keep class androidx.lifecycle.** { *; }
# Keep @Composable generated classes and composable metadata.
-keepclassmembers class androidx.compose.** { @androidx.compose.runtime.Composable *; }
-dontwarn androidx.compose.**

# ---------- Hilt / DI ----------
# Hilt generates components/modules/adapters; keep them and generated code so
# runtime injection and generated bindings resolve correctly.
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keep class hilt.** { *; }
-keep class com.smartfinance.planner.di.** { *; }
-keep class * extends dagger.hilt.** { *; }
# Keep all Hilt-generated components/modules/adapters/bindings and the annotation
# processing output so runtime injection resolves without reflection edge cases.
-keep class dagger.hilt.** { *; }
-keep class * implements dagger.hilt.internal.** { *; }
-dontwarn dagger.**
-dontwarn hilt.**
-keepclassmembers enum * { public static **[] values(); public static ** valueOf(java.lang.String); }

# ---------- Room / SQLite ----------
# Room keeps entities/DAOs/converters and generated AppDatabase; schema fields are
# reflected/queried by name so they must not be shrunk or renamed.
-keep class com.smartfinance.planner.data.local.entity.** { *; }
-keep class com.smartfinance.planner.data.local.dao.** { *; }
-keep class com.smartfinance.planner.data.local.database.** { *; }
-keep class androidx.room.** { *; }
-keepclassmembers class com.smartfinance.planner.data.local.entity.** {
    *;
}
-keep class * extends androidx.room.RoomDatabase { *; }
# Keep converters registered in the database builder.
-keep class * implements androidx.room.TypeConverter { *; }
-keepattributes Signature
-dontwarn androidx.room.**

# ---------- Serialization / backups (JSON) ----------
# Backup JSON serialization via reflection/gson needs class names preserved.
-keep class com.smartfinance.planner.domain.backup.** { *; }
-keep class com.smartfinance.planner.data.export.** { *; }
-dontwarn com.google.gson.**

# ---------- General ----------
# Keep debug-friendly stack traces minimal-surprise but preserve model classes
# used by the planner (already covered above). Keep default exception stack traces.
-keepattributes *Annotation*
-dontwarn androidx.**
# ---------- Gson TypeToken / model protection (R8 TypeToken launch crash fix) ----------
# The crash was an anonymous TypeToken subclass whose generic signature R8 stripped,
# causing IllegalStateException on app launch. We now use TypeToken.getParameterized
# (no anonymous subclass). Keep the model + Gson reflection surface explicitly so any
# future TypeToken/parameterized use cannot be shrunk out of existence.
-keep class com.smartfinance.planner.domain.planner.model.SelectedItemQty { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod
-dontwarn com.google.gson.**
