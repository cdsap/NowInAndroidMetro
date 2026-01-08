/*
 * Copyright 2025 The Android Open Source Project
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
 */

package com.google.samples.apps.nowinandroid.core.metro.test

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.MembersInjector
import dev.zacsweers.metro.Multibinds
import kotlin.reflect.KClass

@GraphExtension(scope = TestAppScope::class)
interface TestAppGraph {

    @Multibinds(allowEmpty = true)
    val testMembersInjector: Map<KClass<*>, MembersInjector<MetroTest>>

    @ContributesTo(AppScope::class)
    @GraphExtension.Factory
    fun interface Factory {
        // Must have different function signature from other graph factories.
        // This used to be named "create" and it was colliding with ActivityRetainedGraph.Factory
        fun createTestAppGraph(): TestAppGraph
    }
}