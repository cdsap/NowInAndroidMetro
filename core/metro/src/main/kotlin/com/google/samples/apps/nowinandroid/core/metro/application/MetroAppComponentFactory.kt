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

package com.google.samples.apps.nowinandroid.core.metro.application

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.core.app.AppComponentFactory
import com.google.samples.apps.nowinandroid.core.metro.activity.ActivityGraph
import com.google.samples.apps.nowinandroid.core.metro.activity.ActivityRetainedGraph
import com.google.samples.apps.nowinandroid.core.metro.activity.CurrentActivityProvider
import java.util.WeakHashMap

/**
 * Abstract base AppComponentFactory that manages ActivityRetainedGraph and ActivityGraph lifecycle.
 *
 * - ActivityRetainedGraph: Created when activity is instantiated, survives configuration changes
 * - ActivityGraph: Created in onCreate, destroyed in onDestroy (does NOT survive config changes)
 *
 * Activities are created normally (no constructor injection), and member injection happens
 * in onCreate via the ActivityGraph.
 *
 * Subclasses must implement [createAppGraph] to provide the Metro-generated graph.
 */
abstract class MetroAppComponentFactory : AppComponentFactory() {
    lateinit var appGraph: AppGraph
    private val activityRetainedGraphs = WeakHashMap<Activity, ActivityRetainedGraph>()
    private val activityGraphs = WeakHashMap<Activity, ActivityGraph>()

    /**
     * Create the AppGraph for this application.
     * Implementations should call createGraph<MetroGraph>() and cast it appropriately.
     */
    protected abstract fun createAppGraph(app: Application): AppGraph

    override fun instantiateApplicationCompat(cl: ClassLoader, className: String): Application {
        val app = super.instantiateApplicationCompat(cl, className)

        appGraph = createAppGraph(app)

        // Inject members into the Application
        appGraph.applicationMembersInjector[app::class]?.injectMembers(app)

        // Register global lifecycle callback to manage ActivityGraph lifecycle and member injection
        app.registerActivityLifecycleCallbacks(
            object : SimpleActivityLifecycleCallbacks {
                override fun onActivityCreated(activity: Activity, bundle: Bundle?) {
                    // Get the ActivityRetainedGraph for this activity
                    val activityRetainedGraph = activityRetainedGraphs[activity] ?: return

                    // Create ActivityGraph for this activity instance
                    val currentActivityProvider = CurrentActivityProvider()
                    currentActivityProvider.setInstance(activity)
                    val activityGraph =
                        (activityRetainedGraph as ActivityGraph.Factory)
                            .create(currentActivityProvider)

                    activityGraphs[activity] = activityGraph

                    // Automatically inject into activity (like Hilt's @AndroidEntryPoint)
                    injectActivity(activityGraph, activity)
                }

                override fun onActivityDestroyed(activity: Activity) {
                    // Clean up graphs when activity is destroyed
                    activityGraphs.remove(activity)

                    // Only remove ActivityRetainedGraph on final destroy (not config change)
                    if (activity.isFinishing) {
                        activityRetainedGraphs.remove(activity)
                    }
                }
            },
        )

        return app
    }

    override fun instantiateActivityCompat(
        cl: ClassLoader,
        className: String,
        intent: Intent?,
    ): Activity {
        // Create activity normally (no constructor injection)
        val activity = super.instantiateActivityCompat(cl, className, intent)

        // Create ActivityRetainedGraph for this activity
        val activityRetainedGraph = (appGraph as ActivityRetainedGraph.Factory).create()

        activityRetainedGraphs[activity] = activityRetainedGraph

        return activity
    }

    /**
     * Automatically injects dependencies into an activity using Metro's MembersInjector.
     * Looks up the MembersInjector for this activity type in the activityMembersInjectors map.
     * This mimics Hilt's @AndroidEntryPoint behavior without using reflection.
     */
    private fun injectActivity(
        activityGraph: ActivityGraph,
        activity: Activity,
    ) {
        try {
            // Look up the MembersInjector for this activity's type
            val injector = activityGraph.activityMembersInjectors[activity::class]

            if (injector != null) {
                Log.d(
                    "MetroAppComponentFactory",
                    "Found MembersInjector for ${activity::class.simpleName}",
                )
                @Suppress("UNCHECKED_CAST")
                injector.injectMembers(activity)
                Log.d(
                    "MetroAppComponentFactory",
                    "Successfully injected ${activity::class.simpleName}",
                )
            } else {
                Log.d(
                    "MetroAppComponentFactory",
                    "No MembersInjector found for ${activity::class.simpleName}. " +
                        "Activity doesn't need injection or wasn't contributed to the map.",
                )
            }
        } catch (e: Exception) {
            Log.e(
                "MetroAppComponentFactory",
                "Failed to inject ${activity::class.simpleName}", e,
            )
        }
    }
}