# Salahly R8 kuralları
# kotlinx.serialization: @Serializable sınıfların serializer'ları korunur.
-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
    static ** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class ** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class app.namaztakip.**$$serializer { *; }

# Manifest'te adı geçen alıcılar, servisler ve widget'lar R8 tarafından zaten korunur.
# Satır numaraları: çökme raporları okunabilsin.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
