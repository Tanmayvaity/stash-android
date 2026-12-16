package io.github.tanmayvaity.stash.core.domain.coroutines

import javax.inject.Qualifier

/** Marks a scope that lives as long as the app, for work that must outlast a screen. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
