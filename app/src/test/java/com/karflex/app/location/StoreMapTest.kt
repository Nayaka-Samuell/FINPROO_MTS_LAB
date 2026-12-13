package com.karflex.app.location

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreMapTest {
    private val style = JSONObject(StoreMap.styleJson("#0E5E63", "#FAF8F3"))

    /** Ray casting point-in-polygon, used to check the service area outline. */
    private fun inside(
        lng: Double,
        lat: Double,
        ring: List<Pair<Double, Double>>,
    ): Boolean {
        var result = false
        var j = ring.lastIndex
        for (i in ring.indices) {
            val (xi, yi) = ring[i]
            val (xj, yj) = ring[j]
            if ((yi > lat) != (yj > lat) && lng < (xj - xi) * (lat - yi) / (yj - yi) + xi) result = !result
            j = i
        }
        return result
    }

    @Test
    fun `store marker uses the exact coordinates and title from the case`() {
        val store = style.getJSONObject("sources").getJSONObject("store").getJSONObject("data")
        val coordinates = store.getJSONObject("geometry").getJSONArray("coordinates")
        assertEquals(106.781592, coordinates.getDouble(0), 0.0)
        assertEquals(-6.201733, coordinates.getDouble(1), 0.0)
        assertEquals("KarFlex", store.getJSONObject("properties").getString("title"))
    }

    @Test
    fun `store is inside the Jabodetabek service area`() {
        assertTrue(inside(StoreMap.STORE_LONGITUDE, StoreMap.STORE_LATITUDE, StoreMap.SERVICE_AREA))
    }

    @Test
    fun `well-known Jabodetabek points are inside, far cities are not`() {
        assertTrue("Monas", inside(106.8272, -6.1754, StoreMap.SERVICE_AREA))
        assertTrue("Bogor", inside(106.7990, -6.5950, StoreMap.SERVICE_AREA))
        assertTrue("Bekasi", inside(106.9896, -6.2383, StoreMap.SERVICE_AREA))
        assertTrue("Tangerang", inside(106.6300, -6.1783, StoreMap.SERVICE_AREA))
        assertTrue("Bandung is outside", !inside(107.6191, -6.9175, StoreMap.SERVICE_AREA))
    }

    @Test
    fun `service area ring is closed and the camera bounds contain it`() {
        assertEquals(StoreMap.SERVICE_AREA.first(), StoreMap.SERVICE_AREA.last())
        StoreMap.SERVICE_AREA.forEach { (lng, lat) ->
            assertTrue(lng in StoreMap.BOUNDS_WEST..StoreMap.BOUNDS_EAST)
            assertTrue(lat in StoreMap.BOUNDS_SOUTH..StoreMap.BOUNDS_NORTH)
        }
    }

    @Test
    fun `tiles come from OpenStreetMap over https with attribution`() {
        val osm = style.getJSONObject("sources").getJSONObject("osm")
        assertTrue(osm.getJSONArray("tiles").getString(0).startsWith("https://tile.openstreetmap.org/"))
        assertEquals("© OpenStreetMap contributors", osm.getString("attribution"))
    }

    @Test
    fun `marker layer points at the registered marker image`() {
        val layers = style.getJSONArray("layers")
        val marker = (0 until layers.length()).map { layers.getJSONObject(it) }.single { it.getString("id") == "store-marker" }
        assertEquals(StoreMap.MARKER_IMAGE_ID, marker.getJSONObject("layout").getString("icon-image"))
    }
}
