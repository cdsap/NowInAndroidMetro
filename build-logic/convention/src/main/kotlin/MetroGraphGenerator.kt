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

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.TypeSpec
import java.io.File
import MetroCodeGenConstants.APPLICATION
import MetroCodeGenConstants.APPLICATION_CONTEXT
import MetroCodeGenConstants.CONTEXT
import MetroCodeGenConstants.DEPENDENCY_GRAPH
import MetroCodeGenConstants.METRO_APP_SCOPE
import MetroCodeGenConstants.PROVIDES

/**
 * Generates the MetroGraph interface with DependencyGraph annotation.
 */
object MetroGraphGenerator {
    
    fun generate(packageName: String, outputDir: File) {
        FileSpec.builder(packageName, "MetroGraph")
            .addType(buildMetroGraphInterface())
            .indent("    ")
            .build()
            .writeTo(outputDir)
    }

    private fun buildMetroGraphInterface() = TypeSpec.interfaceBuilder("MetroGraph")
        .addAnnotation(buildDependencyGraphAnnotation())
        .addFunction(buildProvideContextFunction())
        .build()

    private fun buildDependencyGraphAnnotation() = AnnotationSpec.builder(DEPENDENCY_GRAPH)
        .addMember("scope = %T::class", METRO_APP_SCOPE)
        .build()

    private fun buildProvideContextFunction() = FunSpec.builder("provideContext")
        .addAnnotation(APPLICATION_CONTEXT)
        .addAnnotation(PROVIDES)
        .addParameter(
            ParameterSpec.builder("application", APPLICATION)
                .addAnnotation(APPLICATION_CONTEXT)
                .build()
        )
        .returns(CONTEXT)
        .addStatement("return application")
        .addKdoc(
            """
            Due to limitation with ApplicationContext annotation, we have this duplicate Provides below.
            If we simply used a different qualifier like @Named("ApplicationContext"),
            then this would not be required.
            """.trimIndent()
        )
        .build()
}
