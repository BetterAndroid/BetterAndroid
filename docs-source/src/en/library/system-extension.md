# system-extension

![Maven Central](https://img.shields.io/maven-central/v/com.highcapable.betterandroid/system-extension?logo=apachemaven&logoColor=orange&style=flat-square)
<span style="margin-left: 5px"/>
![Maven metadata URL](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fraw.githubusercontent.com%2FHighCapable%2Fmaven-repository%2Frefs%2Fheads%2Fmain%2Frepository%2Freleases%2Fcom%2Fhighcapable%2Fbetterandroid%2Fsystem-extension%2Fmaven-metadata.xml&logo=apachemaven&logoColor=orange&label=highcapable-maven-releases&style=flat-square)
<span style="margin-left: 5px"/>
![Android Min SDK](https://img.shields.io/badge/Min%20SDK-21-orange?logo=android&style=flat-square)

This is a dependency for system layer related extensions.

## Configure Dependency

You can add this module to your project using the following method.

If you are using multiple Android modules at the same time, we recommend that you first refer to [android-bom](./android-bom.md) to use BOM for unified version management.

### Version Catalog (Recommended)

Add dependency in your project's `gradle/libs.versions.toml`.

```toml
[versions]
betterandroid-system-extension = "<version>"

[libraries]
betterandroid-system-extension = { module = "com.highcapable.betterandroid:system-extension", version.ref = "betterandroid-system-extension" }
```

Configure dependency in your project's `build.gradle.kts`.

```kotlin
implementation(libs.betterandroid.system.extension)
```

Please change `<version>` to the version displayed at the top of this document.

### Traditional Method

Configure dependency in your project's `build.gradle.kts`.

```kotlin
implementation("com.highcapable.betterandroid:system-extension:<version>")
```

Please change `<version>` to the version displayed at the top of this document.

## Function Introduction

You can view the KDoc [click here](kdoc://system-extension).

### System Information

::: tip Content of This Section

[AndroidVersion](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.utils/-android-version)

Android version tool.

[RomType](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.utils/-rom-type)

Android ROM type tool.

[SystemProperties](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.utils/-system-properties)

Android's `SystemProperties` tool.

:::

Maybe you are tired of `Build.VERSION.SDK_INT` and `Build.VERSION_CODES` floating around in your code, so from now on, you no longer need to use them.

BetterAndroid has prepared simpler writing methods for you to replace them.

Previously, we needed to determine the Android API level of the current system, which was basically done in the following ways.

> The following example

```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
    // Execute relevant code.
}
// Or use hard-coded API level.
if (Build.VERSION.SDK_INT >= 29) {
    // Execute relevant code.
}
```

Now, you can do this very easily in the following way.

> The following example

```kotlin
AndroidVersion.require(AndroidVersion.Q) {
    // Execute relevant code.
}
// result will get "target" when the API level is greater than or equal to 29,
// otherwise it will be "legacy".
val result = AndroidVersion.require(AndroidVersion.Q, "legacy") { "target" }
// If it is a nullable result, you can use the following method.
val myData: MyData?
val result = AndroidVersion.requireOrNull(AndroidVersion.Q, MyData()) { myData }
```

You can also use the following method to judge.

> The following example

```kotlin
// Determine whether the API level is greater than or equal to 29.
if (AndroidVersion.isAtLeast(AndroidVersion.Q)) {
    // Execute relevant code.
}
```

In addition to judging the API level, you can also use the following method to get the current Android version name.

> The following example

```kotlin
// Get the current Android version name.
// It is equivalent to Build.VERSION.RELEASE.
// For example, the version name of Android 10 is the string "10".
val versionName = AndroidVersion.name
```

You can also use `code` directly to get the current Android API level.

```kotlin
// Get the current Android API level.
// Its function is equivalent to Build.VERSION.SDK_INT.
// For example, the API level of Android 10 is integer 29.
val sdk = AndroidVersion.code
```

Starting with Android 16, Android supports minor-version checks for SDK versions, and BetterAndroid has adapted to this.
You can now use the constants in `AndroidVersion.Full` to represent the full SDK version (`Build.VERSION.SDK_INT_FULL`),
and `isAtLeast`, `require` and `requireOrNull` also accept these constants.

> The following example

```kotlin
// Determine whether the API level is greater than or equal to 36.1.
if (AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)) {
    // Execute relevant code.
}
// Get the current Android full API level.
// Its function is equivalent to Build.VERSION.SDK_INT_FULL.
// For example, the full API level of Android 16 is integer 3600001.
val fullSdk = AndroidVersion.fullCode
```

You can also use `majorSdk` and `minorSdk` to extract the major and minor versions of the full SDK version,
and use `sdkString` to get a string in `"major.minor"` format, by default using `AndroidVersion.fullCode`.

> The following example

```kotlin
// Get the current device's major and minor SDK versions.
val major = AndroidVersion.majorSdk()
val minor = AndroidVersion.minorSdk()
val sdkString = AndroidVersion.sdkString()
// Specify a full SDK version to get 36 and 1, respectively.
val targetMajor = AndroidVersion.majorSdk(AndroidVersion.Full.BAKLAVA_1)
val targetMinor = AndroidVersion.minorSdk(AndroidVersion.Full.BAKLAVA_1)
// Get the string "36.1".
val targetSdkString = AndroidVersion.sdkString(AndroidVersion.Full.BAKLAVA_1)
```

The following is the constant mapping comparison table for each SDK version, after Android version update, BetterAndroid will update these constants synchronously.

| API Level (Major) | Minor | `AndroidVersion` | `AndroidVersion.Full` | Platform Constant        | Android Version   |
| ----------------- | ----- | ---------------- | --------------------- | ------------------------ | ----------------- |
| 1                 | 0     | `B`              | `B`                   | `BASE`                   | 1.0               |
| 2                 | 0     | `B_1_1`          | `B_1_1`               | `BASE_1_1`               | 1.1               |
| 3                 | 0     | `C`              | `C`                   | `CUPCAKE`                | 1.5               |
| 4                 | 0     | `D`              | `D`                   | `DONUT`                  | 1.6               |
| 5                 | 0     | `E`              | `E`                   | `ECLAIR`                 | 2.0               |
| 6                 | 0     | `E_0_1`          | `E_0_1`               | `ECLAIR_0_1`             | 2.0.1             |
| 7                 | 0     | `E_MR1`          | `E_MR1`               | `ECLAIR_MR1`             | 2.1               |
| 8                 | 0     | `FROYO`          | `FROYO`               | `FROYO`                  | 2.2               |
| 9                 | 0     | `G`              | `G`                   | `GINGERBREAD`            | 2.3               |
| 10                | 0     | `G_MR1`          | `G_MR1`               | `GINGERBREAD_MR1`        | 2.3.3             |
| 11                | 0     | `H`              | `H`                   | `HONEYCOMB`              | 3.0               |
| 12                | 0     | `H_MR1`          | `H_MR1`               | `HONEYCOMB_MR1`          | 3.1               |
| 13                | 0     | `H_MR2`          | `H_MR2`               | `HONEYCOMB_MR2`          | 3.2               |
| 14                | 0     | `I`              | `I`                   | `ICE_CREAM_SANDWICH`     | 4.0               |
| 15                | 0     | `I_MR1`          | `I_MR1`               | `ICE_CREAM_SANDWICH_MR1` | 4.03              |
| 16                | 0     | `J`              | `J`                   | `JELLY_BEAN`             | 4.1               |
| 17                | 0     | `J_MR1`          | `J_MR1`               | `JELLY_BEAN_MR1`         | 4.2               |
| 18                | 0     | `J_MR2`          | `J_MR2`               | `JELLY_BEAN_MR2`         | 4.3               |
| 19                | 0     | `K`              | `K`                   | `KITKAT`                 | 4.4.3, 4.4.4      |
| 20                | 0     | `K_W`            | `K_W`                 | `KITKAT_WATCH`           | 4.4W              |
| 21                | 0     | `L`              | `L`                   | `LOLLIPOP`               | 5.0, 5.0.2        |
| 22                | 0     | `L_MR1`          | `L_MR1`               | `LOLLIPOP_MR1`           | 5.1, 5.1.1        |
| 23                | 0     | `M`              | `M`                   | `M`                      | 6.0, 6.0.1        |
| 24                | 0     | `N`              | `N`                   | `N`                      | 7.0               |
| 25                | 0     | `N_MR1`          | `N_MR1`               | `N_MR1`                  | 7.1, 7.1.1, 7.1.2 |
| 26                | 0     | `O`              | `O`                   | `O`                      | 8.0               |
| 27                | 0     | `O_MR1`          | `O_MR1`               | `O_MR1`                  | 8.1               |
| 28                | 0     | `P`              | `P`                   | `P`                      | 9                 |
| 29                | 0     | `Q`              | `Q`                   | `Q`                      | 10                |
| 30                | 0     | `R`              | `R`                   | `R`                      | 11                |
| 31                | 0     | `S`              | `S`                   | `S`                      | 12                |
| 32                | 0     | `S_V2`           | `S_V2`                | `S_V2`                   | 12.1, 12L         |
| 33                | 0     | `T`              | `T`                   | `TIRAMISU`               | 13                |
| 34                | 0     | `U`              | `U`                   | `UPSIDE_DOWN_CAKE`       | 14                |
| 35                | 0     | `V`              | `V`                   | `VANILLA_ICE_CREAM`      | 15                |
| 36                | 0     | `BAKLAVA`        | `BAKLAVA`             | `BAKLAVA`                | 16                |
| 36                | 1     | —                | `BAKLAVA_1`           | `BAKLAVA_1`              | 16                |
| 37                | 0     | `CINNAMON_BUN`   | `CINNAMON_BUN`        | `CINNAMON_BUN`           | 17                |
| 37                | 1     | —                | `CINNAMON_BUN_1`      | `CINNAMON_BUN_1`         | 17                |
| 37                | 2     | —                | `CINNAMON_BUN_2`      | `CINNAMON_BUN_2`         | 17                |

::: warning

Since `1.2.0`, due to the incorrect behavior of the previous `ChecksSdkIntAtLeast` and the coverage issue of Lint, apart from the `isAtLeast` method,
please directly use comparisons such as `AndroidVersion.code < AndroidVersion.P`.

The JVM method of `AndroidVersion.code` has been renamed to `SDK_INT` to make it effective for Lint checks, and its usage in Kotlin is not affected.

:::

With more and more Android systems for deeply customized Android phones released by manufacturers in mainland China and other countries,
it is very necessary for us to target the different functions of each customized version of the system, but how to judge the types of these systems is a big problem.

Usually, everyone’s solution is to determine the model of the device to determine what kind of customized system it is,
however, if the current device is not running the customized system you judged, such as the case where the user flashes the phone by himself, then this solution is will fail.

BetterAndroid provides you with a simple, fast and efficient solution by collecting corresponding features of various common custom systems.

The following is a simple example to determine the type of current ROM.

> The following example

```kotlin
// Determine whether the current ROM type is MIUI.
if (RomType.equals(RomType.MIUI)) {
    // Execute relevant code.
}
```

Yes, it's that simple, if you need to judge multiple ROM types at the same time, you can also use the following method.

> The following example

```kotlin
// Get the current ROM type.
val type = RomType.current
// Determine the current ROM type in batches.
when (type) {
    RomType.MIUI -> {
        // Execute relevant code.
    }
    RomType.COLOROS -> {
        // Execute relevant code.
    }
    RomType.ORIGINOS -> {
        // Execute relevant code.
    }
}
```

The following is a comparison table of constants for currently collected ROM types, if you have features for more ROM types,
you are welcome to PR or go to [GitHub Issues](repo://issues) to make suggestions to us.

Some of the later ROM detection additions were inspired by [DeviceCompat](https://github.com/getActivity/DeviceCompat).
Special thanks to that project for the adaptation ideas and references.

| `RomType` Name   | ROM Type                                                                                          |
| ---------------- | ------------------------------------------------------------------------------------------------- |
| `DEFAULT`        | Default, uncategorized. (Stock Android, AOSP-based Android, or ROM types not currently collected) |
| `HYPEROS`        | [HyperOS](https://hyperos.mi.com/) (Xiaomi, Redmi)                                                |
| `MIUI`           | [MIUI](https://home.miui.com/) (Older systems on Xiaomi and Redmi devices)                        |
| `COLOROS`        | [ColorOS](https://www.coloros.com/) (OPPO, OnePlus)                                               |
| `REALMEUI`       | [realmeUI](https://www.realme.com/) (Realme)                                                      |
| `FUNTOUCHOS`     | [FuntouchOS](https://www.vivo.com/funtouchos) (Older systems on Vivo devices)                     |
| `ORIGINOS`       | [OriginOS](https://www.vivo.com/originos) (Vivo)                                                  |
| `MAGICOS`        | [MagicOS](https://www.honor.com/) (HONOR)                                                         |
| `FLYME`          | [Flyme](https://flyme.com/) (Meizu)                                                               |
| `ONEUI`          | [OneUI](https://www.samsung.com/one-ui) (Samsung)                                                 |
| `OXYGENOS`       | [OxygenOS](https://www.oneplus.com/) (Older global systems on OnePlus devices)                    |
| `H2OS`           | [H2OS](https://www.oneplus.com/) (Older mainland China systems on OnePlus devices)                |
| `ZUI`            | [ZUI](https://zui.com/) (Older systems on Lenovo and Motorola devices)                            |
| `ZUXOS`          | [ZUXOS](https://zuxos.com/) (Lenovo, Motorola)                                                    |
| `REDMAGICOS`     | [RedMagicOS](https://www.nubia.com/) (RedMagic)                                                   |
| `NEBULAAIOS`     | [NebulaAIOS](https://www.nubia.com/) (Nubia)                                                      |
| `MYOS`           | [MyOS](https://www.nubia.com/) (ZTE, Nubia)                                                       |
| `MIFAVORUI`      | [MifavorUI](https://www.nubia.com/) (Older systems on ZTE devices)                                |
| `NUBIAUI`        | [NubiaUI](https://www.nubia.com/) (Older systems on Nubia devices)                                |
| `SMARTISANOS`    | [SmartisanOS](https://www.smartisan.com/os/) (Smartisan, Nut)                                     |
| `EUI`            | [EUI](https://www.tuyidesign.com/cases/leshi/) (LeEco)                                            |
| `OBRICUI`        | [ObricUI](https://www.doubao.com/) (Doubao Phone)                                                 |
| `ROGUI`          | [RogUI](https://www.asus.com/) (ASUS ROG Phone)                                                   |
| `OS360`          | [360OS](https://www.360os.com/) (360 phones)                                                      |
| `HARMONYOS`      | [HarmonyOS](https://www.harmonyos.com/) (Huawei, HONOR, based on AOSP)                            |
| `HARMONYOS_NEXT` | [HarmonyOS NEXT](https://www.harmonyos.com/) (HarmonyOS NEXT compatibility environment)           |
| `EMUI`           | [EMUI](https://www.huaweicentral.com/emui) (Older systems on Huawei and HONOR devices)            |
| `VISIONOS`       | [VisionOS](https://fans.hisense.com/forum-269-1.html) (Hisense)                                   |

`SystemProperties` is a tool provided by Android that can read the contents of `build.prop` during runtime, but this function is not open to developers.

So in order to avoid using reflection to access `SystemProperties` every time, BetterAndroid mirrors all methods of `SystemProperties`.

Now, you can directly access `SystemProperties` using non-reflective means.

> The following example

```kotlin
// For example, get the build ID of the current system.
val buildId = SystemProperties.get("ro.build.id")
// Get the build type of the current system.
val buildTags = SystemProperties.get("ro.system.build.tags")
// Get the CPU ABI list supported by the current device.
val abis = SystemProperties.get("ro.system.product.cpu.abilist")
```

BetterAndroid also provides an extension usage for it.

> The following example

```kotlin
// Determine whether the properties key exists.
// For example, some unique key values in ROM.
val isExists = SystemProperties.contains("ro.miui.ui.version.name")
```

### Intent Extension

::: tip Content of This Section

[Intent → Intent](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-intent)

[Intent → getSerializableExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-serializable-extra-compat)

[Intent → getParcelableExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-extra-compat)

[Intent → getParcelableArrayExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-extra-compat)

[Intent → getParcelableArrayListExtraCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-list-extra-compat)

Extensions for `Intent`.

:::

In normal cases, when we need to create an `Intent` for a specific component, we usually have to write something like `Intent(this, MyActivity::class.java)` manually.

Now, you can complete this directly with generics methods provided by BetterAndroid.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Assume MyActivity is your target component.
val intent = Intent<MyActivity>(context)
// You can also specify action and uri at creation time.
val intent = Intent<MyActivity>(Intent.ACTION_VIEW, "some://uri".toUri(), context)
```

BetterAndroid provides generic extensions based on `IntentCompat` to obtain `Serializable` and `Parcelable` data, as well as read `Parcelable` arrays and `ArrayList` data.

> The following example

```kotlin
// Assume this is your intent.
val intent: Intent
// Get data of serializable type.
val myData = intent.getSerializableExtraCompat<MyData>("my_key_name")
// Get data of parcelable type.
val myData = intent.getParcelableExtraCompat<MyData>("my_key_name")
```

The following is a comparison table of the original method and the compatibility method.

| Original Method               | Compatibility Method                |
| ----------------------------- | ----------------------------------- |
| `Intent.getSerializableExtra` | `Intent.getSerializableExtraCompat` |
| `Intent.getParcelableExtra`   | `Intent.getParcelableExtraCompat`   |

::: warning

Since `1.2.0`, `Bundle.getSerializableCompat` and `Bundle.getParcelableCompat` have been moved to the [Bundle Extension](#bundle-extension) below this section.

:::

### Bundle Extension

::: tip Content of This Section

[Bundle → getSerializableCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-serializable-compat)

[Bundle → getParcelableCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-compat)

[Bundle → getParcelableArrayCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-compat)

[Bundle → getParcelableArrayListCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-parcelable-array-list-compat)

[Bundle → getSparseParcelableArrayCompat](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/get-sparse-parcelable-array-compat)

Extensions for `Bundle`.

:::

BetterAndroid provides generic extensions based on `BundleCompat` to obtain `Serializable` and `Parcelable` data, as well as read `Parcelable` arrays, `ArrayList` and `SparseArray` data.

> The following example

```kotlin
// Assume this is your intent.
val intent: Intent
// Get data of serializable type.
val myData = intent.extras?.getSerializableCompat<MyData>("my_key_name")
// Get data of parcelable type.
val myData = intent.extras?.getParcelableCompat<MyData>("my_key_name")
```

The following is a comparison table of the original method and the compatibility method.

| Original Method          | Compatibility Method           |
| ------------------------ | ------------------------------ |
| `Bundle.getSerializable` | `Bundle.getSerializableCompat` |
| `Bundle.getParcelable`   | `Bundle.getParcelableCompat`   |

### Parcel Extension

::: tip Content of This Section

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

Extensions for `Parcel`.

:::

BetterAndroid provides extensions based on `ParcelCompat` for generic reads, reading into existing containers, and `Boolean` reads and writes.

> The following example

```kotlin
// Assume these are the parcels used for reading and writing.
val input: Parcel
val output: Parcel
// Read Parcelable data through generics.
val myData = input.readParcelableCompat<MyData>()
// You can also specify the Class and ClassLoader.
val myData = input.readParcelableCompat(MyData::class.java, loader = MyData::class.java.classLoader)
// Read data into an existing list.
val list = mutableListOf<MyData>()
input.readListCompat<MyData>(list)
// Write and read Boolean values.
output.writeBooleanCompat(true)
val enabled = input.readBooleanCompat()
```

::: warning

`Parcel.readParcelableListCompat` is only available in Android 10 and above, and `Parcel.readParcelableCreatorCompat` is only available in Android 11 and above.

:::

### Application Extension

::: tip Contents of This Section

[PackageInfoFlagsWrapper](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-package-info-flags-wrapper)

The `flags` attribute of `PackageInfo` wrapper.

[ApplicationInfoFlagsWrapper](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-application-info-flags-wrapper)

The `flags` attribute of `ApplicationInfo` wrapper.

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

Extensions for `Application`.

:::

BetterAndroid provides extended functions for `PackageManager`, `PackageInfo`, `ApplicationInfo` and other functions, so that you can use these functions more conveniently.

They are collectively classified as application extensions, meaning application-related functions.

Below are examples of how to use these extensions.

Get the `ComponentName` of a component class through generics.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Get the ComponentName of MainActivity.
val componentName = context.getComponentName<MainActivity>()
```

Determine whether the app has been installed.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// For example, determine whether Chrome is installed.
val hasChrome = context.packageManager.hasPackage("com.android.chrome")
```

Determine whether the app has a launchable `Activity`.

This function is mainly used to determine whether the app has an `Activity` that can be launched from the launcher.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// For example, determine the com.mydemo.test app.
val hasLaunchActivity = context.packageManager.hasLaunchActivity("com.mydemo.test")
```

::: warning

Starting from Android 10, even if the app does not have an `Activity` that declares `ACTION_MAIN` and `CATEGORY_LAUNCHER`,
its icon may still be displayed on the launcher, and clicking it will open the application information interface, but this does not mean that it has a launchable `Activity`.

:::

Get app's package information.

BetterAndroid provides an overloaded method with the same name for `getPackageInfo`, you don’t need to consider compatibility issues, just use `PackageInfoFlagsWrapper` as the parameter of `flags`.

The reason for overloading this method is that in Android 13, the official method of `Int` type `flags` was invalidated and a new solution was enabled,
however, no compatibility processing tools were provided, but it was later canceled in Android 14, which will cause great trouble to developers.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// For example, get Chrome's PackageInfo.
val packageInfo = context.packageManager.getPackageInfo("com.android.chrome")
// You can pass in one or more PackageInfoFlagsWrapper objects in the second parameter
// to set flags instead of using bit operations.
// PackageInfoFlagsWrapper is a wrapper mirror for all PackageInfo flags.
val packageInfo = context.packageManager
    .getPackageInfo("com.android.chrome", PackageInfoFlagsWrapper.GET_META_DATA)
```

::: tip

When you are not sure whether `PackageInfo` can be obtained successfully, you can replace the obtaining method with `getPackageInfoOrNull`,
so that if the acquisition fails, `null` will be returned instead of throwing an exception.

:::

Get a list of installed apps' package information.

BetterAndroid also provides an overloaded method with the same name for `getInstalledPackages`. You don't need to consider compatibility issues, just use `PackageInfoFlagsWrapper` as the parameter of `flags`.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Get a list of all installed apps' package information.
val packageInfos = context.packageManager.getInstalledPackages()
// Similarly, you can pass in one or more PackageInfoFlagsWrapper objects
// in the second parameter to set flags.
val packageInfos = context.packageManager.getInstalledPackages(PackageInfoFlagsWrapper.GET_META_DATA)
```

::: tip

Similarly, when you are not sure whether `PackageInfo` can be obtained successfully, you can replace the obtaining method with `getInstalledPackagesOrNull`.

:::

Query all launchable `Activities` of an app.

This method is implemented based on `queryIntentActivities` and `getLaunchIntentForPackage`, simplifying the acquisition process.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// For example, query all launchable activities of Chrome.
val launchActivities = context.packageManager.queryLaunchActivitiesForPackage("com.android.chrome")
```

::: tip

Similarly, when you are not sure whether `ResolveInfo` can be obtained successfully, you can replace the obtaining method with `queryLaunchActivitiesForPackageOrNull`.

:::

Determine whether the component declared by the app is enabled or in the default state.

BetterAndroid encapsulates the `getComponentEnabledSetting` method, you can use the following methods to determine the component status faster.

The default state is the state declared by the app itself in `AndroidManifest.xml`, or the enabled state if not declared.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Get the ComponentName of MainActivity.
val mainComponent = context.getComponentName<MainActivity>()
// Determine whether MainActivity is enabled.
val isEnabled = context.packageManager.isComponentEnabled(mainComponent)
```

Enable, disable, or reset components declared by the app.

BetterAndroid encapsulates the `setComponentEnabledSetting` method, you can use the following methods to complete this operation faster.

The reset operation will reset to the default state, which is the state declared by the app itself in `AndroidManifest.xml`, or the enabled state if not declared.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Get the ComponentName of MainActivity.
val mainComponent = context.getComponentName<MainActivity>()
// Enable MainActivity.
context.packageManager.enableComponent(mainComponent)
// Disable MainActivity.
context.packageManager.disableComponent(mainComponent)
// Reset MainActivity.
context.packageManager.resetComponent(mainComponent)
```

:::danger

Your app does not have permission to enable or disable components of other apps unless it is in the system user group.

:::

Get the version code of the apps.

`longVersionCode` is a new feature introduced in Android 9, it is an expanded version of `versionCode` and is used to solve the problem of insufficient digits in `versionCode`.

Since `versionCode` has been marked as invalid, and it is too cumbersome for developers to use `PackageInfoCompat.getLongVersionCode` provided by `androidx`,
this method is basically difficult to find.

The use of two version numbers at the same time will also cause problems, developers cause trouble.

For this purpose, BetterAndroid encapsulates the compatible implementation of version number, you don't need to think about `versionCode` and `longVersionCode` now.

You can directly use `versionCodeCompat` to get the version number of the apps, and its type will always remain is `Long`.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// For example, get the version number of Chrome.
val versionCode = context.packageManager.getPackageInfo("com.android.chrome").versionCodeCompat
```

Gets the CPU ABI name of the apps.

This is a hidden API, so BetterAndroid is obtained through reflection, and you may need to use it in some specific scenarios.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// For example, get Chrome's PackageInfo.
val packageInfo = context.packageManager.getPackageInfo("com.android.chrome")
// Get the main CPU ABI name.
val primaryCpuAbi = packageInfo.applicationInfo.primaryCpuAbi
// Get the secondary CPU ABI name.
val secondaryCpuAbi = packageInfo.applicationInfo.secondaryCpuAbi
```

Determines whether `ApplicationInfo` contains the specified `flags`.

BetterAndroid encapsulates the method of judging `flags` through bit operations, you can use the following method to complete this operation faster.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// For example, get Chrome's ApplicationInfo.
val applicationInfo = context.packageManager.getPackageInfo("com.android.chrome").applicationInfo
// Determine whether Chrome is a system app.
// You can pass in one or more ApplicationInfoFlagsWrapper objects
// to set flags instead of using bit operations.
// ApplicationInfoFlagsWrapper is a wrapper image for all ApplicationInfo flags.
// For ease of reading, all flags have the FLAG prefix removed in ApplicationInfoFlagsWrapper.
val isSystemApp = applicationInfo.hasFlags(ApplicationInfoFlagsWrapper.SYSTEM)
```

::: warning

In all of the above features, when it comes to querying package behavior outside of your own app,
Android 11 and later require the `QUERY_ALL_PACKAGES` permission or explicitly configure a `queries` property list.

Please refer to [Package visibility filtering on Android](https://developer.android.com/training/package-visibility).

:::

### Broadcast Extension

::: tip Contents of This Section

[Broadcast → registerReceiver](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/register-receiver)

[Broadcast → sendBroadcast](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/send-broadcast)

[BroadcastReceiver](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-broadcast-receiver)

Extensions for Broadcast.

:::

Broadcast is a very important feature in Android, which allows apps to communicate with each other.

BetterAndroid provides a dynamic registration solution at runtime for broadcast, you can send broadcasts and create `BoardcastReceiver` more easily.

You can use the following methods to send and receive normal broadcasts without declaring them in `AndroidManifest.xml`.

For example, we want to send a broadcast to `com.example.app`.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Send a normal broadcast to com.example.app.
context.sendBroadcast("com.example.app") {
    // Set action.
    action = "com.example.app.action.KNOCK"
    // Pass a string parameter.
    putExtra("greetings", "Hey you!")
}
// Specifying the receiver's package name parameter is optional,
// if you not fill in a package name, this will be received by all receivers
// added with the following action.
context.sendBroadcast {
    // Set action.
    action = "com.example.app.action.KNOCK"
    // Pass a string parameter.
    putExtra("greetings", "Hey there!")
}
```

In `com.example.app`, we can receive this broadcast like this.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Create intent filter.
val filter = IntentFilter().apply {
    // Specify the sender's action.
    addAction("com.example.app.action.KNOCK")
}
// (Solution 1) Directly register the broadcast receiver.
// The callback here is the onReceive method, which is synchronous (main thread).
val receiver = context.registerReceiver(filter) { context, intent ->
    // Get the passed string parameter.
    val greetings = intent.getStringExtra("greetings")
    // Use Toast to display the received parameter.
    context.toast(greetings)
}
// (Solution 2) Create the broadcast receiver method body.
val body = BroadcastReceiver { context, intent ->
    // Get the passed string parameter.
    val greetings = intent.getStringExtra("greetings")
    // Use Toast to display the received parameter.
    context.toast(greetings)
}
val receiver = context.registerReceiver(filter, body = body)
// You can unregister the broadcast receiver when you no longer need to receive broadcasts.
context.unregisterReceiver(receiver)
```

::: tip

You can set the `exported` parameter (default is `true`) in the `registerReceiver` method to determine whether the current broadcast receiver needs to add `Context.RECEIVER_EXPORTED`.

If your broadcast is not open to the outside apps, you can set it to `false`.

:::

::: warning

In Android 14 or higher, a runtime-registered broadcast receiver must specify an exported behavior to receive broadcasts from other apps. If the current target Android version is 14 and above,
you must ensure that the `exported` parameter is `true` to receive broadcasts from other apps, otherwise an exception will be thrown directly.

Please refer to [Runtime-registered broadcasts receivers must specify export behavior](https://developer.android.com/about/versions/14/behavior-changes-14#runtime-receivers-exported).

:::

### Clipboard Extension

::: tip Contents of This Section

[ClipDataBuilder](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-clip-data-builder)

`ClipData` builder.

[Clipboard → clipboardManager](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/clipboard-manager)

[Clipboard → copy](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/copy)

[Clipboard → listOfItems](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/list-of-items)

[Clipboard → primaryClipItems](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/primary-clip-items)

[Clipboard → primaryClipItemsOrNull](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/primary-clip-items-or-null)

[Clipboard → firstPrimaryClipItem](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/first-primary-clip-item)

[Clipboard → firstPrimaryClipItemOrNull](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/first-primary-clip-item-or-null)

[Clipboard → resolveMimeTypes](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/resolve-mime-types)

[Clipboard → ClipData](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/-clip-data)

Extensions for clipboard.

:::

The clipboard is a very important function that is often used in app development, but its use is not very user-friendly.

You need to use `getSystemService` to get `ClipboardManager`, and then use `setPrimaryClip` to set the clipboard content.

Of course, you can also use `getPrimaryClip` to read the clipboard content.

Sometimes we only need to set or read a string, but these operations require writing a lot of code, which is very unfriendly to developers.

For this reason, BetterAndroid provides a simpler solution for the clipboard, you can directly use the following methods to set or read the clipboard content.

Read the contents of the clipboard.

Now, you can directly replace `ClipData.getItemAt` and `ClipData.getItemCount` with `ClipData.listOfItems`.

This method will return a `List<ClipData.Item>`, you can use `firstOrNull` to get the first `ClipData.Item`, or use `isEmpty` to directly determine whether there is content in the clipboard.

Its benefits it means that you no longer need to consider whether the array will out of bounds.

If you only need to get a specific item, you can use `ClipboardManager.primaryClipItemsOrNull`.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Get the clipboard manager.
val manager = context.clipboardManager
// Get the copied text.
val copiedText = manager.firstPrimaryClipItemOrNull?.text
// Get the copied text by index.
val copiedSecondText = manager.primaryClipItemsOrNull(1)?.text
```

Copy a text to the clipboard.

You don't need to write `setPrimaryClip(ClipData.newPlainText("Lable", "Text"))` anymore, copying a text should be simple.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Copy a text to the clipboard.
context.clipboardManager.copy("Hello World!")
// Add a label to this text.
context.clipboardManager.copy("Hello World!", "MyText")
```

Copy HTML type text, `Uri`, `Intent` to the clipboard.

No matter what content you copy, you can do it using the `copy` method.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Copy HTML type text to the clipboard.
context.clipboardManager.copy("Hello World!", "<b>Hello World!</b>")
// Copy uri to clipboard.
context.clipboardManager.copy("some://uri".toUri())
// Copy uri to clipboard with mime type.
context.clipboardManager.copy("some://image.png".toUri(), "image/png")
// Copy intent to the clipboard.
context.clipboardManager.copy(Intent(Intent.ACTION_VIEW, "some://uri".toUri()))
```

If the mime type of a `Uri` is not known, you can resolve it first and then pass it to `copy`.

> The following example

```kotlin
// Assume this is your context.
val context: Context
val uri = "content://some/image".toUri()
// Resolve mime types.
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// Copy uri to clipboard.
context.clipboardManager.copy(uri, mimeTypes)
```

::: warning

The `copy(uri, label, resolver)` and `addUri(uri, resolver)` usages are deprecated.

Please use `uri.resolveMimeTypes(resolver)` to resolve mime types first, and then pass the result to `copy` or `addUri`.

:::

Copies the contents of a custom `ClipData` to the clipboard.

You can use the `ClipData` method to create a new `ClipData` object and then copy it to the clipboard.

> The following example

```kotlin
// Assume this is your context.
val context: Context
val uri = "some://uri".toUri()
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// Create ClipData object.
val clipData = ClipData("MyClip") {
    addPlainText("Hello World!")
    addHtmlText("Hello World!", "<b>Hello World!</b>")
    addUri(uri, mimeTypes)
    addIntent(Intent(Intent.ACTION_VIEW, uri))
}
// Copy to clipboard.
context.clipboardManager.copy(clipData)
```

You can also create it with `ClipDataBuilder` directly.

All `add...` methods in `ClipDataBuilder` return the builder itself, so you can chain calls and then use `build` to create a `ClipData`.

> The following example

```kotlin
// Assume this is your context.
val context: Context
val uri = "some://uri".toUri()
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// Create ClipData object with ClipDataBuilder.
val clipData = ClipDataBuilder()
    .addPlainText("Hello World!")
    .addHtmlText("Hello World!", "<b>Hello World!</b>")
    .addUri(uri, mimeTypes)
    .addIntent(Intent(Intent.ACTION_VIEW, uri))
    .build("MyClip")
// Copy to clipboard.
context.clipboardManager.copy(clipData)
```

Alternatively, use the `copy` DSL to do it directly.

> The following example

```kotlin
// Assume this is your context.
val context: Context
val uri = "some://uri".toUri()
val mimeTypes = uri.resolveMimeTypes(context.contentResolver)
// Copy custom ClipData content to the clipboard.
context.clipboardManager.copy {
    addPlainText("Hello World!")
    addHtmlText("Hello World!", "<b>Hello World!</b>")
    addUri(uri, mimeTypes)
    addIntent(Intent(Intent.ACTION_VIEW, uri))
}
```

If you want to copy an image to the clipboard, you can implement an extension function for `ClipDataBuilder` to do so.

The following extension function shows how to save a `Bitmap` to the system album and copy its `Uri` to the clipboard (no additional permissions required).

> The following example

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

In Android 10 or later, the contents of the clipboard cannot be read while your app is in the background unless your app is an input method (IME).

Please refer to [Limited access to clipboard data](https://developer.android.com/about/versions/10/privacy/changes#clipboard-data).

:::

### Service Extension

::: tip Content of This Section

[Service → startService](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-service)

[Service → startForegroundService](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-foreground-service)

[Service → startServiceOrElse](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-service-or-else)

[Service → startForegroundServiceOrElse](kdoc://system-extension/system-extension/com.highcapable.betterandroid.system.extension.component/start-foreground-service-or-else)

Extensions for `Service`.

:::

Similar to how to start `Activity`, when we need to start a `Service`, we need to use `Intent` to create an `Intent(this, MyService::class.java)`, and then call `startService(intent)` to start it.

This may not be very friendly to write, so BetterAndroid provides an extension for `Service`, now you can directly use the following method to start a `Service`.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Assume MyService is your target service.
context.startService<MyService>()
// You can create an intent using the following method.
context.startService<MyService> {
    // Add some extra parameters here.
    putExtra("key", "value")
}
```

If you need to start a `Service` of an external app, you can use the following method.

> The following example

```kotlin
// Assume this is your context.
val context: Context
// Assume that the app package you need to start is named com.example.app.
// Assume that the service class you need to start is named com.example.app.MyService.
context.startService("com.example.app", "com.example.app.MyService")
// You can still create an intent using the following method.
context.startService("com.example.app", "com.example.app.MyService") {
    // Add some extra parameters here.
    putExtra("key", "value")
}
```

::: tip

You can use `startServiceOrElse` and `startForegroundServiceOrElse` instead of `startService` and `startForegroundService` to determine whether the `Service` can be started successfully.

If the startup fails, this method will not throw an exception but return `false`.

:::

::: warning

In Android 8 or higher, in some cases, you may need to use `startForegroundService` to start a foreground service.

Please refer to [Background Execution Limits](https://developer.android.com/about/versions/oreo/background).

:::