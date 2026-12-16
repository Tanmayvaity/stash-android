package io.github.tanmayvaity.stash.core.presentation.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Hands links to other apps. Each returns false when no app can handle the request. */
object ExternalActions {
    fun openUrl(context: Context, url: String): Boolean =
        start(context, Intent(Intent.ACTION_VIEW, url.toUri()))

    /** Opens the default messaging app with [text] as the message body. */
    fun sendAsMessage(context: Context, text: String): Boolean =
        start(context, Intent(Intent.ACTION_SENDTO, "smsto:".toUri()).putExtra("sms_body", text))

    /** Opens the system share sheet. */
    fun shareText(context: Context, text: String, title: String? = null): Boolean {
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, text)
            .apply { if (title != null) putExtra(Intent.EXTRA_SUBJECT, title) }
        return start(context, Intent.createChooser(send, null))
    }

    private fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
