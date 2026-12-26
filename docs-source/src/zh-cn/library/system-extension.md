# system-extension

![Maven Central](https://img.shields.io/maven-central/v/com.highcapable.betterandroid/system-extension?logo=apachemaven&logoColor=orange&style=flat-square)
<span style="margin-left: 5px"/>
![Maven metadata URL](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fraw.githubusercontent.com%2FHighCapable%2Fmaven-repository%2Frefs%2Fheads%2Fmain%2Frepository%2Freleases%2Fcom%2Fhighcapable%2Fbetterandroid%2Fsystem-extension%2Fmaven-metadata.xml&logo=apachemaven&logoColor=orange&label=highcapable-maven-releases&style=flat-square)
<span style="margin-left: 5px"/>
![Android Min SDK](https://img.shields.io/badge/Min%20SDK-21-orange?logo=android&style=flat-square)

这是针对系统层相关功能扩展的一个依赖。

## 配置依赖

你可以使用如下方式将此模块添加到你的项目中。

如果你正在同时使用多个 Android 子模块，我们推荐你优先参考 [android-bom](./android-bom.md) 使用 BOM 统一管理版本。

### Version Catalog (推荐)

在你的项目 `gradle/libs.versions.toml` 中添加依赖。

```toml
[versions]
betterandroid-system-extension = "<version>"

[libraries]
betterandroid-system-extension = { module = "com.highcapable.betterandroid:system-extension", version.ref = "betterandroid-system-extension" }
```

在你的项目 `build.gradle.kts` 中配置依赖。

```kotlin
implementation(libs.betterandroid.system.extension)
```

请将 `<version>` 修改为此文档顶部显示的版本。

### 传统方式

在你的项目 `build.gradle.kts` 中配置依赖。

```kotlin
implementation("com.highcapable.betterandroid:system-extension:<version>")
```

请将 `<version>` 修改为此文档顶部显示的版本。

## 功能介绍

你可以 [点击这里](kdoc://system-extension) 查看 KDoc。

### 系统信息

::: tip 本节内容

[AndroidVersion](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.utils/-android-version)

Android 版本工具。

[RomType](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.utils/-rom-type)

Android ROM 类型工具。

[SystemProperties](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.utils/-system-properties)

Android 的 `SystemProperties` 工具。

:::

也许你已经厌烦了代码中漂流各地的 `Build.VERSION.SDK_INT`、`Build.VERSION_CODES`，那么从现在开始，你不再需要使用它们了。

BetterAndroid 为你准备了更加简便的写法来取代它们。

在之前，我们需要判断当前系统的 API Level (Android API 等级)，基本上都会通过以下方式进行。

> 示例如下

```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    // 执行相关代码
}
// 或者使用硬编码 API 等级的方式
if (Build.VERSION.SDK_INT >= 29) {
    // 执行相关代码
}
```

现在，你可以通过以下方式非常简单地完成这个操作。

> 示例如下

```kotlin
AndroidVersion.require(AndroidVersion.Q) {
    // 执行相关代码
}
// result 在 API 等级大于等于 29 时将会得到 "target"，否则为 "legacy"
val result = AndroidVersion.require(AndroidVersion.Q, "legacy") { "target" }
// 如果是一个可为 null 的结果，你可以使用以下方式
val myData: MyData?
val result = AndroidVersion.requireOrNull(AndroidVersion.Q, MyData()) { myData }
```

你也可以使用以下方式进行判断。

> 示例如下

```kotlin
// 判断 API 等级是否大于等于 29
if (AndroidVersion.isAtLeast(AndroidVersion.Q)) {
    // 执行相关代码
}
```

除了对 API 等级的判断，你还可以使用以下方式来获取当前 Android 的版本名称。

> 示例如下

```kotlin
// 获取当前 Android 的版本名称
// 它的作用等效于 Build.VERSION.RELEASE
// 例如，Android 10 的版本名称为字符串 "10"
val versionName = AndroidVersion.name
```

你也可以直接使用 `code` 来获取当前 Android 的 API 等级。

```kotlin
// 获取当前 Android 的 API 等级
// 它的作用等效于 Build.VERSION.SDK_INT
// 例如，Android 10 的 API 等级为整数 29
val sdk = AndroidVersion.code
```

从 Android 16 开始，Android 支持了 SDK 版本的次版本判断，BetterAndroid 为此进行了适配，现在你可以使用 `AndroidVersion.Full` 中的常量来表示完整的 SDK 版本 (`Build.VERSION.SDK_INT_FULL`)，`isAtLeast`、`require` 和 `requireOrNull` 同样接受这些常量。

> 示例如下

```kotlin
// 判断 API 等级是否大于等于 36.1
if (AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)) {
    // 执行相关代码
}
// 获取当前 Android 的完整 API 等级
// 它的作用等效于 Build.VERSION.SDK_INT_FULL
// 例如，Android 16 的完整 API 等级为整数 3600001
val fullSdk = AndroidVersion.fullCode
```

你还可以使用 `majorSdk` 和 `minorSdk` 提取完整 SDK 版本的主版本与次版本，使用 `sdkString` 获取 `"major.minor"` 格式的字符串，默认使用 `AndroidVersion.fullCode`。

> 示例如下

```kotlin
// 获取当前设备的 SDK 主版本与次版本
val major = AndroidVersion.majorSdk()
val minor = AndroidVersion.minorSdk()
val sdkString = AndroidVersion.sdkString()
// 指定完整 SDK 版本，分别得到 36 和 1
val targetMajor = AndroidVersion.majorSdk(AndroidVersion.Full.BAKLAVA_1)
val targetMinor = AndroidVersion.minorSdk(AndroidVersion.Full.BAKLAVA_1)
// 得到字符串 "36.1"
val targetSdkString = AndroidVersion.sdkString(AndroidVersion.Full.BAKLAVA_1)
```

以下是各个 SDK 版本的常量映射对照表，在 Android 版本更新后，BetterAndroid 会同步更新这些常量。

| API 等级 (Major) | 次版本 (Minor) | `AndroidVersion` | `AndroidVersion.Full` | 平台常量                 | Android 版本      |
| ---------------- | -------------- | ---------------- | --------------------- | ------------------------ | ----------------- |
| 1                | 0              | `B`              | `B`                   | `BASE`                   | 1.0               |
| 2                | 0              | `B_1_1`          | `B_1_1`               | `BASE_1_1`               | 1.1               |
| 3                | 0              | `C`              | `C`                   | `CUPCAKE`                | 1.5               |
| 4                | 0              | `D`              | `D`                   | `DONUT`                  | 1.6               |
| 5                | 0              | `E`              | `E`                   | `ECLAIR`                 | 2.0               |
| 6                | 0              | `E_0_1`          | `E_0_1`               | `ECLAIR_0_1`             | 2.0.1             |
| 7                | 0              | `E_MR1`          | `E_MR1`               | `ECLAIR_MR1`             | 2.1               |
| 8                | 0              | `FROYO`          | `FROYO`               | `FROYO`                  | 2.2               |
| 9                | 0              | `G`              | `G`                   | `GINGERBREAD`            | 2.3               |
| 10               | 0              | `G_MR1`          | `G_MR1`               | `GINGERBREAD_MR1`        | 2.3.3             |
| 11               | 0              | `H`              | `H`                   | `HONEYCOMB`              | 3.0               |
| 12               | 0              | `H_MR1`          | `H_MR1`               | `HONEYCOMB_MR1`          | 3.1               |
| 13               | 0              | `H_MR2`          | `H_MR2`               | `HONEYCOMB_MR2`          | 3.2               |
| 14               | 0              | `I`              | `I`                   | `ICE_CREAM_SANDWICH`     | 4.0               |
| 15               | 0              | `I_MR1`          | `I_MR1`               | `ICE_CREAM_SANDWICH_MR1` | 4.03              |
| 16               | 0              | `J`              | `J`                   | `JELLY_BEAN`             | 4.1               |
| 17               | 0              | `J_MR1`          | `J_MR1`               | `JELLY_BEAN_MR1`         | 4.2               |
| 18               | 0              | `J_MR2`          | `J_MR2`               | `JELLY_BEAN_MR2`         | 4.3               |
| 19               | 0              | `K`              | `K`                   | `KITKAT`                 | 4.4.3、4.4.4      |
| 20               | 0              | `K_W`            | `K_W`                 | `KITKAT_WATCH`           | 4.4W              |
| 21               | 0              | `L`              | `L`                   | `LOLLIPOP`               | 5.0、5.0.2        |
| 22               | 0              | `L_MR1`          | `L_MR1`               | `LOLLIPOP_MR1`           | 5.1、5.1.1        |
| 23               | 0              | `M`              | `M`                   | `M`                      | 6.0、6.0.1        |
| 24               | 0              | `N`              | `N`                   | `N`                      | 7.0               |
| 25               | 0              | `N_MR1`          | `N_MR1`               | `N_MR1`                  | 7.1、7.1.1、7.1.2 |
| 26               | 0              | `O`              | `O`                   | `O`                      | 8.0               |
| 27               | 0              | `O_MR1`          | `O_MR1`               | `O_MR1`                  | 8.1               |
| 28               | 0              | `P`              | `P`                   | `P`                      | 9                 |
| 29               | 0              | `Q`              | `Q`                   | `Q`                      | 10                |
| 30               | 0              | `R`              | `R`                   | `R`                      | 11                |
| 31               | 0              | `S`              | `S`                   | `S`                      | 12                |
| 32               | 0              | `S_V2`           | `S_V2`                | `S_V2`                   | 12.1、12L         |
| 33               | 0              | `T`              | `T`                   | `TIRAMISU`               | 13                |
| 34               | 0              | `U`              | `U`                   | `UPSIDE_DOWN_CAKE`       | 14                |
| 35               | 0              | `V`              | `V`                   | `VANILLA_ICE_CREAM`      | 15                |
| 36               | 0              | `BAKLAVA`        | `BAKLAVA`             | `BAKLAVA`                | 16                |
| 36               | 1              | —                | `BAKLAVA_1`           | `BAKLAVA_1`              | 16                |
| 37               | 0              | `CINNAMON_BUN`   | `CINNAMON_BUN`        | `CINNAMON_BUN`           | 17                |
| 37               | 1              | —                | `CINNAMON_BUN_1`      | `CINNAMON_BUN_1`         | 17                |
| 37               | 2              | —                | `CINNAMON_BUN_2`      | `CINNAMON_BUN_2`         | 17                |

::: warning

从 `1.2.0` 开始，由于过往的 `ChecksSdkIntAtLeast` 行为错误与 Lint 覆盖面问题，除了 `isAtLeast` 方法外，请直接使用例如 `AndroidVersion.code < AndroidVersion.P` 进行比较。

`AndroidVersion.code` 的 JVM 方法已更名为 `SDK_INT` 以使其能生效 Lint 检查，在 Kotlin 中的使用不受影响。

:::

随着中国大陆及其他国家各个厂商相继发布的自家品牌 Android 手机深度定制的 Android 系统越来越多，有时候我们非常有必要针对各个定制版本系统不同的功能去进行定向适配，但是如何判断这些系统的种类就是一个很大的问题。

通常情况下大家的解决方案都是去判断设备的型号从而确定是哪种定制系统，但是如果当前设备运行的不是你所判断的那种定制系统，例如用户自行刷机的案例，那么这种方案就会失效。

BetterAndroid 通过收集各种各样常见定制系统的对应特征，为你提供了一个简单、快速、高效的解决方案。

下面是判断当前 ROM 类型的一个简单示例。

> 示例如下

```kotlin
// 判断当前 ROM 类型是否为 MIUI
if (RomType.matches(RomType.MIUI)) {
    // 执行相关代码
}
```

没错，就是这么简单，如果你需要同时判断多个 ROM 类型，你还可以使用以下方式。

> 示例如下

```kotlin
// 获取当前 ROM 类型
val type = RomType.current
// 批量判断当前 ROM 类型
when (type) {
    RomType.MIUI -> {
        // 执行相关代码
    }
    RomType.COLOROS -> {
        // 执行相关代码
    }
    RomType.ORIGINOS -> {
        // 执行相关代码
    }
}
```

以下是目前收集的 ROM 类型的常量对照表，如果你有更多 ROM 类型的特征，欢迎 PR 或前往 [GitHub Issues](repo://issues) 向我们提出建议。

后期补充的部分 ROM 判断参考了 [DeviceCompat](https://github.com/getActivity/DeviceCompat) 项目，感谢它提供的适配思路与参考实现。

| `RomType` 名称   | ROM 类型                                                               |
| ---------------- | ---------------------------------------------------------------------- |
| `DEFAULT`        | 默认、未分类 (原生或类原生以及当前未收集的 ROM 类型)                   |
| `HYPEROS`        | [HyperOS](https://hyperos.mi.com/) (小米、Redmi)                       |
| `MIUI`           | [MIUI](https://home.miui.com/) (小米、Redmi 的旧系统)                  |
| `COLOROS`        | [ColorOS](https://www.coloros.com/) (OPPO、一加)                       |
| `REALMEUI`       | [realmeUI](https://www.realme.com/) (Realme)                           |
| `FUNTOUCHOS`     | [FuntouchOS](https://www.vivo.com/funtouchos) (Vivo 的旧系统)          |
| `ORIGINOS`       | [OriginOS](https://www.vivo.com/originos) (Vivo)                       |
| `MAGICOS`        | [MagicOS](https://www.honor.com/) (荣耀)                               |
| `FLYME`          | [Flyme](https://flyme.com/) (魅族)                                     |
| `ONEUI`          | [OneUI](https://www.samsung.com/one-ui) (三星)                         |
| `OXYGENOS`       | [OxygenOS](https://www.oneplus.com/) (一加的旧海外系统)                |
| `H2OS`           | [H2OS](https://www.oneplus.com/) (一加的旧国内系统)                    |
| `ZUI`            | [ZUI](https://zui.com/) (联想、摩托罗拉的旧系统)                       |
| `ZUXOS`          | [ZUXOS](https://zuxos.com/) (联想、摩托罗拉)                           |
| `REDMAGICOS`     | [RedMagicOS](https://www.nubia.com/) (红魔)                            |
| `NEBULAAIOS`     | [NebulaAIOS](https://www.nubia.com/) (努比亚)                          |
| `MYOS`           | [MyOS](https://www.nubia.com/) (中兴、努比亚)                          |
| `MIFAVORUI`      | [MifavorUI](https://www.nubia.com/) (中兴的旧系统)                     |
| `NUBIAUI`        | [NubiaUI](https://www.nubia.com/) (努比亚的旧系统)                     |
| `SMARTISANOS`    | [SmartisanOS](https://www.smartisan.com/os/) (锤子、坚果)              |
| `EUI`            | [EUI](https://www.tuyidesign.com/cases/leshi/) (乐视)                  |
| `OBRICUI`        | [ObricUI](https://www.doubao.com/) (豆包手机)                          |
| `ROGUI`          | [RogUI](https://www.asus.com/) (华硕 ROG Phone)                        |
| `OS360`          | [360OS](https://www.360os.com/) (360 手机)                             |
| `HARMONYOS`      | [HarmonyOS](https://www.harmonyos.com/) (华为、荣耀，基于 AOSP)        |
| `HARMONYOS_NEXT` | [HarmonyOS NEXT](https://www.harmonyos.com/) (HarmonyOS NEXT 兼容环境) |
| `EMUI`           | [EMUI](https://www.huaweicentral.com/emui) (华为、荣耀的旧系统)        |
| `VISIONOS`       | [VisionOS](https://fans.hisense.com/forum-269-1.html) (海信)           |

`SystemProperties` 是 Android 提供的一个能够在运行期间读取 `build.prop` 内容的工具，但是这个功能是不面向开发者开放的。

于是为了能够避免每次都使用反射的方式来访问 `SystemProperties`，BetterAndroid 镜像了 `SystemProperties` 的所有方法。

现在，你可以直接使用非反射的方式来访问 `SystemProperties`。

> 示例如下

```kotlin
// 例如，获取当前系统的构建 ID
val buildId = SystemProperties.get("ro.build.id")
// 获取当前系统的构建类型
val buildTags = SystemProperties.get("ro.system.build.tags")
// 获取当前设备支持的 CPU ABI 列表
val abis = SystemProperties.get("ro.system.product.cpu.abilist")
```

BetterAndroid 还为其提供了一个扩展用法。

> 示例如下

```kotlin
// 判断属性键值是否存在
// 例如一些 ROM 中特有的键值
val isExists = SystemProperties.contains("ro.miui.ui.version.name")
```

### Intent 扩展

::: tip 本节内容

[Intent → Intent](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-intent)

[Intent → getSerializableExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-serializable-extra-compat)

[Intent → getParcelableExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-extra-compat)

[Intent → getParcelableArrayExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-extra-compat)

[Intent → getParcelableArrayListExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-list-extra-compat)

适用于 `Intent` 的相关扩展。

:::

通常情况下，我们需要为指定组件创建一个 `Intent` 时，往往需要手动写出 `Intent(this, MyActivity::class.java)` 这样的形式。

现在，你可以直接使用 BetterAndroid 提供的泛型方法完成这个操作。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 假设 MyActivity 就是你的目标组件
val intent = Intent<MyActivity>(context)
// 你也可以在创建时同时指定 action 和 uri
val intent = Intent<MyActivity>(Intent.ACTION_VIEW, "some://uri".toUri(), context)
```

BetterAndroid 基于 `IntentCompat` 提供了泛型扩展，你可以使用以下方法获取 `Serializable` 和 `Parcelable` 类型的数据，同时也支持 `Parcelable` 数组和 `ArrayList` 的读取。

> 示例如下

```kotlin
// 假设这就是你的 Intent
val intent: Intent
// 获取 Serializable 类型的数据
val myData = intent.getSerializableExtraCompat<MyData>("my_key_name")
// 获取 Parcelable 类型的数据
val myData = intent.getParcelableExtraCompat<MyData>("my_key_name")
```

以下是原始方法与兼容性处理方法的对照表。

| 原始方法                      | 兼容性处理方法                      |
| ----------------------------- | ----------------------------------- |
| `Intent.getSerializableExtra` | `Intent.getSerializableExtraCompat` |
| `Intent.getParcelableExtra`   | `Intent.getParcelableExtraCompat`   |

::: warning

从 `1.2.0` 开始，`Bundle.getSerializableCompat` 和 `Bundle.getParcelableCompat` 已移至本章节下方的 [Bundle 扩展](#bundle-extension)。

:::

### Bundle 扩展

::: tip 本节内容

[Bundle → getSerializableCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-serializable-compat)

[Bundle → getParcelableCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-compat)

[Bundle → getParcelableArrayCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-compat)

[Bundle → getParcelableArrayListCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-list-compat)

[Bundle → getSparseParcelableArrayCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-sparse-parcelable-array-compat)

适用于 `Bundle` 的相关扩展。

:::

BetterAndroid 基于 `BundleCompat` 提供了泛型扩展，你可以使用以下方法获取 `Serializable` 和 `Parcelable` 类型的数据，同时也支持 `Parcelable` 数组、`ArrayList` 和 `SparseArray` 的读取。

> 示例如下

```kotlin
// 假设这就是你的 Intent
val intent: Intent
// 获取 Serializable 类型的数据
val myData = intent.extras?.getSerializableCompat<MyData>("my_key_name")
// 获取 Parcelable 类型的数据
val myData = intent.extras?.getParcelableCompat<MyData>("my_key_name")
```

以下是原始方法与兼容性处理方法的对照表。

| 原始方法                 | 兼容性处理方法                 |
| ------------------------ | ------------------------------ |
| `Bundle.getSerializable` | `Bundle.getSerializableCompat` |
| `Bundle.getParcelable`   | `Bundle.getParcelableCompat`   |

### Parcel 扩展

::: tip 本节内容

[Parcel → readParcelableCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-parcelable-compat)

[Parcel → readSerializableCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-serializable-compat)

[Parcel → readArrayCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-array-compat)

[Parcel → readArrayListCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-array-list-compat)

[Parcel → readSparseArrayCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-sparse-array-compat)

[Parcel → readHashMapCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-hash-map-compat)

[Parcel → readListCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-list-compat)

[Parcel → readMapCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-map-compat)

[Parcel → readParcelableArrayTypedCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-parcelable-array-typed-compat)

[Parcel → readParcelableListCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-parcelable-list-compat)

[Parcel → readParcelableCreatorCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-parcelable-creator-compat)

[Parcel → readBooleanCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/read-boolean-compat)

[Parcel → writeBooleanCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/write-boolean-compat)

适用于 `Parcel` 的相关扩展。

:::

BetterAndroid 基于 `ParcelCompat` 提供了泛型读取、向已有容器读取及 `Boolean` 读写的扩展。

> 示例如下

```kotlin
// 假设这是用于读取和写入的 Parcel
val input: Parcel
val output: Parcel
// 通过泛型读取 Parcelable 数据
val myData = input.readParcelableCompat<MyData>()
// 也可以指定 Class 和 ClassLoader
val myData = input.readParcelableCompat(MyData::class.java, loader = MyData::class.java.classLoader)
// 将数据读取到已有的 List 中
val list = mutableListOf<MyData>()
input.readListCompat<MyData>(list)
// 写入和读取 Boolean 值
output.writeBooleanCompat(true)
val enabled = input.readBooleanCompat()
```

::: warning

`Parcel.readParcelableListCompat` 仅在 Android 10 及以上版本中可用，`Parcel.readParcelableCreatorCompat` 仅在 Android 11 及以上版本中可用。

:::

### Application 扩展

::: tip 本节内容

[PackageInfoFlagsWrapper](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-package-info-flags-wrapper)

`PackageInfo` 的 `flags` 属性包装类。

[ApplicationInfoFlagsWrapper](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-application-info-flags-wrapper)

`ApplicationInfo` 的 `flags` 属性包装类。

[Application → getComponentName](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-component-name)

[Application → hasPackage](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/has-package)

[Application → hasLaunchActivity](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/has-launch-activity)

[Application → getPackageInfo](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-package-info)

[Application → getPackageInfoOrNull](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-package-info-or-null)

[Application → getInstalledPackages](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-installed-packages)

[Application → getInstalledPackagesOrNull](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-installed-packages-or-null)

[Application → queryLaunchActivitiesForPackage](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/query-launch-activities-for-package)

[Application → queryLaunchActivitiesForPackageOrNull](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/query-launch-activities-for-package-or-null)

[Application → isComponentEnabled](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/is-component-enabled)

[Application → enableComponent](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/enable-component)

[Application → disableComponent](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/disable-component)

[Application → resetComponent](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/reset-component)

[Application → versionCodeCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/version-code-compat)

[Application → primaryCpuAbi](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/primary-cpu-abi)

[Application → secondaryCpuAbi](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/secondary-cpu-abi)

[Application → hasFlags](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/has-flags)

适用于 `Application` 的相关扩展。

:::

BetterAndroid 为 `PackageManager`、`PackageInfo`、`ApplicationInfo` 等功能提供了扩展功能，你能够更加方便地使用这些功能。

它们被统一归类为 Application 扩展，意为应用程序的相关功能。

下面是这些扩展功能的使用方式及示例。

通过泛型的方式获取一个组件类的 `ComponentName`。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 获取 MainActivity 的 ComponentName
val componentName = context.getComponentName<MainActivity>()
```

判断应用程序是否已经安装。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 例如，判断 Chrome 是否已经安装
val hasChrome = context.packageManager.hasPackage("com.android.chrome")
```

判断应用程序是否存在可启动的 `Activity`。

此功能主要用于判断应用程序是否存在一个能从桌面启动的 `Activity`。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 例如，判断 com.mydemo.test 应用程序
val hasLaunchActivity = context.packageManager.hasLaunchActivity("com.mydemo.test")
```

::: warning

从 Android 10 开始，即使应用程序没有 `Activity` 声明 `ACTION_MAIN` 和 `CATEGORY_LAUNCHER`，其图标也可能会显示在桌面上，点击会打开应用信息界面，但是这并不代表它存在可启动的 `Activity`。

:::

获取应用程序包信息。

BetterAndroid 为 `getPackageInfo` 提供了一个完全同名的重载方法，你无需考虑兼容性问题，使用 `PackageInfoFlagsWrapper` 作为 `flags` 的参数即可。

重载这个方法的原因是出自 Android 13 中，官方将 `Int` 类型 `flags` 的方法作废并启用了一套新方案，但是并没有提供任何兼容处理工具，后期却又在 Android 14 中取消作废，这会给开发者带来极大的困扰。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 例如，获取 Chrome 的 PackageInfo
val packageInfo = context.packageManager.getPackageInfo("com.android.chrome")
// 你可以在第二位参数传入一个或多个 PackageInfoFlagsWrapper 对象来设置 flags，而不是位运算的方式
// PackageInfoFlagsWrapper 是对所有 PackageInfo 的 flags 的一个包装镜像
val packageInfo = context.packageManager
    .getPackageInfo("com.android.chrome", PackageInfoFlagsWrapper.GET_META_DATA)
```

::: tip

在不确定 `PackageInfo` 能否获取成功时，你可以将获取的方法替换为 `getPackageInfoOrNull`，这样在获取失败时将会返回 `null` 而不是抛出异常。

:::

获取已安装的应用程序包信息列表。

BetterAndroid 同样为 `getInstalledPackages` 提供了一个完全同名的重载方法，你无需考虑兼容性问题，使用 `PackageInfoFlagsWrapper` 作为 `flags` 的参数即可。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 获取所有已安装的应用程序包信息列表
val packageInfos = context.packageManager.getInstalledPackages()
// 同样地，你可以在第二位参数传入一个或多个 PackageInfoFlagsWrapper 对象来设置 flags
val packageInfos = context.packageManager.getInstalledPackages(PackageInfoFlagsWrapper.GET_META_DATA)
```

::: tip

同样地，在不确定 `PackageInfo` 能否获取成功时，你可以将获取的方法替换为 `getInstalledPackagesOrNull`。

:::

查询应用程序的所有可启动 `Activity`。

此方法基于 `queryIntentActivities` 和 `getLaunchIntentForPackage` 实现，简化了获取过程。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 例如，查询 Chrome 的所有可启动 Activity
val launchActivities = context.packageManager.queryLaunchActivitiesForPackage("com.android.chrome")
```

::: tip

同样地，在不确定 `ResolveInfo` 能否获取成功时，你可以将获取的方法替换为 `queryLaunchActivitiesForPackageOrNull`。

:::

判断应用程序声明的组件是否启用或处于默认状态。

BetterAndroid 封装了 `getComponentEnabledSetting` 方法，你可以使用以下方法来更快地对组件状态做出判断。

默认状态为应用程序自身在 `AndroidManifest.xml` 中声明的状态，如果没有声明则为启用状态。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 获取 MainActivity 的 ComponentName
val mainComponent = context.getComponentName<MainActivity>()
// 判断 MainActivity 是否启用
val isEnabled = context.packageManager.isComponentEnabled(mainComponent)
```

启用、禁用或重置应用程序声明的组件。

BetterAndroid 封装了 `setComponentEnabledSetting` 方法，你可以使用以下方法来更快地完成这个操作。

重置操作将会重置为默认状态，即应用程序自身在 `AndroidManifest.xml` 中声明的状态，如果没有声明则为启用状态。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 获取 MainActivity 的 ComponentName
val mainComponent = context.getComponentName<MainActivity>()
// 启用 MainActivity
context.packageManager.enableComponent(mainComponent)
// 禁用 MainActivity
context.packageManager.disableComponent(mainComponent)
// 重置 MainActivity
context.packageManager.resetComponent(mainComponent)
```

::: danger

你的应用程序除非处于系统用户组，否则没有权限启用或禁用其它应用程序的组件。

:::

获取应用程序的版本号 (Version Code)。

`longVersionCode` 是 Android 9 中引入的新功能，它是 `versionCode` 的扩容版本，用于解决 `versionCode` 位数不足的问题。

由于 `versionCode` 已被标记为作废状态，且开发者使用 `androidx` 提供的 `PackageInfoCompat.getLongVersionCode` 显得过于繁琐，这个方法也基本上不好找到，两个版本号的使用方法同时存在也会给开发者带来困扰。

出于此目的，BetterAndroid 封装了关于版本号的兼容实现，你现在无需考虑 `versionCode` 和 `longVersionCode`，你可以直接使用 `versionCodeCompat` 来获取应用程序的版本号，它的类型将始终保持为 `Long`。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 例如，获取 Chrome 的版本号
val versionCode = context.packageManager.getPackageInfo("com.android.chrome").versionCodeCompat
```

获取应用程序的 CPU ABI 名称。

这是一个隐藏的 API，所以 BetterAndroid 通过反射的方式进行获取，你可能会在某些特定的场景中需要使用它。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 例如，获取 Chrome 的 PackageInfo
val packageInfo = context.packageManager.getPackageInfo("com.android.chrome")
// 获取主 CPU ABI 名称
val primaryCpuAbi = packageInfo.applicationInfo.primaryCpuAbi
// 获取次 CPU ABI 名称
val secondaryCpuAbi = packageInfo.applicationInfo.secondaryCpuAbi
```

判断 `ApplicationInfo` 是否包含指定的 `flags`。

BetterAndroid 封装了通过位运算的方式判断 `flags` 的方法，你可以使用以下方法来更快地完成这个操作。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 例如，获取 Chrome 的 ApplicationInfo
val applicationInfo = context.packageManager.getPackageInfo("com.android.chrome").applicationInfo
// 判断 Chrome 是否是系统应用
// 你可以传入一个或多个 ApplicationInfoFlagsWrapper 对象来设置 flags，而不是位运算的方式
// ApplicationInfoFlagsWrapper 是对所有 ApplicationInfo 的 flags 的一个包装镜像
// 为了便于阅读，所有的 flags 在 ApplicationInfoFlagsWrapper 中都移除了 FLAG 前缀
val isSystemApp = applicationInfo.hasFlags(ApplicationInfoFlagsWrapper.SYSTEM)
```

::: warning

在上述所有功能中，如果涉及查询自身应用程序以外的软件包行为时，在 Android 11 及之后需要 `QUERY_ALL_PACKAGES` 权限或明确配置一个 `queries` 属性列表。

请参考 [Package visibility filtering on Android](https://developer.android.com/training/package-visibility)。

:::

### 广播 (Broadcast) 扩展

::: tip 本节内容

[Broadcast → registerReceiver](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/register-receiver)

[Broadcast → sendBroadcast](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/send-broadcast)

[BroadcastReceiver](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-broadcast-receiver)

适用于广播 (Broadcast) 的相关扩展。

:::

广播 (Broadcast) 是 Android 系统中非常重要的一个功能，它能够让应用程序之间进行通信。

BetterAndroid 为广播 (Broadcast) 提供了一个在运行时动态注册的解决方案，你能更简单地发送广播和创建 `BoardcastReceiver`。

你可以使用以下方式发送、接收无序广播而无需在 `AndroidManifest.xml` 中声明。

例如，我们要给 `com.example.app` 发送一个广播。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 发送无序广播给 com.example.app
context.sendBroadcast("com.example.app") {
    // 设置 Action
    action = "com.example.app.action.KNOCK"
    // 传递一个字符串参数
    putExtra("greetings", "Hey you!")
}
// 你可以不指定接收者的包名，
// 这样将会被所有添加了以下 Action 的接收器接收
context.sendBroadcast {
    // 设置 Action
    action = "com.example.app.action.KNOCK"
    // 传递一个字符串参数
    putExtra("greetings", "Hey there!")
}
```

在 `com.example.app` 中，我们可以这样来接收这个广播。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 创建意图过滤器
val filter = IntentFilter().apply {
    // 指定发送者的 Action
    addAction("com.example.app.action.KNOCK")
}
// (方案 1) 直接注册广播接收器
// 这里的回调为 onReceive 方法，是同步的 (主线程)
val receiver = context.registerReceiver(filter) { context, intent ->
    // 获取传递的字符串参数
    val greetings = intent.getStringExtra("greetings")
    // 使用 Toast 展示接收到的参数
    context.toast(greetings)
}
// (方案 2) 创建广播接收器方法体
val body = BroadcastReceiver { context, intent ->
    // 获取传递的字符串参数
    val greetings = intent.getStringExtra("greetings")
    // 使用 Toast 展示接收到的参数
    context.toast(greetings)
}
val receiver = context.registerReceiver(filter, body = body)
// 你可以在不需要接收广播时注销广播接收器
context.unregisterReceiver(receiver)
```

::: tip

你可以在 `registerReceiver` 方法中设置 `exported` 参数 (默认为 `true`) 决定当前广播接收器是否需要添加 `Context.RECEIVER_EXPORTED`，如果你的广播不对外开放，你可以将其设置为 `false`。

:::

::: warning

在 Android 14 或更高版本中，运行时注册的广播接收器必须明确导出行为才能接收来自另一个应用程序的广播，如果当前目标 Android 版本为 14 及以上，
你必须确保 `exported` 参数为 `true` 才能接收来自另一个应用程序的广播，否则会直接抛出异常。

请参考 [Runtime-registered broadcasts receivers must specify export behavior](https://developer.android.com/about/versions/14/behavior-changes-14#runtime-receivers-exported)。

:::

### 剪贴板 (Clipboard) 扩展

::: tip 本节内容

[ClipDataBuilder](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-clip-data-builder)

`ClipData` 构建器。

[Clipboard → clipboardManager](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/clipboard-manager)

[Clipboard → copy](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/copy)

[Clipboard → listOfItems](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/list-of-items)

[Clipboard → primaryClipItems](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/primary-clip-items)

[Clipboard → primaryClipItemsOrNull](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/primary-clip-items-or-null)

[Clipboard → firstPrimaryClipItem](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/first-primary-clip-item)

[Clipboard → firstPrimaryClipItemOrNull](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/first-primary-clip-item-or-null)

[Clipboard → resolveMimeTypes](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/resolve-mime-types)

[Clipboard → ClipData](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-clip-data)

适用于剪贴板 (Clipboard) 的相关扩展。

:::

剪贴板是在应用程序开发中经常会用到的且非常重要的一个功能，但是它的使用方式不是很友好。

你需要使用 `getSystemService` 获取 `ClipboardManager`，然后再使用 `setPrimaryClip` 设置剪贴板内容，当然你也可以使用 `getPrimaryClip` 读取剪贴板内容。

有时候我们只需要设置或读取一个字符串，但是这些操作却需要写很多代码，这对于开发者来说是非常不友好的。

为此 BetterAndroid 为剪贴板 (Clipboard) 提供了一个更简单的解决方案，你可以直接使用以下方法来设置或读取剪贴板内容。

读取剪贴板中的内容。

现在，你可以直接将 `ClipData.getItemAt` 和 `ClipData.getItemCount` 替换为 `ClipData.listOfItems`。

这个方法将会返回一个 `List<ClipData.Item>`，你可以使用 `firstOrNull` 来获取第一个 `ClipData.Item`，或者使用 `isEmpty` 来直接判断剪贴板中是否存在内容，它的好处就是不再需要去考虑数组是不是会越界的问题。

如果你只是需要获取指定位置的剪贴板项目，可以使用 `ClipboardManager.primaryClipItemsOrNull`。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 获取剪贴板管理器
val manager = context.clipboardManager
// 获取已复制的文本
val copiedText = manager.firstPrimaryClipItemOrNull?.text
// 按索引获取已复制的文本
val copiedSecondText = manager.primaryClipItemsOrNull(1)?.text
```

复制一条文本到剪贴板。

你不需要再去写 `setPrimaryClip(ClipData.newPlainText("Lable", "Text"))`，复制一条文本就应该简简单单。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 复制一条文本到剪贴板
context.clipboardManager.copy("Hello World!")
// 为这个文本添加一个标签
context.clipboardManager.copy("Hello World!", "MyText")
```

复制 HTML 类型的文本、`Uri`、`Intent` 到剪贴板。

无论复制什么内容，你都可以使用 `copy` 方法来完成。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 复制 HTML 类型的文本到剪贴板
context.clipboardManager.copy("Hello World!", "<b>Hello World!</b>")
// 复制 Uri 到剪贴板
context.clipboardManager.copy("some://uri".toUri())
// 携带 MIME 类型复制 Uri 到剪贴板
context.clipboardManager.copy("some://image.png".toUri(), "image/png")
// 复制 Intent 到剪贴板
context.clipboardManager.copy(Intent(Intent.ACTION_VIEW, "some://uri".toUri()))
```

如果你不知道一个 `Uri` 的 MIME 类型，可以先解析它，然后再传递给 `copy`。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
val uri = "content://some/image".toUri()
// 解析 MIME 类型
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// 复制 Uri 到剪贴板
context.clipboardManager.copy(uri, mimeTypes)
```

::: warning

`copy(uri, label, resolver)` 和 `addUri(uri, resolver)` 用法已不推荐。

请先使用 `uri.resolveMimeTypes(resolver)` 解析 MIME 类型，然后将结果传递给 `copy` 或 `addUri`。

:::

复制自定义的 `ClipData` 内容到剪贴板。

你可以使用 `ClipData` 方法创建一个新的 `ClipData` 对象，然后复制到剪贴板。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
val uri = "some://uri".toUri()
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// 创建 ClipData 对象
val clipData = ClipData("MyClip") {
    addPlainText("Hello World!")
    addHtmlText("Hello World!", "<b>Hello World!</b>")
    addUri(uri, mimeTypes)
    addIntent(Intent(Intent.ACTION_VIEW, uri))
}
// 复制到剪贴板
context.clipboardManager.copy(clipData)
```

你也可以直接使用 `ClipDataBuilder` 来创建。

`ClipDataBuilder` 中的所有 `add...` 方法都会返回构建器本身，因此你可以链式调用，并最终使用 `build` 创建一个 `ClipData`。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
val uri = "some://uri".toUri()
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// 使用 ClipDataBuilder 创建 ClipData 对象
val clipData = ClipDataBuilder()
    .addPlainText("Hello World!")
    .addHtmlText("Hello World!", "<b>Hello World!</b>")
    .addUri(uri, mimeTypes)
    .addIntent(Intent(Intent.ACTION_VIEW, uri))
    .build("MyClip")
// 复制到剪贴板
context.clipboardManager.copy(clipData)
```

或者，直接使用 `copy` DSL 来完成。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
val uri = "some://uri".toUri()
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// 复制自定义的 ClipData 内容到剪贴板
context.clipboardManager.copy {
    addPlainText("Hello World!")
    addHtmlText("Hello World!", "<b>Hello World!</b>")
    addUri(uri, mimeTypes)
    addIntent(Intent(Intent.ACTION_VIEW, uri))
}
```

如果你希望复制一张图片到剪贴板，你可以为 `ClipDataBuilder` 实现一个扩展方法来实现。

以下扩展方法展示了如何将 `Bitmap` 保存到系统相册中并复制其 `Uri` 到剪贴板 (无需额外权限)。

> 示例如下

```kotlin
fun ClipDataBuilder.addBitmap(
    bitmap: Bitmap,
    resolver: ContentResolver,
    format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG,
    quality: Int = 100,
    tempFileName: String = "your_image.png"
) {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, tempFileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (AndroidVersion.isAtLeast(AndroidVersion.Q)) {
            put(MediaStore.Images.Media.IS_PENDING, 1)
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        }
    }

    val imageCollection = if (AndroidVersion.isAtLeast(AndroidVersion.Q))
        MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    else MediaStore.Images.Media.EXTERNAL_CONTENT_URI

    val uri = resolver.insert(imageCollection, values) ?: return
    resolver.openOutputStream(uri)?.use { out ->
        bitmap.compress(format, quality, out)
    }

    if (AndroidVersion.isAtLeast(AndroidVersion.Q)) {
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
    }

    addUri(uri, "image/png")
}
```

::: warning

在 Android 10 或更高版本中，当应用程序处于后台时，除非你的应用程序是输入法 (IME)，否则无法读取剪贴板中的内容。

请参考 [Limited access to clipboard data](https://developer.android.com/about/versions/10/privacy/changes#clipboard-data)。

:::

### 服务 (Service) 扩展

::: tip 本节内容

[Service → startService](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-service)

[Service → startForegroundService](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-foreground-service)

[Service → startServiceOrElse](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-service-or-else)

[Service → startForegroundServiceOrElse](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-foreground-service-or-else)

适用于 `Service` 的相关扩展。

:::

与启动 `Activity` 的方式类似，我们需要启动一个 `Service` 时，需要使用 `Intent` 创建一个 `Intent(this, MyService::class.java)`，然后调用 `startService(intent)` 来启动。

这样写起来大概不太友好，于是 BetterAndroid 为 `Service` 提供了扩展，现在你可以直接使用以下方式来启动一个 `Service`。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 假设 MyService 就是你的目标 Service
context.startService<MyService>()
// 你可以使用以下方式创建一个 Intent 对象
context.startService<MyService> {
    // 在这里添加一些额外的参数
    putExtra("key", "value")
}
```

如果你需要启动一个外部应用程序的 `Service`，你可以使用以下方式。

> 示例如下

```kotlin
// 假设这就是你的 Context
val context: Context
// 假设你需要启动的应用程序包名为 com.example.app
// 假设你需要启动的 Service 类名为 com.example.app.MyService
context.startService("com.example.app", "com.example.app.MyService")
// 你依然可以使用以下方式创建一个 Intent 对象
context.startService("com.example.app", "com.example.app.MyService") {
    // 在这里添加一些额外的参数
    putExtra("key", "value")
}
```

::: tip

你可以使用 `startServiceOrElse` 及 `startForegroundServiceOrElse` 来代替 `startService` 及 `startForegroundService` 以判断 `Service` 是否能够启动成功，启动失败时此方法不会抛出异常，而是返回 `false`。

:::

::: warning

在 Android 8 或更高版本中，在一些情况下，你可能需要使用 `startForegroundService` 来启动一个前台服务。

请参考 [Background Execution Limits](https://developer.android.com/about/versions/oreo/background)。

:::