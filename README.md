# Metro/Hilt Interop

The goal of this project is to:
- Incrementally adopt Metro in a Hilt-based app
- Allow side-by-side evaluation
- Support runtime, Compose, and testing scenarios
- Keep DI usage idiomatic for both systems

> ⚠️ This project is experimental and exploratory and thus extremely rough.
---
## Overview
In making NowInAndroid able to switch between Hilt and Metro builds using a Gradle property,
I discovered that we could split the solution into 4 parts that I refer to as `Metrox-hilt`.

`Metrox-hilt` works by:
- Introducing parallel *Hilt* and *Metro* source sets
- Generating Metro graphs automatically during builds and tests
- Mapping Hilt concepts (components, scopes, entry points) to Metro equivalents
  - Allowing DI selection via a single Gradle property

        useMetro=true | false

---

## Artifacts

### 1. metrox-hilt-gradle

Gradle configuration and code generation glue.

#### Responsibilities
- Defines the `useMetro` Gradle property
- Switches between:
    - Hilt vs Metro plugins
    - Hilt vs Metro dependencies
    - Hilt vs Metro source sets
- Adds an additional manifest source that will later be generated

#### Code Generation
- Introduces a `GenerateMetroGraphTask` (Potentially could become a Metro extension maybe?)
- Behavior:
    - Any **compile app** task generates a barebones `MetroGraph.kt` in `main`
    - Any **androidTest** run generates a `MetroGraph.kt` in `androidTest`
- Generates an `AndroidManifest.xml` that:
    - Uses `GeneratedMetroAppComponentFactory`
    - Calls `createGraph<MetroGraph>()`
    - Injects:
        - The Application
        - Every Activity created afterward

> ⚠️ Open concern: duplicated work when a `MetroGraph` exists in multiple source sets?
---

### 2. metrox-hilt-runtime

Runtime library containing Metro analogs of Hilt components, scopes, and factories.

#### Component / Scope Mapping

| Hilt Component | Metro Equivalent |
|---------------|------------------|
| SingletonComponent | AppScope / AppGraph |
| ActivityRetainedComponent | ActivityRetainedScope / ActivityRetainedGraph |
| ActivityComponent | ActivityScope / ActivityGraph |
| ViewModelComponent | ViewModelScope / ViewModelGraph |

**TODO**
- ViewComponent
- ViewWithFragmentComponent

#### Runtime Factories

- ViewModels
- Fragments
- Workers

> BroadcastReceivers and Services have not yet been validated.

#### Optional ViewModel Factory Support

Hilt requires a `ViewModelProvider.Factory`, while Metro may not. I currently hardcode this in the 
JankStatsModule, but I am going to move it to metrox-hilt-runtime and it will look like this:

    @Module
    @InstallIn(ActivityComponent::class)
    interface OptionalViewModelProviderModule {
        @BindsOptionalOf
        fun bindOptionalFoo(): ViewModelProvider.Factory
    }
---

### 3. metrox-hilt-compose

Compose interop helpers.

#### injectedViewModel()

A wrapper around:
- `hiltViewModel()`
- `metroViewModel()`

This allows switching between:
- Constructor injection
- Assisted injection
- Manual assisted injection

Selection is controlled by the `useMetro` Gradle property.

    val vm: FooViewModel = injectedViewModel()

---

### 4. metrox-hilt-testing

Testing infrastructure for Metro + Hilt parity.

#### Contents

- `MetroTestApplication`
- `InjectedRule`
- `MetroTest`
- `MetroTestRunner`
- `TestAppGraph` / `TestAppScope`

#### How It Works

- `MetroTestApplication` exposes the `AppGraph`
- InjectedRule:
    - Wraps both `HiltAndroidRule` and `MetroRule`
    - Switches behavior based on DI mode
- Tests can run unchanged under either system

---

## How to modify a Hilt app using these artifacts

### Hilt Modules

Add “@ContributesTo” all Hilt modules matching their scope to Metro analog, e.g.-

    @Module
    @InstallIn(SingletonComponent::class)
    @ContributesTo(AppScope::class)  <---
    internal abstract class FooModule {
        @Binds
        abstract fun bindsFoo(impl: FooImpl): Foo
    }

---

### @HiltAndroidApp Applications (Member Injection)

Add a module either directly above the Application class or put it in the /metro sourceset in same 
module. (this boilerplate could be a metro extension maybe?)

    @ContributesTo(AppScope::class)
    interface FooApplicationModule {
        @Binds
        @IntoMap
        @ClassKey(FooApplication::class)
        fun bindsFooApplication(injector: MembersInjector<FooApplication>): MembersInjector<Application>
    }
    // Place it above your application like this ^
    class FooApplication : Application { ... }
---

### @AndroidEntryPoint Activities

Add a module either directly above the Activity class or put it in the /metro sourceset in same module.
(this boilerplate could be a metro extension maybe?)

    @ContributesTo(ActivityScope::class)
    interface FooActivityModule {
        @Binds
        @IntoMap
        @ClassKey(FooActivity::class)
        fun bindsFooActivity(injector: MembersInjector<FooActivity>): MembersInjector<Activity>
    }
    // Place it above your Activity like this ^
    class FooActivity : Activity() { ... }

And if a ViewModel is somewhere down the chain from this Activity then add these lines to the Activity.

    @AndroidEntryPoint
    class FooActivity : ComponentActivity() {
        @Inject
        lateinit var metroViewModelFactory: Optional<ViewModelProvider.Factory>

        override val defaultViewModelProviderFactory: ViewModelProvider.Factory
            get() = metroViewModelFactory
                .getOrDefault(super.defaultViewModelProviderFactory)
    }

---

### Fragments

Add a module either directly above the Fragment class or put it in the /metro sourceset in same module.
(this boilerplate could be a metro extension maybe?)

    @ContributesTo(AppScope::class)
    interface FooFragmentModule {
        @Binds
        @IntoMap
        @ClassKey(FooFragment::class)
        fun bindsFooFragment(injector: MembersInjector<FooFragment>): MembersInjector<Fragment>
    }
    // Place it above your Fragment like this ^
    class FooFragment : Fragment() { ... }
---

### ViewModels

Add these additional Annotations to HiltViewModels

    @ContributesIntoMap(ViewModelScope::class) <---
    @ViewModelKey(FooViewModel::class) <---
    @HiltViewModel
    class FooViewModel @Inject constructor(
        private val dep1: Dep1,
        dep2: Dep2,
    ) : ViewModel()

- AssistedInjection in ViewModels:
  - Hilt could struggle to process a Metro ViewModel Factory if it sees one due to a bug Hilt has with generics that Metro annotations would trigger. (https://github.com/google/dagger/issues/4409)
  - Potentially we would have to move the Metro and Hilt factories out of their ViewModel and put them into their respective hilt/metro sourcesets. (See TopicViewModel.kt)

- Compose ViewModels: 
  - swap all calls of `hiltViewModel()` to `injectViewModel()`. This is a wrapper that will use either `metroViewModel` or `hiltViewModel` depending on useMetro Gradle property.
---

### Workers

Workers are handled using a `Configuration.Provider` approach to switch between Metro and Hilt.
This avoids the need for `EntryPointAccessor`.

---

## Testing

### Instrumentation Tests (/androidTest)

Make the test extend `MetroTest` and then add a module either directly above the Test class or put it in the /metro sourceset in same module.
(this boilerplate could be a metro extension maybe?)

    @ContributesTo(TestAppScope::class)
    interface FooTestModule {
        @Binds
        @IntoMap
        @ClassKey(FooTest::class)
        fun bindsFooTest(
            instance: MembersInjector<FooTest>
        ): MembersInjector<MetroTest>
    }
    // Place it above your Test like this ^
    class FooTest : MetroTest { ... } <--- FooTest now extends MetroTest
---

### Robolectric Tests (/test)
@HiltAndroidTest Robolectric Tests in /test (TODO)
I ran out of time, but since we can’t use MetroAppComponentFactory, we would need to make a second TestRunner (`MetroRobolectricTestRunner`?) that instantiates the graphs the same that MetroAppComponentFactory would just for these unit tests.  I think the logic can be shared and that it’s doable.
And then do the same thing as the above instructions for `androidTest`

## Random “EntryPointAccessors” usages
These should be able to be replaced with directly accessing things from the given Metro graphs.

---

## Other considerations

- Metro does **not** automatically bridge dependencies like Hilt
- If `A → B → C`, then `A` must explicitly depend on both `B` and `C`
- `EntryPointAccessor` usage should generally be replaceable by direct graph access

---

## Final thoughts

This project is:
- Exploratory
- Intended to spark discussion
- It would be nice if these artifacts were to be canonized and supported. It would go far in helping me to convince my guild to migrate to Metro.  
