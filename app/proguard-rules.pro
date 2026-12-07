# Keep annotations & reflection metadata
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# CRITICAL: Keep entire Bcore / BlackBox virtual container & reflection hooks intact
-keep class top.niunaijun.blackbox.** { *; }
-keep class black.** { *; }
-keep class me.weishu.reflection.** { *; }
-keep class com.swift.sandhook.** { *; }

# Keep PX-Clone core models & reflection spoofer
-keep class com.pratamax.pxclone.core.storage.** { *; }
-keep class com.pratamax.pxclone.core.engine.DeviceSpoofer { *; }
-keep class com.pratamax.pxclone.PxCloneApplication { *; }

# Keep native JNI methods everywhere
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# Suppress harmless warnings from hidden Android framework stubs in Bcore
-dontwarn top.niunaijun.blackbox.**
-dontwarn black.**
-dontwarn me.weishu.reflection.**
-dontwarn android.app.**
-dontwarn android.content.**
-dontwarn android.os.**
-dontwarn android.telephony.**
-dontwarn sun.misc.**
