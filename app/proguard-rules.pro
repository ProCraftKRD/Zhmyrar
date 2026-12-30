# R8 / ProGuard rules for Zhmyrar v2.0 (full mode optimization)

-allowaccessmodification
-overloadaggressively

# Keep only runtime-required metadata annotations and signatures
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault,Signature,InnerClasses

# Keep Room database, generated implementations, DAOs, and entities
-keep class com.procraftkrd.zhmyrar.data.local.AppDatabase* { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class com.procraftkrd.zhmyrar.data.local.Converters { *; }
-keep @androidx.room.Entity class com.procraftkrd.zhmyrar.data.model.** { *; }

# Strip Kotlin Intrinsics parameter-name string literals in release DEX
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void checkParameterIsNotNull(java.lang.Object, java.lang.String);
    public static void checkNotNullParameter(java.lang.Object, java.lang.String);
    public static void checkExpressionValueIsNotNull(java.lang.Object, java.lang.String);
    public static void checkNotNullExpressionValue(java.lang.Object, java.lang.String);
    public static void checkReturnedValueIsNotNull(java.lang.Object, java.lang.String);
    public static void checkNotNull(java.lang.Object, java.lang.String);
    public static void throwUninitializedPropertyAccessException(java.lang.String);
}

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int println(...);
}
