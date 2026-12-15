package com.example.productimageappoptimizever

import android.widget.ImageView
import coil.load

/** Shared loading states and instrumentation for list and detail images. */
internal fun ImageView.loadMeasuredImage(
    url: String?,
    imageId: Int,
    runId: String,
    scope: String,
    screenStart: Long,
    enableCrossfade: Boolean = false
) {
    val metrics = MetricListener(imageId, runId, scope, screenStart)
    load(url) {
        placeholder(android.R.drawable.ic_menu_gallery)
        error(android.R.drawable.ic_dialog_alert)
        listener(metrics)
        tag(MetricListener::class.java, metrics)
        // Leave Coil's automatic view-size resolution enabled for downsampling.
        if (enableCrossfade) crossfade(true)
    }
}
