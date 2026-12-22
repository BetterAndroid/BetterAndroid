# R8 & Proguard Obfuscation

> In most scenarios, app packages can be compressed through obfuscation.
> Here is an introduction to how to configure obfuscation rules.

BetterAndroid includes obfuscation rules for features such as `ViewBinding`, which R8 reads automatically, so usually you don't need any configuration.

When using the [ui-extension](../library/ui-extension.md) module, if you use `ViewBindingBuilder.fromGeneric` to get a custom class's generic type,
retain the generic information of that class and its relevant superclasses.
You need to replace `YourBaseClass` in the following example with your actual base class.

```
-keepattributes Signature
-keep,allowobfuscation class your.package.YourBaseClass {}
-keep,allowobfuscation class * extends your.package.YourBaseClass {}
```

If your build tool cannot read the obfuscation rules included in dependencies (such as older versions of ProGuard),
manually add the rules from the modules' `consumer-rules.pro` files to your `proguard-rules.pro` file.

::: tip

Since `1.2.0`, BetterAndroid includes these obfuscation rules in its modules. If you are using an earlier version, we recommend upgrading to the latest version.

:::