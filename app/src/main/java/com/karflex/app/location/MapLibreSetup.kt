package com.karflex.app.location

import android.content.Context
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.module.http.HttpRequestUtil

/**
 * One-time MapLibre setup. No API key is needed for OpenStreetMap tiles, but the OSM tile usage policy
 * asks every app to send its own identifying User-Agent, so all MapLibre HTTP requests carry one.
 */
object MapLibreSetup {
    private const val USER_AGENT = "KarFlex/1.0 (Android; student project)"
    private var initialized = false

    /** Call before inflating a MapView. Main thread only. */
    fun ensureInitialized(context: Context) {
        if (initialized) return
        val client =
            OkHttpClient
                .Builder()
                .addInterceptor { chain ->
                    chain.proceed(
                        chain
                            .request()
                            .newBuilder()
                            .header("User-Agent", USER_AGENT)
                            .build(),
                    )
                }.build()
        // Order matters: HttpRequestUtil reads MapLibre's context, so MapLibre must be initialized first.
        MapLibre.getInstance(context.applicationContext)
        HttpRequestUtil.setOkHttpClient(client)
        initialized = true
    }
}
