/*
 * Better Android - Create more useful tool extensions for Android.
 * Copyright (C) 2019 HighCapable
 * https://github.com/BetterAndroid/BetterAndroid
 *
 * Apache License Version 2.0
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * This file is created by fankes on 2026/12/26.
 */
package com.highcapable.betterandroid.system.extension.lint.detector.fixture

import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestFiles
import com.android.tools.lint.checks.infrastructure.TestLintTask
import com.android.tools.lint.checks.infrastructure.TestMode
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.Severity
import org.junit.Assert

/**
 * Supplies component signatures and verifies complete applied fix batches.
 */
internal object ComponentUsageTestFiles {

    private val compat = arrayOf(
        TestFiles.java(
            """
            package androidx.core.content;
            import android.content.Intent;
            import android.os.Bundle;
            import android.os.Parcelable;
            import android.util.SparseArray;
            import java.io.Serializable;
            import java.util.ArrayList;
            public class IntentCompat {
                public static <T> T getParcelableExtra(Intent receiver, String name, Class<T> type) { return null; }
                public static <T extends Serializable> T getSerializableExtra(Intent receiver, String name, Class<T> type) { return null; }
                public static <T> Parcelable[] getParcelableArrayExtra(Intent receiver, String name, Class<T> type) { return null; }
                public static <T> ArrayList<T> getParcelableArrayListExtra(Intent receiver, String name, Class<? extends T> type) { return null; }
            }
            """
        ).indented(),
        TestFiles.java(
            """
            package androidx.core.os;
            import android.content.Intent;
            import android.os.Bundle;
            import android.os.Parcelable;
            import android.util.SparseArray;
            import java.io.Serializable;
            import java.util.ArrayList;
            public class BundleCompat {
                public static <T> T getParcelable(Bundle receiver, String name, Class<T> type) { return null; }
                public static <T extends Serializable> T getSerializable(Bundle receiver, String name, Class<T> type) { return null; }
                public static <T> Parcelable[] getParcelableArray(Bundle receiver, String name, Class<T> type) { return null; }
                public static <T> ArrayList<T> getParcelableArrayList(Bundle receiver, String name, Class<? extends T> type) { return null; }
                public static <T> SparseArray<T> getSparseParcelableArray(Bundle receiver, String name, Class<? extends T> type) { return null; }
            }
            """
        ).indented(),
        TestFiles.java(
            """
            package androidx.core.os;
            import android.os.Parcel;
            import android.os.Parcelable;
            import android.util.SparseArray;
            import java.io.Serializable;
            import java.util.ArrayList;
            import java.util.HashMap;
            import java.util.List;
            import java.util.Map;
            public class ParcelCompat {
                public static <T extends Parcelable> T readParcelable(Parcel p, ClassLoader loader, Class<T> type) { return null; }
                public static <T extends Serializable> T readSerializable(Parcel p, ClassLoader loader, Class<T> type) { return null; }
                public static <T> Object[] readArray(Parcel p, ClassLoader loader, Class<T> type) { return null; }
                public static <T> ArrayList<T> readArrayList(Parcel p, ClassLoader loader, Class<? extends T> type) { return null; }
                public static <T> SparseArray<T> readSparseArray(Parcel p, ClassLoader loader, Class<? extends T> type) { return null; }
                public static <K,V> HashMap<K,V> readHashMap(Parcel p, ClassLoader loader, Class<? extends K> key, Class<? extends V> value) { return null; }
                public static <T> void readList(Parcel p, List<? super T> out, ClassLoader loader, Class<T> type) {}
                public static <K,V> void readMap(Parcel p, Map<? super K,? super V> out, ClassLoader loader, Class<K> key, Class<V> value) {}
                public static <T> Parcelable[] readParcelableArrayTyped(Parcel p, ClassLoader loader, Class<T> type) { return null; }
                public static <T> List<T> readParcelableList(Parcel p, List<T> list, ClassLoader loader, Class<T> type) { return list; }
                public static <T> Parcelable.Creator<T> readParcelableCreator(Parcel p, ClassLoader loader, Class<T> type) { return null; }
                public static boolean readBoolean(Parcel p) { return false; }
                public static void writeBoolean(Parcel p, boolean value) {}
                public static <T> T[] readParcelableArray(Parcel p, ClassLoader loader, Class<T> type) { return null; }
            }
            """
        ).indented()
    )

    private val versionAnnotation = TestFiles.java(
        """
        package androidx.annotation;
        public @interface ChecksSdkIntAtLeast { int parameter() default -1; }
        """
    ).indented()

    private val androidVersion = TestFiles.kotlin(
        """
        package com.highcapable.betterandroid.system.extension.utils
        import android.os.Build
        import androidx.annotation.ChecksSdkIntAtLeast
        object AndroidVersion {
            const val T = 33
            const val U = 34
            @ChecksSdkIntAtLeast(parameter = 0)
            fun isAtLeast(target: Int) = Build.VERSION.SDK_INT >= target
        }
        """
    ).indented()

    private val extensions = TestFiles.kotlin(
        "src/com/highcapable/betterandroid/system/extension/component/Extensions.kt",
        """
        package com.highcapable.betterandroid.system.extension.component
        import android.content.Context
        import android.content.Intent
        import android.net.Uri
        import android.os.Bundle
        import android.os.Parcel
        import android.os.Parcelable
        import android.util.SparseArray
        import java.io.Serializable
        inline fun <reified T : Serializable> Intent.getSerializableExtraCompat(name: String): T? = TODO()
        fun <T : Serializable> Intent.getSerializableExtraCompat(type: Class<T>, name: String): T? = TODO()
        inline fun <reified T : Parcelable> Intent.getParcelableExtraCompat(name: String): T? = TODO()
        fun <T : Parcelable> Intent.getParcelableExtraCompat(type: Class<T>, name: String): T? = TODO()
        inline fun <reified T : Parcelable> Intent.getParcelableArrayExtraCompat(name: String): Array<out Parcelable>? = TODO()
        fun <T : Parcelable> Intent.getParcelableArrayExtraCompat(type: Class<T>, name: String): Array<out Parcelable>? = TODO()
        inline fun <reified T : Parcelable> Intent.getParcelableArrayListExtraCompat(name: String): ArrayList<T>? = TODO()
        fun <T : Parcelable> Intent.getParcelableArrayListExtraCompat(type: Class<T>, name: String): ArrayList<T>? = TODO()
        inline fun <reified T : Serializable> Bundle.getSerializableCompat(name: String): T? = TODO()
        fun <T : Serializable> Bundle.getSerializableCompat(type: Class<T>, name: String): T? = TODO()
        inline fun <reified T : Parcelable> Bundle.getParcelableCompat(name: String): T? = TODO()
        fun <T : Parcelable> Bundle.getParcelableCompat(type: Class<T>, name: String): T? = TODO()
        inline fun <reified T : Parcelable> Bundle.getParcelableArrayCompat(name: String): Array<out Parcelable>? = TODO()
        fun <T : Parcelable> Bundle.getParcelableArrayCompat(type: Class<T>, name: String): Array<out Parcelable>? = TODO()
        inline fun <reified T : Parcelable> Bundle.getParcelableArrayListCompat(name: String): ArrayList<T>? = TODO()
        fun <T : Parcelable> Bundle.getParcelableArrayListCompat(type: Class<T>, name: String): ArrayList<T>? = TODO()
        inline fun <reified T : Parcelable> Bundle.getSparseParcelableArrayCompat(name: String): SparseArray<T>? = TODO()
        fun <T : Parcelable> Bundle.getSparseParcelableArrayCompat(type: Class<T>, name: String): SparseArray<T>? = TODO()
        inline fun <reified T : Parcelable> Parcel.readParcelableCompat(loader: ClassLoader? = null): T? = TODO()
        fun <T : Parcelable> Parcel.readParcelableCompat(type: Class<T>, loader: ClassLoader? = null): T? = TODO()
        inline fun <reified T : Serializable> Parcel.readSerializableCompat(loader: ClassLoader? = null): T? = TODO()
        fun <T : Serializable> Parcel.readSerializableCompat(type: Class<T>, loader: ClassLoader? = null): T? = TODO()
        inline fun <reified T> Parcel.readArrayCompat(loader: ClassLoader? = null): Array<Any?>? = TODO()
        fun <T> Parcel.readArrayCompat(type: Class<T>, loader: ClassLoader? = null): Array<Any?>? = TODO()
        inline fun <reified T> Parcel.readArrayListCompat(loader: ClassLoader? = null): ArrayList<T>? = TODO()
        fun <T> Parcel.readArrayListCompat(type: Class<out T>, loader: ClassLoader? = null): ArrayList<T>? = TODO()
        inline fun <reified T> Parcel.readSparseArrayCompat(loader: ClassLoader? = null): SparseArray<T>? = TODO()
        fun <T> Parcel.readSparseArrayCompat(type: Class<out T>, loader: ClassLoader? = null): SparseArray<T>? = TODO()
        inline fun <reified K, reified V> Parcel.readHashMapCompat(loader: ClassLoader? = null): HashMap<K, V>? = TODO()
        fun <K, V> Parcel.readHashMapCompat(keyType: Class<out K>, valueType: Class<out V>, loader: ClassLoader? = null): HashMap<K, V>? = TODO()
        inline fun <reified T> Parcel.readListCompat(outVal: MutableList<in T>, loader: ClassLoader? = null): Unit = TODO()
        fun <T> Parcel.readListCompat(outVal: MutableList<in T>, type: Class<T>, loader: ClassLoader? = null): Unit = TODO()
        inline fun <reified K, reified V> Parcel.readMapCompat(outVal: MutableMap<in K, in V>, loader: ClassLoader? = null): Unit = TODO()
        fun <K, V> Parcel.readMapCompat(
            outVal: MutableMap<in K, in V>,
            keyType: Class<K>,
            valueType: Class<V>,
            loader: ClassLoader? = null
        ): Unit = TODO()
        inline fun <reified T> Parcel.readParcelableArrayTypedCompat(loader: ClassLoader? = null): Array<out Parcelable>? = TODO()
        fun <T> Parcel.readParcelableArrayTypedCompat(type: Class<T>, loader: ClassLoader? = null): Array<out Parcelable>? = TODO()
        inline fun <reified T> Parcel.readParcelableListCompat(list: MutableList<T>, loader: ClassLoader? = null): MutableList<T> = TODO()
        fun <T> Parcel.readParcelableListCompat(list: MutableList<T>, type: Class<T>, loader: ClassLoader? = null): MutableList<T> = TODO()
        inline fun <reified T> Parcel.readParcelableCreatorCompat(loader: ClassLoader? = null): Parcelable.Creator<T>? = TODO()
        fun <T> Parcel.readParcelableCreatorCompat(type: Class<T>, loader: ClassLoader? = null): Parcelable.Creator<T>? = TODO()
        fun Parcel.readBooleanCompat(): Boolean = TODO()
        fun Parcel.writeBooleanCompat(value: Boolean): Unit = TODO()
        inline fun <reified T : Any> Intent(packageContext: Context): Intent = TODO()
        inline fun <reified T : Any> Intent(action: String, uri: Uri, packageContext: Context): Intent = TODO()
        """
    ).indented()

    fun source(body: String) = TestFiles.kotlin("src/test/Calls.kt", """
        package test
        import android.content.Context
        import android.content.Intent
        import android.net.Uri
        import android.os.Bundle
        import android.os.Parcel
        import android.os.Parcelable
        import android.graphics.Point
        import android.util.SparseArray
        import androidx.core.content.IntentCompat
        import androidx.core.os.BundleCompat
        import androidx.core.os.ParcelCompat
        import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
        import java.io.Serializable
        abstract class Foo : Parcelable, Serializable
        abstract class Bar : Foo()
        $body
    """.trimIndent())

    fun lint(issue: Issue, vararg files: TestFile, minSdk: Int = 21): TestLintTask = TestLintTask.lint()
        .issues(issue)
        .files(TestFiles.manifest().minSdk(minSdk), *compat, versionAnnotation, androidVersion, extensions, *files)
        .testModes(TestMode.DEFAULT)

    fun checkFixes(issue: Issue, body: String, count: Int, vararg expected: String, minSdk: Int = 21) {
        val result = lint(issue, source(body), minSdk = minSdk).run()
            .expectCount(count, Severity.INFORMATIONAL)
            .expectErrorCount(0)
        var applied: String? = null
        result.verifyFixes().verifyFixedFileSyntax(true).applyFixes({ _, fixes -> fixes.firstOrNull() }) { _, file, contents ->
            if (file.name == "Calls.kt" && contents != null) applied = contents.toString(Charsets.UTF_8)
        }
        val fixed = applied ?: throw AssertionError("The complete Quick Fix batch was not applied")
        val compact = fixed.replace("\\s+".toRegex(), "")
        expected.forEach {
            Assert.assertTrue("Missing fixed expression: $it\n$fixed", compact.contains(it.replace("\\s+".toRegex(), "")))
        }
        lint(issue, TestFiles.kotlin("src/test/Calls.kt", fixed), minSdk = minSdk).run().expectClean()
    }
}