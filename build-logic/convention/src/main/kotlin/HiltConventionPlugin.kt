/*
 * Copyright 2023 The Android Open Source Project
 *
 *   Licensed under the Apache License, Version 2.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 */

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import com.android.build.gradle.api.AndroidBasePlugin
import com.google.samples.apps.nowinandroid.libs
import dev.zacsweers.metro.gradle.MetroGradleSubplugin
import dev.zacsweers.metro.gradle.MetroPluginExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

private const val METRO_PACKAGE_NAME = "com.google.samples.apps.nowinandroid.di"
private const val METRO_APP_COMPONENT_FACTORY =
    "$METRO_PACKAGE_NAME.GeneratedMetroAppComponentFactory"
private const val APP_COMPONENT_FACTORY_KEY = "appComponentFactory"

class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            val useMetro = providers.gradleProperty("useMetro")
                .map { it.toBoolean() }
                .getOrElse(false)

            if (useMetro) {
                metro()
            } else {
                hilt()
            }

            // Add support for Jvm Module, base on org.jetbrains.kotlin.jvm
            pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
                dependencies {
                    "implementation"(libs.findLibrary("hilt.core").get())
                    "implementation"(libs.findLibrary("metro.runtime").get())
                }
            }

            /** Add support for Android modules, based on [AndroidBasePlugin] */
            pluginManager.withPlugin("com.android.base") {
                // Configure conditional source sets for Metro/Hilt
                configureAndroidSourceSets(useMetro)

                // Configure test runner
                configureTestRunner()

                dependencies {
                    "implementation"(libs.findLibrary("hilt.android").get())
                    "implementation"(project(":core:metro"))
                }
            }
        }
    }
}

private fun Project.configureAndroidSourceSets(useMetro: Boolean) {
    val kotlinSourceDir = if (useMetro) "src/metro/kotlin" else "src/hilt/kotlin"

    listOf(
        extensions.findByType<ApplicationExtension>(),
        extensions.findByType<LibraryExtension>(),
    ).forEach { extension ->
        extension?.sourceSets {
            getByName("main") {
                java.srcDir(kotlinSourceDir)
            }
        }
    }
}

private fun Project.configureTestRunner() {
    listOf(
        extensions.findByType<ApplicationExtension>(),
        extensions.findByType<LibraryExtension>(),
    ).forEach { extension ->
        extension?.defaultConfig {
            testInstrumentationRunner =
                "com.google.samples.apps.nowinandroid.core.metro.test.MetroTestRunner"
        }
    }
}

private fun Project.metro() {
    apply<MetroGradleSubplugin>()

    configure<MetroPluginExtension> {
        interop {
            includeDagger()
        }
    }

    // Generate MetroGraph before Metro compilation
    configureMetroGraphGeneration()
}

private fun Project.configureMetroGraphGeneration() {
    pluginManager.withPlugin("org.jetbrains.kotlin.android") {
        val isAppModule = extensions.findByType<ApplicationExtension>() != null

        // Generate MetroGraph for main source set only in app modules
        val generateMetroGraphMain = if (isAppModule) {
            registerMetroGraphTask(
                taskName = "generateMetroGraphMain",
                sourceSetName = "main",
                outputPath = "generated/source/metro/main/kotlin",
            )
        } else {
            null
        }

        val generateMetroGraphAndroidTest = registerMetroGraphTask(
            taskName = "generateMetroGraphAndroidTest",
            sourceSetName = "androidTest",
            outputPath = "generated/source/metro/androidTest/kotlin",
        )

        // Make all Kotlin compilation tasks depend on generation (handles flavors)
        if (isAppModule) {
            tasks.matching {
                it.name.startsWith("compile") && it.name.contains("Kotlin") && !it.name.contains("AndroidTest")
            }.configureEach {
                dependsOn(generateMetroGraphMain!!)
            }
        }

        tasks.matching {
            it.name.startsWith("compile") && it.name.contains("AndroidTestKotlin")
        }.configureEach {
            dependsOn(generateMetroGraphAndroidTest)
        }
    }
}

private fun Project.registerMetroGraphTask(
    taskName: String,
    sourceSetName: String,
    outputPath: String,
) = tasks.register<GenerateMetroGraphTask>(taskName) {
    packageName.set(METRO_PACKAGE_NAME)
    appComponentFactoryClass.set(METRO_APP_COMPONENT_FACTORY)
    outputDir.set(layout.buildDirectory.dir(outputPath))
    manifestFile.set(layout.buildDirectory.file("$outputPath/manifest/AndroidManifest.xml"))
}.also { taskProvider ->
    // Add generated sources to Kotlin source set
    extensions.findByType<KotlinProjectExtension>()?.apply {
        sourceSets.findByName(sourceSetName)?.apply {
            kotlin.srcDir(taskProvider.flatMap { it.outputDir })
        }
    }

    // Add generated manifest using variant API (has highest priority per documentation)
    listOf(
        extensions.findByType<ApplicationAndroidComponentsExtension>(),
        extensions.findByType<LibraryAndroidComponentsExtension>(),
    ).forEach { componentsExtension ->
        componentsExtension?.onVariants { variant ->
            // Check if this variant uses the correct source set
            val matchesSourceSet = when (sourceSetName) {
                "main" -> !variant.name.contains("Test")
                "androidTest" -> variant.name.contains("AndroidTest")
                else -> false
            }

            if (matchesSourceSet) {
                variant.sources.manifests.addGeneratedManifestFile(
                    taskProvider,
                    GenerateMetroGraphTask::manifestFile,
                )
            }
        }
    }
}

private fun Project.hilt() {
    apply(plugin = "com.google.devtools.ksp")

    pluginManager.withPlugin("com.android.base") {
        apply(plugin = "dagger.hilt.android.plugin")
    }

    dependencies {
        "ksp"(libs.findLibrary("hilt.compiler").get())
    }
}
