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

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction

@CacheableTask
abstract class GenerateMetroGraphTask : DefaultTask() {

    @get:Input
    abstract val packageName: Property<String>

    @get:Input
    abstract val appComponentFactoryClass: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:OutputFile
    abstract val manifestFile: RegularFileProperty

    @TaskAction
    fun generate() {
        val packageNameValue = packageName.get()
        val outputDirValue = outputDir.get().asFile
        val manifestFileValue = manifestFile.get().asFile

        // Clear previous output
        outputDirValue.deleteRecursively()
        outputDirValue.mkdirs()

        // Generate MetroGraph.kt
        MetroGraphGenerator.generate(packageNameValue, outputDirValue)

        // Generate GeneratedMetroAppComponentFactory.kt
        MetroAppComponentFactoryGenerator.generate(packageNameValue, outputDirValue)

        // Generate AndroidManifest.xml with appComponentFactory
        MetroManifestGenerator.generate(manifestFileValue, appComponentFactoryClass.get())

        logger.lifecycle("Generated MetroGraph and GeneratedMetroAppComponentFactory in $outputDirValue")
        logger.lifecycle("Generated AndroidManifest at ${manifestFileValue.absolutePath}")
    }
}
