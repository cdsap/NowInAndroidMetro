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
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.TypeSpec
import java.io.File
import MetroCodeGenConstants.APPLICATION
import MetroCodeGenConstants.APP_GRAPH
import MetroCodeGenConstants.CREATE_GRAPH
import MetroCodeGenConstants.KEEP
import MetroCodeGenConstants.METRO_APP_COMPONENT_FACTORY

/**
 * Generates the GeneratedMetroAppComponentFactory class that extends MetroAppComponentFactory.
 */
object MetroAppComponentFactoryGenerator {
    
    fun generate(packageName: String, outputDir: File) {
        FileSpec.builder(packageName, "GeneratedMetroAppComponentFactory")
            .addType(buildFactoryClass(packageName))
            .indent("    ")
            .build()
            .writeTo(outputDir)
    }

    private fun buildFactoryClass(packageName: String) = TypeSpec.classBuilder("GeneratedMetroAppComponentFactory")
        .superclass(METRO_APP_COMPONENT_FACTORY)
        .addAnnotation(KEEP)
        .addFunction(buildCreateAppGraphFunction(packageName))
        .build()

    private fun buildCreateAppGraphFunction(packageName: String): FunSpec {
        val appGraphFactory = APP_GRAPH.nestedClass("Factory")
        val metroGraph = ClassName(packageName, "MetroGraph")
        
        return FunSpec.builder("createAppGraph")
            .addModifiers(KModifier.OVERRIDE)
            .addParameter("app", APPLICATION)
            .returns(APP_GRAPH)
            .addStatement("return (%M<%T>() as %T).create(app)", CREATE_GRAPH, metroGraph, appGraphFactory)
            .build()
    }
}
