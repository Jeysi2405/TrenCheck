package com.trencheck.app.data.local

/**
 * Verified real-world WGS84 GPS coordinates for all 51 Metro Manila rail stations
 * across LRT-1 (including Cavite Extension Phase 1), LRT-2, and MRT-3.
 */
data class StationGeoCoordinate(
    val latitude: Double,
    val longitude: Double,
)

object StationGeoCoordinates {

    val byStationId: Map<String, StationGeoCoordinate> = mapOf(
        // LRT-1 (25 stations, North to South, including Cavite Extension Phase 1)
        "LRT1-FPJ" to StationGeoCoordinate(14.6575, 121.0211),
        "LRT1-BAL" to StationGeoCoordinate(14.6574, 121.0039),
        "LRT1-MON" to StationGeoCoordinate(14.6543, 120.9839),
        "LRT1-5TH" to StationGeoCoordinate(14.6444, 120.9836),
        "LRT1-RPA" to StationGeoCoordinate(14.6361, 120.9823),
        "LRT1-ABA" to StationGeoCoordinate(14.6305, 120.9814),
        "LRT1-BLU" to StationGeoCoordinate(14.6226, 120.9829),
        "LRT1-TAY" to StationGeoCoordinate(14.6167, 120.9828),
        "LRT1-BAM" to StationGeoCoordinate(14.6111, 120.9824),
        "LRT1-DJO" to StationGeoCoordinate(14.6054, 120.9821),
        "LRT1-CAR" to StationGeoCoordinate(14.5992, 120.9814),
        "LRT1-CTR" to StationGeoCoordinate(14.5928, 120.9816),
        "LRT1-UNA" to StationGeoCoordinate(14.5825, 120.9846),
        "LRT1-PGI" to StationGeoCoordinate(14.5766, 120.9881),
        "LRT1-QUI" to StationGeoCoordinate(14.5702, 120.9916),
        "LRT1-VCR" to StationGeoCoordinate(14.5633, 120.9948),
        "LRT1-GPU" to StationGeoCoordinate(14.5541, 120.9972),
        "LRT1-LIB" to StationGeoCoordinate(14.5477, 120.9986),
        "LRT1-EDS" to StationGeoCoordinate(14.5388, 121.0006),
        "LRT1-BAC" to StationGeoCoordinate(14.5343, 120.9984),
        "LRT1-RED" to StationGeoCoordinate(14.5303, 120.9929),
        "LRT1-MIA" to StationGeoCoordinate(14.5186, 120.9930),
        "LRT1-PIT" to StationGeoCoordinate(14.5103, 120.9901),
        "LRT1-NIN" to StationGeoCoordinate(14.4992, 120.9944),
        "LRT1-DRS" to StationGeoCoordinate(14.4853, 120.9896),

        // LRT-2 (13 stations, West to East)
        "LRT2-REC" to StationGeoCoordinate(14.6036, 120.9835),
        "LRT2-LEG" to StationGeoCoordinate(14.6009, 120.9925),
        "LRT2-PUR" to StationGeoCoordinate(14.6017, 121.0052),
        "LRT2-VMA" to StationGeoCoordinate(14.6041, 121.0171),
        "LRT2-JRU" to StationGeoCoordinate(14.6106, 121.0262),
        "LRT2-GIL" to StationGeoCoordinate(14.6135, 121.0342),
        "LRT2-BGO" to StationGeoCoordinate(14.6186, 121.0428),
        "LRT2-CUB" to StationGeoCoordinate(14.6228, 121.0528),
        "LRT2-ANO" to StationGeoCoordinate(14.6279, 121.0647),
        "LRT2-KAT" to StationGeoCoordinate(14.6308, 121.0726),
        "LRT2-SAN" to StationGeoCoordinate(14.6223, 121.0859),
        "LRT2-MAR" to StationGeoCoordinate(14.6204, 121.1000),
        "LRT2-ANT" to StationGeoCoordinate(14.6248, 121.1213),

        // MRT-3 (13 stations, North to South)
        "MRT3-NAV" to StationGeoCoordinate(14.6522, 121.0323),
        "MRT3-QAV" to StationGeoCoordinate(14.6427, 121.0387),
        "MRT3-GMA" to StationGeoCoordinate(14.6352, 121.0433),
        "MRT3-CUB" to StationGeoCoordinate(14.6195, 121.0511),
        "MRT3-SAN" to StationGeoCoordinate(14.6078, 121.0564),
        "MRT3-ORT" to StationGeoCoordinate(14.5878, 121.0567),
        "MRT3-SHW" to StationGeoCoordinate(14.5812, 121.0537),
        "MRT3-BON" to StationGeoCoordinate(14.5738, 121.0482),
        "MRT3-GUA" to StationGeoCoordinate(14.5673, 121.0456),
        "MRT3-BUE" to StationGeoCoordinate(14.5542, 121.0342),
        "MRT3-AYA" to StationGeoCoordinate(14.5492, 121.0279),
        "MRT3-MAG" to StationGeoCoordinate(14.5420, 121.0195),
        "MRT3-TAF" to StationGeoCoordinate(14.5376, 121.0022),
    )

    fun requireCoordinate(stationId: String): StationGeoCoordinate =
        byStationId[stationId] ?: error("Missing verified GPS coordinates for station $stationId")
}
