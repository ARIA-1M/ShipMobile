# Сохраняем аннотации и метаданные
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Kotlin
-keep class kotlin.Metadata { *; }

# Сохраняем классы, используемые через сериализацию
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# Retrofit
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepattributes AnnotationDefault

# Сохраняем имена моделей, если они используются через reflection
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# Предупреждения о необязательных метаданных
-dontwarn javax.annotation.**