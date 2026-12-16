package io.github.tanmayvaity.stash.core.domain.coroutines

import javax.inject.Qualifier

/** Marks the dispatcher for blocking work (disk, network); tests swap in a test dispatcher. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
