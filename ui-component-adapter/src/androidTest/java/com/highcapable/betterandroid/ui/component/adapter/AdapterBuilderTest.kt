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
 * This file is created by fankes on 2026/12/20.
 */
package com.highcapable.betterandroid.ui.component.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ListView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.highcapable.betterandroid.ui.component.adapter.factory.BaseAdapter
import com.highcapable.betterandroid.ui.component.adapter.factory.PagerAdapter
import com.highcapable.betterandroid.ui.component.adapter.factory.RecyclerAdapter
import com.highcapable.betterandroid.ui.component.adapter.viewholder.delegate.base.ViewHolderDelegate
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit

/**
 * Checks adapter builder binding, events and list updates.
 */
@RunWith(AndroidJUnit4::class)
class AdapterBuilderTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val delegate = object : ViewHolderDelegate<TextView>() {
        override fun create(context: Context, parent: ViewGroup?) = TextView(context)
        override fun getView(instance: TextView) = instance
    }

    @Test
    fun baseAdapterRebindsNullAndSkipsRemovedItems() = onMain {
        val items = mutableListOf("first", null)
        val events = mutableListOf<String>()
        val adapter = BaseAdapter<String?>(context) {
            onBindData { items }
            onBindItemId { entity, _ -> if (entity == null) 42L else 10L }
            onBindItemView(delegate) { view, entity, _ -> view.text = entity ?: "empty" }
            onItemViewClick(id = 42L) { _, entity, position -> events += "click:$entity:$position" }
            onItemViewLongClick { _, entity, position ->
                events += "long:$entity:$position"
                true
            }
        }

        val first = adapter.getView(0, null, null) as TextView
        Assert.assertEquals("first", first.text.toString())
        val reused = adapter.getView(1, first, null)
        Assert.assertSame(first, reused)
        Assert.assertEquals("empty", first.text.toString())
        Assert.assertEquals(42L, adapter.getItemId(1))

        reused.performClick()
        Assert.assertTrue(reused.performLongClick())
        items.clear()
        reused.performClick()

        Assert.assertEquals(listOf("click:null:1", "long:null:1"), events)
        Assert.assertEquals(1L, adapter.getItemId(1))
    }

    @Test
    fun listViewDispatchesNullThroughOwnerListeners() = onMain {
        val owner = ListView(context)
        val events = mutableListOf<String?>()
        val adapter = BaseAdapter<String?>(context) {
            onBindData { listOf(null) }
            onBindItemView(delegate)
            onItemViewClick { _, entity, _ -> events += entity }
            onItemViewLongClick { _, entity, _ -> events.add(entity) }
        }
        val view = adapter.getView(0, null, owner)

        owner.performItemClick(view, 0, 0L)
        Assert.assertTrue(owner.onItemLongClickListener.onItemLongClick(owner, view, 0, 0L))

        Assert.assertEquals(listOf(null, null), events)
    }

    @Test
    fun baseAdapterPreservesBindingFailures() = onMain {
        val failures = listOf(ClassCastException("Business binding failed."), IllegalArgumentException("Invalid content."))

        failures.forEach { failure ->
            val adapter = BaseAdapter<String>(context) {
                onBindData { listOf("item") }
                onBindItemView(delegate) { _, _, _ -> throw failure }
            }

            assertBindingFailure(failure) { adapter.getView(0, null, null) }
        }
    }

    @Test
    fun pagerBindsNullAtItsPagePosition() = onMain {
        val parent = FrameLayout(context)
        val adapter = PagerAdapter<String?>(context) {
            onBindData { listOf("first", null) }
            onBindPageView(delegate) { view, entity, position -> view.text = "$position:$entity" }
        }

        val page = adapter.instantiateItem(parent, 1) as TextView

        Assert.assertEquals(2, adapter.count)
        Assert.assertEquals("1:null", page.text.toString())
    }

    @Test
    fun pagerStillBindsPagesWithoutADataSet() = onMain {
        val parent = FrameLayout(context)
        val repeated = PagerAdapter(context) {
            dataSetCount = 2
            onBindPageView(delegate) { view, _, position -> view.text = "page $position" }
        }
        val distinct = PagerAdapter(context) {
            onBindPageView(delegate) { view, _, _ -> view.text = "first" }
            onBindPageView(delegate) { view, _, _ -> view.text = "second" }
        }

        Assert.assertEquals("page 1", (repeated.instantiateItem(parent, 1) as TextView).text.toString())
        Assert.assertEquals("second", (distinct.instantiateItem(parent, 1) as TextView).text.toString())
    }

    @Test
    fun pagerAdapterPreservesBindingFailures() = onMain {
        val failures = listOf(ClassCastException("Business binding failed."), IllegalArgumentException("Invalid content."))

        failures.forEach { failure ->
            val adapter = PagerAdapter<String>(context) {
                onBindData { listOf("item") }
                onBindPageView(delegate) { _, _, _ -> throw failure }
            }

            assertBindingFailure(failure) { adapter.instantiateItem(FrameLayout(context), 0) }
        }
    }

    @Test
    fun recyclerBindsNullBetweenHeaderAndFooterAndDispatchesItsEvents() = onMain {
        val events = mutableListOf<String>()
        val adapter = RecyclerAdapter<String?>(context) {
            onBindData { listOf(null) }
            onBindItemId { entity, position -> if (entity == null) 42L + position else 10L }
            onBindViewType { entity, _ -> if (entity == null) 2 else 1 }
            onBindHeaderView(delegate) { it.text = "header" }
            onBindFooterView(delegate) { it.text = "footer" }
            onBindItemView(delegate, viewType = 2) { view, entity, _ -> view.text = entity ?: "empty" }
            onItemViewClick(id = 42L) { _, entity, position -> events += "click:$entity:$position" }
            onItemViewLongClick(viewType = 2) { _, entity, position -> events.add("long:$entity:$position") }
        }
        val recycler = RecyclerView(context).apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = adapter
        }

        Assert.assertEquals(3, adapter.itemCount)
        Assert.assertEquals(2, adapter.getItemViewType(1))
        Assert.assertEquals(42L, adapter.getItemId(1))
        val size = View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY)
        recycler.measure(size, size)
        recycler.layout(0, 0, 1000, 1000)
        val views = (0..2).map { recycler.findViewHolderForAdapterPosition(it)!!.itemView as TextView }

        Assert.assertEquals(listOf("header", "empty", "footer"), views.map { it.text.toString() })
        views.forEach { it.performClick() }
        Assert.assertTrue(views[1].performLongClick())
        Assert.assertEquals(listOf("click:null:0", "long:null:0"), events)
    }

    @Test
    fun recyclerDistinguishesInitialNullItemFromNullList() = onMain {
        val adapter = RecyclerAdapter<String?>(context) {
            onBindDiffer(areItemsTheSame = { old, new -> old == new }, areContentsTheSame = { old, new -> old == new })
            onBindItemView(delegate) { view, entity, _ -> view.text = entity ?: "empty" }
        }

        adapter.submitList(listOf(null))
        Assert.assertEquals(1, adapter.itemCount)
        val holder = adapter.createViewHolder(FrameLayout(context), 0)
        adapter.bindViewHolder(holder, 0)
        Assert.assertEquals("empty", (holder.itemView as TextView).text.toString())

        adapter.submitList(null)
        Assert.assertEquals(0, adapter.itemCount)
    }

    @Test
    fun recyclerRebindsNullAfterAsyncWrapperSubmission() {
        val committed = CountDownLatch(1)
        val adapter = RecyclerAdapter<String?>(context) {
            onBindDiffer(areItemsTheSame = { _, _ -> true }, areContentsTheSame = { old, new -> old == new })
            onBindItemView(delegate) { view, entity, _ -> view.text = entity ?: "empty" }
        }
        val holder = onMain {
            adapter.submitList(listOf("first"))
            val holder = adapter.createViewHolder(FrameLayout(context), 0)
            adapter.bindViewHolder(holder, 0)
            Assert.assertEquals("first", (holder.itemView as TextView).text.toString())

            adapter.wrapper.submitList(listOf(null)) { committed.countDown() }
            holder
        }

        Assert.assertTrue(committed.await(5, TimeUnit.SECONDS))
        onMain {
            adapter.bindViewHolder(holder, 0)
            Assert.assertEquals("empty", (holder.itemView as TextView).text.toString())
        }
    }

    @Test
    fun recyclerAdapterPreservesItemHeaderAndFooterBindingFailures() = onMain {
        val failures = listOf(ClassCastException("Business binding failed."), IllegalArgumentException("Invalid content."))

        failures.forEach { failure ->
            val adapter = RecyclerAdapter<String>(context) {
                onBindData { listOf("item") }
                onBindHeaderView(delegate) { throw failure }
                onBindItemView(delegate) { _, _, _ -> throw failure }
                onBindFooterView(delegate) { throw failure }
            }

            (0..2).forEach { position ->
                val holder = adapter.createViewHolder(FrameLayout(context), adapter.getItemViewType(position))

                assertBindingFailure(failure) { adapter.bindViewHolder(holder, position) }
            }
        }
    }

    private fun assertBindingFailure(expected: RuntimeException, bind: () -> Unit) {
        val actual = Assert.assertThrows(RuntimeException::class.java) { bind() }

        if (expected is ClassCastException) {
            Assert.assertEquals(IllegalStateException::class.java, actual.javaClass)
            Assert.assertEquals("A type cast failed while binding the view holder.", actual.message)
            Assert.assertSame(expected, actual.cause)
        } else Assert.assertSame(expected, actual)
    }

    private fun <T> onMain(block: () -> T): T {
        val task = FutureTask(block)
        InstrumentationRegistry.getInstrumentation().runOnMainSync(task)

        return task.get()
    }
}