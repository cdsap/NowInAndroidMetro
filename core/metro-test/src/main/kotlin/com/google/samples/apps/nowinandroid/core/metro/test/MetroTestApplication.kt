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

import android.app.Application
import com.google.samples.apps.nowinandroid.core.metro.application.AppGraph
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.MembersInjector

@ContributesTo(AppScope::class)
interface MetroTestApplicationModule {
    @Binds
    @IntoMap
    @ClassKey(MetroTestApplication::class)
    fun bindsMetroTestApplication(instance: MembersInjector<MetroTestApplication>): MembersInjector<Application>
}

class MetroTestApplication : Application() {
    @Inject
    lateinit var appGraph: AppGraph
}