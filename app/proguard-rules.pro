# kotlinx.serialization: mantém serializers gerados das classes @Serializable
-keepattributes *Annotation*, InnerClasses
-keepclassmembers @kotlinx.serialization.Serializable class com.periodicexplorer.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class com.periodicexplorer.** {
    kotlinx.serialization.KSerializer serializer(...);
}
