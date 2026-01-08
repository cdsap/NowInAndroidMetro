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

import androidx.test.core.app.ApplicationProvider
import com.google.samples.apps.nowinandroid.core.metro.MetroConfig
import dagger.hilt.android.testing.HiltAndroidRule
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

/**
 * Unified injection rule that automatically works for both Metro and Hilt builds.
 *
 * Usage:
 * ```kotlin
 * class MyTest {
 *     @get:Rule
 *     val injection = InjectionRule(this)
 *
 *     @Inject
 *     lateinit var repository: TopicsRepository
 *
 *     // Injection happens automatically during rule setup
 * }
 * ```
 *
 * The rule automatically detects whether you're running a Metro or Hilt build
 * and uses the appropriate injection mechanism:
 * - Metro builds: Uses Metro's MembersInjector with AppGraph
 * - Hilt builds: Delegates to HiltAndroidRule
 */
class InjectionRule(private val testInstance: MetroTest) : TestRule {

    private val delegateRule: TestRule by lazy {
        if (MetroConfig.USE_METRO) {
            // Metro build: use Metro injection
            MetroInjectionRule(testInstance)
        } else {
            // Hilt build: use HiltAndroidRule
            HiltAndroidRule(testInstance)
        }
    }

    /**
     * Manually trigger injection if needed.
     */
    fun inject() {
        when (val rule = delegateRule) {
            is HiltAndroidRule -> rule.inject()
            is MetroInjectionRule -> rule.inject()
        }
    }

    override fun apply(base: Statement, description: Description): Statement {
        return delegateRule.apply(base, description)
    }

    /**
     * Internal rule for Metro injection.
     * Mirrors HiltAndroidRule's behavior but uses Metro's graph.
     */
    private class MetroInjectionRule(
        private val testInstance: MetroTest,
    ) : TestRule {
        private val metroTestApplication =
            ApplicationProvider.getApplicationContext<MetroTestApplication>()
        lateinit var testAppGraph: TestAppGraph
        fun inject() {
            if (!::testAppGraph.isInitialized) {
                testAppGraph =
                    (metroTestApplication.appGraph as TestAppGraph.Factory).createTestAppGraph()
            }
            testAppGraph.testMembersInjector[testInstance::class]!!.injectMembers(testInstance)
        }

        override fun apply(base: Statement, description: Description): Statement {
            return object : Statement() {
                override fun evaluate() {
                    // Run the actual test
                    base.evaluate()
                }
            }
        }
    }
}