# Nimma-Guru — release / R8 rules (Firebase, Play Services, Glide, Kotlin, Parcelize)

# Preserve stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- Kotlin ---
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.reflect.jvm.internal.**
-keepclassmembers class **$WhenMappings {
    <fields>;
}

# --- Kotlin Parcelize ---
-keep @kotlinx.parcelize.Parcelize class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-keep class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# --- Coroutines (Play Services tasks bridge) ---
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**

# --- Firebase & Google Play Services ---
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class com.google.android.gms.internal.** { *; }

# Firebase Auth / Firestore / Storage — keep app model classes
-keep class com.nimmaguru.app.models.** { *; }

# --- Glide ---
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
    *** rewind(...);
}
-dontwarn com.bumptech.glide.**

# --- Lottie ---
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# --- AndroidX / Material (avoid stripping theme / view constructors) ---
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# --- Keep Application ---
-keep class com.nimmaguru.app.NimmaGuruApp { <init>(); }

# --- Activities (avoid stripping Activity names used from manifest / navigation) ---
-keep class com.nimmaguru.app.activities.** { *; }
