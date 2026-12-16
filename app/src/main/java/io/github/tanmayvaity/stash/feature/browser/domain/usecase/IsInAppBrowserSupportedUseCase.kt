package io.github.tanmayvaity.stash.feature.browser.domain.usecase

import io.github.tanmayvaity.stash.feature.browser.domain.InAppBrowserSupport
import javax.inject.Inject

class IsInAppBrowserSupportedUseCase @Inject constructor(private val support: InAppBrowserSupport) {
    operator fun invoke(): Boolean = support.isSupported
}
