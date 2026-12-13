package com.karflex.app.location

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.net.toUri
import androidx.core.view.isVisible
import com.karflex.app.R
import com.karflex.app.auth.AuthenticatedActivity
import com.karflex.app.core.ui.applySystemBarsAndImePadding
import com.karflex.app.core.ui.showToast
import com.karflex.app.databinding.ActivityLocationBinding
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import kotlin.math.ceil
import kotlin.math.max

/** US-10: store location on OpenStreetMap (ADR-011), with the Jabodetabek service area. */
class LocationActivity : AuthenticatedActivity() {
    private lateinit var binding: ActivityLocationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibreSetup.ensureInitialized(this)
        enableEdgeToEdge()
        binding = ActivityLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.locationRoot.applySystemBarsAndImePadding()

        binding.locationToolbar.setNavigationOnClickListener { finish() }
        binding.locationAttribution.setOnClickListener { openOsmCopyright() }

        binding.locationMap.onCreate(savedInstanceState)
        binding.locationMap.addOnDidFailLoadingMapListener {
            binding.locationLoading.isVisible = false
            showToast(R.string.location_load_failed)
        }
        binding.locationMap.getMapAsync(::setUpMap)
    }

    private fun setUpMap(map: MapLibreMap) {
        // Our own visible attribution replaces the small (i) button; the MapLibre logo stays.
        map.uiSettings.isAttributionEnabled = false
        map.setMinZoomPreference(StoreMap.MIN_ZOOM)
        map.setMaxZoomPreference(StoreMap.MAX_ZOOM)
        map.setLatLngBoundsForCameraTarget(
            LatLngBounds
                .Builder()
                .include(LatLng(StoreMap.BOUNDS_NORTH, StoreMap.BOUNDS_WEST))
                .include(LatLng(StoreMap.BOUNDS_SOUTH, StoreMap.BOUNDS_EAST))
                .build(),
        )
        val style =
            Style
                .Builder()
                .fromJson(StoreMap.styleJson(colorHex(R.color.primary), colorHex(R.color.background)))
                .withImage(StoreMap.MARKER_IMAGE_ID, markerBitmap())
        map.setStyle(style) {
            binding.locationLoading.isVisible = false
            // Center after the style and final layout (system bar padding) are in place,
            // otherwise the store ends up off-center.
            binding.locationMap.post { centerOnStore(map) }
        }
    }

    private fun centerOnStore(map: MapLibreMap) {
        map.moveCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition
                    .Builder()
                    .target(LatLng(StoreMap.STORE_LATITUDE, StoreMap.STORE_LONGITUDE))
                    .zoom(StoreMap.INITIAL_ZOOM)
                    .build(),
            ),
        )
    }

    /** Pin icon with the "KarFlex" title drawn above it, so the map needs no font (glyph) server. */
    private fun markerBitmap(): Bitmap {
        val pinSize = resources.getDimensionPixelSize(R.dimen.map_marker_pin_size)
        val halo = resources.getDimension(R.dimen.map_marker_halo_width)
        val pin =
            requireNotNull(AppCompatResources.getDrawable(this, R.drawable.ic_location_on)) { "ic_location_on missing" }
                .mutate()
        DrawableCompat.setTint(pin, ContextCompat.getColor(this, R.color.primary))

        val textPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = ResourcesCompat.getFont(this@LocationActivity, R.font.plus_jakarta_sans_bold)
                textSize = resources.getDimension(R.dimen.text_sm)
                color = ContextCompat.getColor(this@LocationActivity, R.color.text_primary)
            }
        val haloPaint =
            Paint(textPaint).apply {
                style = Paint.Style.STROKE
                strokeWidth = halo
                strokeJoin = Paint.Join.ROUND
                color = ContextCompat.getColor(this@LocationActivity, R.color.surface)
            }
        val title = StoreMap.STORE_TITLE
        val textWidth = textPaint.measureText(title)
        val metrics = textPaint.fontMetrics
        val textHeight = metrics.descent - metrics.ascent + halo

        val width = ceil(max(pinSize.toFloat(), textWidth + halo * 2)).toInt()
        val height = ceil(textHeight + pinSize).toInt()
        val bitmap = createBitmap(width, height)
        val canvas = Canvas(bitmap)
        val textX = (width - textWidth) / 2
        val baseline = halo / 2 - metrics.ascent
        canvas.drawText(title, textX, baseline, haloPaint)
        canvas.drawText(title, textX, baseline, textPaint)
        val pinLeft = (width - pinSize) / 2
        val pinTop = height - pinSize
        pin.setBounds(pinLeft, pinTop, pinLeft + pinSize, pinTop + pinSize)
        pin.draw(canvas)
        return bitmap
    }

    private fun colorHex(colorRes: Int): String = "#%06X".format(0xFFFFFF and ContextCompat.getColor(this, colorRes))

    private fun openOsmCopyright() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, StoreMap.OSM_COPYRIGHT_URL.toUri()))
        } catch (_: ActivityNotFoundException) {
            // No browser installed: the attribution text itself stays visible, which is what the policy needs.
        }
    }

    // MapView needs every lifecycle call forwarded.
    override fun onStart() {
        super.onStart()
        binding.locationMap.onStart()
    }

    override fun onResume() {
        super.onResume()
        binding.locationMap.onResume()
    }

    override fun onPause() {
        binding.locationMap.onPause()
        super.onPause()
    }

    override fun onStop() {
        binding.locationMap.onStop()
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding.locationMap.onSaveInstanceState(outState)
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.locationMap.onLowMemory()
    }

    override fun onDestroy() {
        binding.locationMap.onDestroy()
        super.onDestroy()
    }
}
