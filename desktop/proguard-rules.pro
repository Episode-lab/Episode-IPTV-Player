# Libraries reached through JNA, JDBC or service loading: keep them whole.
-keep class uk.co.caprica.** { *; }
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.** { *; }
-keep class org.sqlite.** { *; }
-keep class kotlinx.coroutines.swing.** { *; }
-keep class dev.tv.app.desktop.LibC { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn **
