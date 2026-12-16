package com.example.productimageappoptimizever

import android.widget.ImageView
import coil.load

/** Extension Function dung chung pipeline tai anh va do hieu nang cho list/detail. */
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
        // Listener nhan ket qua Coil; tag lien ket cung metrics voi tang HTTP.
        listener(metrics)
        tag(MetricListener::class.java, metrics)
        // Khong ep Size.ORIGINAL: Coil tu xac dinh kich thuoc View de downsample.
        if (enableCrossfade) crossfade(true)
    }
}
