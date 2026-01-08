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

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName

/**
 * Constants for Metro code generation using KotlinPoet.
 * Centralizes all package names and class references used during code generation.
 */
object MetroCodeGenConstants {
    // Package names
    const val CORE_METRO_PACKAGE = "com.google.samples.apps.nowinandroid.core.metro.application"
    const val METRO_PACKAGE = "dev.zacsweers.metro"
    const val DAGGER_QUALIFIERS_PACKAGE = "dagger.hilt.android.qualifiers"
    
    // Core Metro classes
    val METRO_APP_SCOPE = ClassName(CORE_METRO_PACKAGE, "MetroAppScope")
    val APP_GRAPH = ClassName(CORE_METRO_PACKAGE, "AppGraph")
    val METRO_APP_COMPONENT_FACTORY = ClassName(CORE_METRO_PACKAGE, "MetroAppComponentFactory")
    
    // Metro annotations and functions
    val DEPENDENCY_GRAPH = ClassName(METRO_PACKAGE, "DependencyGraph")
    val PROVIDES = ClassName(METRO_PACKAGE, "Provides")
    val CREATE_GRAPH = MemberName(METRO_PACKAGE, "createGraph")
    
    // Android and Dagger classes
    val APPLICATION_CONTEXT = ClassName(DAGGER_QUALIFIERS_PACKAGE, "ApplicationContext")
    val APPLICATION = ClassName("android.app", "Application")
    val CONTEXT = ClassName("android.content", "Context")
    val KEEP = ClassName("androidx.annotation", "Keep")
}
