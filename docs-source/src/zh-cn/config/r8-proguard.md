# R8 与 Proguard 混淆

> 大部分场景下应用程序安装包可通过混淆压缩体积，这里介绍了混淆规则的配置方法。

BetterAndroid 已经内置了 `ViewBinding` 等功能所需的混淆规则，R8 会自动读取，通常你无需进行任何配置。

在使用 [ui-extension](../library/ui-extension.md) 模块时，如果你直接使用 `ViewBindingBuilder.fromGeneric` 获取自定义类的泛型，需要保留该类及相关父类的泛型信息，你需要将以下示例中的 `YourBaseClass` 替换为你的实际基类。

```
-keepattributes Signature
-keep,allowobfuscation class your.package.YourBaseClass {}
-keep,allowobfuscation class * extends your.package.YourBaseClass {}
```

如果你使用的构建工具无法读取依赖中内置的混淆规则 (例如旧版本的 ProGuard)，请将所用模块的 `consumer-rules.pro` 中的规则手动添加到你的 `proguard-rules.pro` 文件中。

::: tip

从 `1.2.0` 开始，BetterAndroid 已在模块中内置上述混淆规则，如果你正在使用更早的版本，建议更新至最新版本。

:::