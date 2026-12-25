# Keep kotlinx.serialization generated serializers for offline backup/DataStore
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.still.launcher.data.**$$serializer { *; }
-keepclassmembers class com.still.launcher.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.still.launcher.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
