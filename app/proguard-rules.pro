# kotlinx.serialization: mantém serializers gerados das classes @Serializable
-keepattributes *Annotation*, InnerClasses
-keepclassmembers @kotlinx.serialization.Serializable class br.com.ddmsoftware.periodictableexplorer.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class br.com.ddmsoftware.periodictableexplorer.** {
    kotlinx.serialization.KSerializer serializer(...);
}
