# Honours Solution ProGuard / R8 Hardening Rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# Preserve Firebase Firestore / Gson / Kotlin models annotated with @Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class com.example.data.model.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
