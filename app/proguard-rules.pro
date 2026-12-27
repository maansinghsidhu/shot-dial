-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization (R8 full mode)
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,includedescriptorclasses class com.northfield.shotdial.domain.**$$serializer { *; }
-keepclassmembers class * {
    *** Companion;
}
-keepclassmembers class com.northfield.shotdial.domain.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep @androidx.room.Entity class * { *; }
-dontwarn androidx.room.paging.**

# Play Billing Library v8
-keep class com.android.billingclient.** { *; }

# Firebase AI Logic, Firestore & Credential Manager
-keep class com.google.firebase.ai.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
}
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.shotdial.widget.** { *; }
