package io.github.tanmayvaity.stash.core.domain.network

import kotlinx.coroutines.flow.Flow

interface NetworkStatus {
    /** True while the phone is online on a network that isn't metered (usually Wi-Fi). */
    val unmetered: Flow<Boolean>
}
