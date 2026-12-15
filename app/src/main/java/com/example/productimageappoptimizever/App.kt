package com.example.productimageappoptimizever

import android.app.Application
import coil.EventListener
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class App : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .okHttpClient(createHttpClient())
        .memoryCache {
            MemoryCache.Builder(this)
                .maxSizePercent(MEMORY_CACHE_FRACTION)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve("image_cache"))
                .maxSizeBytes(DISK_CACHE_BYTES)
                .build()
        }
        .eventListenerFactory(EventListener.Factory { request ->
            StageMetrics(request.listener as? MetricListener)
        })
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        // Keep cached images available offline for the benchmark; see README for trade-offs.
        .respectCacheHeaders(false)
        .build()

    private fun createHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .eventListenerFactory { call ->
            HttpMetrics(call.request().tag(MetricListener::class.java))
        }
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()

    private companion object {
        const val MEMORY_CACHE_FRACTION = 0.25
        const val DISK_CACHE_BYTES = 100L * 1024 * 1024
    }
}
