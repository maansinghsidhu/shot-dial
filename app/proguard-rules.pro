-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,includedescriptorclasses class com.northfield.shotdial.domain.**$$serializer { *; }
-keepclassmembers class com.northfield.shotdial.domain.** {
    *** Companion;
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Play Billing Library v8
-keep class com.android.billingclient.** { *; }

# Firebase AI Logic & Firestore models
-keep class com.google.firebase.ai.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
}

# Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.shotdial.widget.** { *; }
