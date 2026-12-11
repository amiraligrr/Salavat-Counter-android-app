# Salavat Counter
# Keep this file conservative: generated Room code, Compose runtime and Glance are kept by default rules.
-keepattributes *Annotation*, InnerClasses, Signature
-keep class kotlin.Metadata { *; }
-keep class androidx.glance.** { *; }
-dontwarn org.jetbrains.annotations.**

# Billing SDKs are reflective/AIDL-based and not fully R8-aware.
-keep class ir.myket.billingclient.** { *; }
-keep class com.android.vending.billing.** { *; }
-dontwarn ir.myket.billingclient.**
-dontwarn com.android.vending.billing.**

# Tapsell uses WebView/JNI callbacks.
-keep class ir.tapsell.sdk.** { *; }
-dontwarn ir.tapsell.sdk.**
