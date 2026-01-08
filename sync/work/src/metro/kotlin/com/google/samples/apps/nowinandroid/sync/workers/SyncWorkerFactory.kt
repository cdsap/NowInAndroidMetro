import com.google.samples.apps.nowinandroid.core.metro.worker.MetroWorkerFactory
import com.google.samples.apps.nowinandroid.core.metro.worker.WorkerKey
import com.google.samples.apps.nowinandroid.sync.workers.SyncWorker
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding

@WorkerKey(SyncWorker::class)
@ContributesIntoMap(
    AppScope::class,
    binding = binding<MetroWorkerFactory.WorkerInstanceFactory<*>>(),
)
@AssistedFactory
abstract class Factory : MetroWorkerFactory.WorkerInstanceFactory<SyncWorker>