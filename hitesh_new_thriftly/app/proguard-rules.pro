# Add project specific ProGuard rules here.
-keep class com.thriftly.shoes.models.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
# Firebase
-keep class com.google.firebase.** { *; }
# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
