/*
 * © 2025 Tinder LLC
 */

// Copyright (C) 2025 Zac Sweers
// SPDX-License-Identifier: Apache-2.0
package com.google.samples.apps.nowinandroid.core.metro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.CreationExtras
import dev.zacsweers.metro.MapKey
import kotlin.reflect.KClass

@MapKey
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.CLASS,
    AnnotationTarget.TYPE,
)
@Retention(AnnotationRetention.RUNTIME)
annotation class ViewModelKey(val value: KClass<out ViewModel>)

/**
 * A [MapKey] annotation for binding [assisted ViewModel factories][ViewModelAssistedFactory] in a
 * multibinding map.
 */
@MapKey
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.CLASS,
    AnnotationTarget.TYPE,
)
@Retention(AnnotationRetention.RUNTIME)
annotation class ViewModelAssistedFactoryKey(val value: KClass<out ViewModel>)

/**
 * A [MapKey] annotation for binding
 * [manually assisted ViewModel factories][ManualViewModelAssistedFactory] in a multibinding map.
 */
@MapKey
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.CLASS,
    AnnotationTarget.TYPE,
)
@Retention(AnnotationRetention.RUNTIME)
annotation class ManualViewModelAssistedFactoryKey(
    val value: KClass<out ManualViewModelAssistedFactory>,
)

interface ViewModelAssistedFactory {
    fun create(extras: CreationExtras): ViewModel
}

interface ManualViewModelAssistedFactory