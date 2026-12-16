package com.example.productimageappoptimizever

// Singleton Repository: tao metadata va URL, khong tai anh hay decode.
object ImageRepository {
    private const val BASE_URL = "https://picsum.photos/seed"
    private const val BROKEN_URL = "https://invalid.invalid/img.jpg"
    // Thumbnail: yeu cau anh nho tu server; detail dung do phan giai cao hon.
    private const val THUMBNAIL_SIZE = "400/300"
    private const val DETAIL_SIZE = "1600/1200"
    private const val HIGH_RES_SIZE = "3840/2160"

    fun getImages(count: Int): List<ImageItem> = getImages(BenchmarkConfig(count = count))

    fun getImages(config: BenchmarkConfig): List<ImageItem> {
        // TC04 dung cung URL 4K o ca hai app de danh gia downsampling.
        val highResolution = config.safeMode == BenchmarkConfig.HIGH_RES
        val listSize = if (highResolution) HIGH_RES_SIZE else THUMBNAIL_SIZE
        val detailSize = if (highResolution) HIGH_RES_SIZE else DETAIL_SIZE

        return (1..config.safeCount).map { index ->
            val id = index + config.safeOffset
            val isBroken = config.errorInterval > 0 && id % config.errorInterval == 0
            ImageItem(
                id = id,
                title = "Sản phẩm #$id",
                listUrl = if (isBroken) BROKEN_URL else imageUrl(id, listSize, config.safeVersion),
                detailUrl = imageUrl(id, detailSize, config.safeVersion)
            )
        }
    }

    private fun imageUrl(id: Int, size: String, version: String): String {
        val url = "$BASE_URL/$id/$size"
        // Cache Busting: doi version tao URL moi, khong tu dong xoa cache cu.
        return if (version.isEmpty()) url else "$url?v=$version"
    }
}
