package com.project.moviemania.ui.common

import android.util.TypedValue
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.project.moviemania.R

object ImageUrls {
    private const val POSTER_BASE = "https://image.tmdb.org/t/p/w500"
    private const val BACKDROP_BASE = "https://image.tmdb.org/t/p/w780"

    fun poster(path: String?) = path?.let { "$POSTER_BASE$it" }
    fun backdrop(path: String?) = path?.let { "$BACKDROP_BASE$it" }
}

private fun ImageView.dpToPx(dp: Float): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        dp,
        resources.displayMetrics
    ).toInt()
}

fun ImageView.clearImageLoad() {
    Glide.with(this).clear(this)
}

fun ImageView.loadPoster(url: String?, widthDp: Float = 72f, heightDp: Float = 108f) {
    loadWithGlide(
        url = url,
        widthDp = widthDp,
        heightDp = heightDp,
        placeholder = R.drawable.img_placeholder,
        cornerRadiusDp = 0f
    )
}

fun ImageView.loadPosterRounded(url: String?, widthDp: Float = 120f, heightDp: Float = 180f) {
    loadWithGlide(
        url = url,
        widthDp = widthDp,
        heightDp = heightDp,
        placeholder = R.drawable.img_placeholder,
        cornerRadiusDp = 12f
    )
}

fun ImageView.loadBackdrop(url: String?, heightDp: Float = 260f) {
    val widthPx = dpToPx(360f)
    val heightPx = dpToPx(heightDp)
    loadWithGlide(
        url = url,
        widthPx = widthPx,
        heightPx = heightPx,
        placeholder = R.drawable.img_placeholder_wide,
        cornerRadiusDp = 0f
    )
}

private fun ImageView.loadWithGlide(
    url: String?,
    widthDp: Float,
    heightDp: Float,
    placeholder: Int,
    cornerRadiusDp: Float
) {
    loadWithGlide(
        url = url,
        widthPx = dpToPx(widthDp),
        heightPx = dpToPx(heightDp),
        placeholder = placeholder,
        cornerRadiusDp = cornerRadiusDp
    )
}

// Inti load Glide: cache disk, resize, placeholder, rounded corner
private fun ImageView.loadWithGlide(
    url: String?,
    widthPx: Int,
    heightPx: Int,
    placeholder: Int,
    cornerRadiusDp: Float
) {
    var options = RequestOptions()
        .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
        .override(widthPx, heightPx)
        .centerCrop()
        .placeholder(placeholder)
        .error(placeholder)

    if (cornerRadiusDp > 0f) {
        options = options.transform(RoundedCorners(dpToPx(cornerRadiusDp)))
    }

    Glide.with(this)
        .load(url)
        .apply(options)
        .into(this)
}

fun Double.formatRating(): String {
    return if (this <= 0) "—" else String.format("%.1f", this)
}

fun String?.yearOrDash(): String {
    if (this.isNullOrBlank() || length < 4) return "—"
    return substring(0, 4)
}

fun String?.orDash(): String = if (this.isNullOrBlank()) "—" else this

fun List<String>.genreLabel(max: Int = 3): String {
    if (isEmpty()) return "—"
    return take(max).joinToString(", ")
}

fun Int?.runtimeLabel(): String {
    if (this == null || this <= 0) return "—"
    val h = this / 60
    val m = this % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
