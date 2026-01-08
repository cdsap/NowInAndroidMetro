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

package com.google.samples.apps.nowinandroid.core.metro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.google.samples.apps.nowinandroid.core.metro.activity.ActivityRetainedGraph
import com.google.samples.apps.nowinandroid.core.metro.activity.ActivityRetainedScope

import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provider
import kotlin.reflect.KClass

/**
 * A [ViewModelProvider.Factory] that uses an injected map of [KClass] to [Provider] of [ViewModel]
 * to create ViewModels.
 */
@ContributesBinding(ActivityRetainedScope::class)
@Inject
class MetroViewModelFactory(val activityRetainedGraph: ActivityRetainedGraph) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
        val viewModelGraph = viewModelGraph(extras)

        viewModelGraph.assistedFactoryProviders[modelClass]?.let { factory ->
            return factory().create(extras) as T
        }

        viewModelGraph.viewModelProviders[modelClass]?.let { provider ->
            return provider() as T
        }

        throw IllegalArgumentException("Unknown model class $modelClass")
    }

    fun <FactoryType : ManualViewModelAssistedFactory> createManuallyAssistedFactory(
        factoryClass: KClass<FactoryType>,
    ): Provider<FactoryType> {
        val viewModelGraph = viewModelGraph(CreationExtras.Empty)
        viewModelGraph.manualAssistedFactoryProviders[factoryClass]?.let { provider ->
            @Suppress("UNCHECKED_CAST")
            return provider as Provider<FactoryType>
        }
        error("No manual viewModel provider found for $factoryClass")
    }

    fun viewModelGraph(extras: CreationExtras): ViewModelGraph =
        (activityRetainedGraph as ViewModelGraph.Factory).create(extras)
}