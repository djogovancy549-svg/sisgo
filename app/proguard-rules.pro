# Rules ProGuard & R8 untuk SISEKAR Aeramo (keamanan release & stabilitas serialisasi)

# Pertahankan model Moshi dan adapter hasil generate KSP
-keepattributes Signature,RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class com.example.data.model.** { *; }
-keep class com.example.data.model.**JsonAdapter { *; }
-keep class kotlin.Metadata { *; }

# Retrofit & OkHttp
-keepattributes *Annotation*,Exceptions
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# Hapus log debug/verbose pada build rilis agar tidak membocorkan info internal
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
