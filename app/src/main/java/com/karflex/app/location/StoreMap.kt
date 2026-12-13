package com.karflex.app.location

/**
 * Map data for the Store Location page (US-10, ADR-011). Pure Kotlin so it is unit tested.
 * Coordinates are (latitude, longitude); GeoJSON below uses [longitude, latitude] as the spec requires.
 */
object StoreMap {
    /** Store position and marker title, exactly as given in the project case. */
    const val STORE_LATITUDE = -6.201733
    const val STORE_LONGITUDE = 106.781592
    const val STORE_TITLE = "KarFlex"

    const val INITIAL_ZOOM = 13.0
    const val MIN_ZOOM = 8.5
    const val MAX_ZOOM = 19.0

    const val MARKER_IMAGE_ID = "karflex-store-marker"

    /** Camera can only move within this box, a little larger than the service area. */
    const val BOUNDS_NORTH = -5.90
    const val BOUNDS_SOUTH = -6.90
    const val BOUNDS_WEST = 106.30
    const val BOUNDS_EAST = 107.30

    /**
     * Rough outline of Jabodetabek (Jakarta, Bogor, Depok, Tangerang, Bekasi) as [longitude, latitude].
     * An approximation for display only, not an official administrative boundary.
     */
    val SERVICE_AREA: List<Pair<Double, Double>> =
        listOf(
            106.40 to -6.05,
            106.70 to -5.98,
            107.00 to -5.98,
            107.20 to -6.10,
            107.20 to -6.40,
            107.00 to -6.60,
            106.95 to -6.80,
            106.70 to -6.80,
            106.50 to -6.65,
            106.40 to -6.40,
            106.40 to -6.05,
        )

    const val OSM_ATTRIBUTION = "© OpenStreetMap contributors"
    const val OSM_COPYRIGHT_URL = "https://www.openstreetmap.org/copyright"
    private const val OSM_TILE_URL = "https://tile.openstreetmap.org/{z}/{x}/{y}.png"

    /**
     * MapLibre style: OSM raster tiles, the service area (fill + outline) and the store marker.
     * Colors are passed in so the map follows the app's light/dark tokens.
     */
    fun styleJson(
        areaColorHex: String,
        backgroundColorHex: String,
    ): String {
        val ring = SERVICE_AREA.joinToString(",") { (lng, lat) -> "[$lng,$lat]" }
        return """
            {
              "version": 8,
              "name": "KarFlex OSM",
              "sources": {
                "osm": {
                  "type": "raster",
                  "tiles": ["$OSM_TILE_URL"],
                  "tileSize": 256,
                  "maxzoom": 19,
                  "attribution": "$OSM_ATTRIBUTION"
                },
                "service-area": {
                  "type": "geojson",
                  "data": {"type": "Feature", "properties": {}, "geometry": {"type": "Polygon", "coordinates": [[$ring]]}}
                },
                "store": {
                  "type": "geojson",
                  "data": {
                    "type": "Feature",
                    "properties": {"title": "$STORE_TITLE"},
                    "geometry": {"type": "Point", "coordinates": [$STORE_LONGITUDE, $STORE_LATITUDE]}
                  }
                }
              },
              "layers": [
                {"id": "background", "type": "background", "paint": {"background-color": "$backgroundColorHex"}},
                {"id": "osm", "type": "raster", "source": "osm"},
                {"id": "service-area-fill", "type": "fill", "source": "service-area",
                 "paint": {"fill-color": "$areaColorHex", "fill-opacity": 0.12}},
                {"id": "service-area-line", "type": "line", "source": "service-area",
                 "paint": {"line-color": "$areaColorHex", "line-width": 2}},
                {"id": "store-marker", "type": "symbol", "source": "store",
                 "layout": {"icon-image": "$MARKER_IMAGE_ID", "icon-anchor": "bottom",
                            "icon-allow-overlap": true, "icon-ignore-placement": true}}
              ]
            }
            """.trimIndent()
    }
}
