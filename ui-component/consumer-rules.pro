# Binding components read their superclass generic signatures at runtime.
-keepattributes Signature

-keep,allowobfuscation class com.highcapable.betterandroid.ui.component.activity.AppBindingActivity {}
-keep,allowobfuscation class * extends com.highcapable.betterandroid.ui.component.activity.AppBindingActivity {}

-keep,allowobfuscation class com.highcapable.betterandroid.ui.component.fragment.AppBindingFragment {}
-keep,allowobfuscation class * extends com.highcapable.betterandroid.ui.component.fragment.AppBindingFragment {}