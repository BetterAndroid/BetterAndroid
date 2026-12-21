# `ViewBinding` classes are passed by type or resolved from generic signatures.
-keep,allowobfuscation interface androidx.viewbinding.ViewBinding {}
-keep,allowobfuscation class * implements androidx.viewbinding.ViewBinding {}

# `ViewBinding` factory methods are resolved by name and parameter types.
-keepclassmembers,allowoptimization class * implements androidx.viewbinding.ViewBinding {
    *** bind(android.view.View);
    *** inflate(android.view.LayoutInflater, android.view.ViewGroup);
    *** inflate(android.view.LayoutInflater, android.view.ViewGroup, boolean);
}

# `ViewLayoutParams` invokes the width and height constructor reflectively.
-keepclassmembers,allowoptimization,allowobfuscation class * extends android.view.ViewGroup$LayoutParams {
    <init>(int, int);
}