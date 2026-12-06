package com.trencheck.app.data.model

import java.util.Locale

enum class RailLine(
    val code: String,
    val displayName: String,
    val endpoints: String,
) {
    LRT_1(
        code = "LRT-1",
        displayName = "LRT-1",
        endpoints = "Fernando Poe Jr. - Dr. Santos",
    ),
    LRT_2(
        code = "LRT-2",
        displayName = "LRT-2",
        endpoints = "Recto - Antipolo",
    ),
    MRT_3(
        code = "MRT-3",
        displayName = "MRT-3",
        endpoints = "North Avenue - Taft Avenue",
    ),
}

data class RailStation(
    val id: String,
    val code: String,
    val name: String,
    val line: RailLine,
    val sequence: Int,
    val transferNote: String? = null,
    val segmentNote: String? = null,
)

/**
 * Complete offline station directory for Metro Manila rail lines:
 * - LRT-1 (25 stations, including Cavite Extension Phase 1)
 * - LRT-2 (13 stations)
 * - MRT-3 (13 stations)
 */
object MetroManilaStations {
    val all: List<RailStation> = listOf(
        // LRT-1 (North to South, including Cavite Extension Phase 1)
        RailStation("LRT1-FPJ", "FPJ", "Fernando Poe Jr.", RailLine.LRT_1, 1, segmentNote = "Formerly Roosevelt"),
        RailStation("LRT1-BAL", "BAL", "Balintawak", RailLine.LRT_1, 2),
        RailStation("LRT1-MON", "MON", "Monumento", RailLine.LRT_1, 3),
        RailStation("LRT1-5TH", "5TH", "5th Avenue", RailLine.LRT_1, 4),
        RailStation("LRT1-RPA", "RPA", "R. Papa", RailLine.LRT_1, 5),
        RailStation("LRT1-ABA", "ABA", "Abad Santos", RailLine.LRT_1, 6),
        RailStation("LRT1-BLU", "BLU", "Blumentritt", RailLine.LRT_1, 7),
        RailStation("LRT1-TAY", "TAY", "Tayuman", RailLine.LRT_1, 8),
        RailStation("LRT1-BAM", "BAM", "Bambang", RailLine.LRT_1, 9),
        RailStation("LRT1-DJO", "DJO", "Doroteo Jose", RailLine.LRT_1, 10, transferNote = "Transfer: LRT-2 Recto"),
        RailStation("LRT1-CAR", "CAR", "Carriedo", RailLine.LRT_1, 11),
        RailStation("LRT1-CTR", "CTR", "Central Terminal", RailLine.LRT_1, 12),
        RailStation("LRT1-UNA", "UNA", "United Nations", RailLine.LRT_1, 13),
        RailStation("LRT1-PGI", "PGI", "Pedro Gil", RailLine.LRT_1, 14),
        RailStation("LRT1-QUI", "QUI", "Quirino", RailLine.LRT_1, 15),
        RailStation("LRT1-VCR", "VCR", "Vito Cruz", RailLine.LRT_1, 16),
        RailStation("LRT1-GPU", "GPU", "Gil Puyat", RailLine.LRT_1, 17),
        RailStation("LRT1-LIB", "LIB", "Libertad", RailLine.LRT_1, 18),
        RailStation("LRT1-EDS", "EDS", "EDSA", RailLine.LRT_1, 19, transferNote = "Transfer: MRT-3 Taft Avenue"),
        RailStation("LRT1-BAC", "BAC", "Baclaran", RailLine.LRT_1, 20),
        RailStation("LRT1-RED", "RED", "Redemptorist-Aseana", RailLine.LRT_1, 21, segmentNote = "Cavite Ext. Phase 1"),
        RailStation("LRT1-MIA", "MIA", "MIA Road", RailLine.LRT_1, 22, segmentNote = "Cavite Ext. Phase 1"),
        RailStation("LRT1-PIT", "PIT", "PITX", RailLine.LRT_1, 23, segmentNote = "Cavite Ext. Phase 1"),
        RailStation("LRT1-NIN", "NIN", "Ninoy Aquino Avenue", RailLine.LRT_1, 24, segmentNote = "Cavite Ext. Phase 1"),
        RailStation("LRT1-DRS", "DRS", "Dr. Santos", RailLine.LRT_1, 25, segmentNote = "Cavite Ext. Phase 1"),

        // LRT-2 (West to East)
        RailStation("LRT2-REC", "REC", "Recto", RailLine.LRT_2, 1, transferNote = "Transfer: LRT-1 Doroteo Jose"),
        RailStation("LRT2-LEG", "LEG", "Legarda", RailLine.LRT_2, 2),
        RailStation("LRT2-PUR", "PUR", "Pureza", RailLine.LRT_2, 3),
        RailStation("LRT2-VMA", "VMA", "V. Mapa", RailLine.LRT_2, 4),
        RailStation("LRT2-JRU", "JRU", "J. Ruiz", RailLine.LRT_2, 5),
        RailStation("LRT2-GIL", "GIL", "Gilmore", RailLine.LRT_2, 6),
        RailStation("LRT2-BGO", "BGO", "Betty Go-Belmonte", RailLine.LRT_2, 7),
        RailStation("LRT2-CUB", "CUB", "Araneta Center-Cubao", RailLine.LRT_2, 8, transferNote = "Transfer: MRT-3 Cubao"),
        RailStation("LRT2-ANO", "ANO", "Anonas", RailLine.LRT_2, 9),
        RailStation("LRT2-KAT", "KAT", "Katipunan", RailLine.LRT_2, 10),
        RailStation("LRT2-SAN", "SAN", "Santolan", RailLine.LRT_2, 11),
        RailStation("LRT2-MAR", "MAR", "Marikina-Pasig", RailLine.LRT_2, 12),
        RailStation("LRT2-ANT", "ANT", "Antipolo", RailLine.LRT_2, 13),

        // MRT-3 (North to South)
        RailStation("MRT3-NAV", "NAV", "North Avenue", RailLine.MRT_3, 1),
        RailStation("MRT3-QAV", "QAV", "Quezon Avenue", RailLine.MRT_3, 2),
        RailStation("MRT3-GMA", "GMA", "GMA-Kamuning", RailLine.MRT_3, 3),
        RailStation("MRT3-CUB", "CUB", "Araneta Center-Cubao", RailLine.MRT_3, 4, transferNote = "Transfer: LRT-2 Cubao"),
        RailStation("MRT3-SAN", "SAN", "Santolan-Annapolis", RailLine.MRT_3, 5),
        RailStation("MRT3-ORT", "ORT", "Ortigas", RailLine.MRT_3, 6),
        RailStation("MRT3-SHW", "SHW", "Shaw Boulevard", RailLine.MRT_3, 7),
        RailStation("MRT3-BON", "BON", "Boni", RailLine.MRT_3, 8),
        RailStation("MRT3-GUA", "GUA", "Guadalupe", RailLine.MRT_3, 9),
        RailStation("MRT3-BUE", "BUE", "Buendia", RailLine.MRT_3, 10),
        RailStation("MRT3-AYA", "AYA", "Ayala", RailLine.MRT_3, 11),
        RailStation("MRT3-MAG", "MAG", "Magallanes", RailLine.MRT_3, 12),
        RailStation("MRT3-TAF", "TAF", "Taft Avenue", RailLine.MRT_3, 13, transferNote = "Transfer: LRT-1 EDSA"),
    )

    private val byId: Map<String, RailStation> = all.associateBy { it.id }

    fun findById(stationId: String?): RailStation? = stationId?.let { byId[it] }

    fun filter(line: RailLine?, query: String): List<RailStation> {
        val trimmed = query.trim().lowercase(Locale.ROOT)
        return all.filter { station ->
            val matchesLine = line == null || station.line == line
            if (!matchesLine) return@filter false
            if (trimmed.isEmpty()) return@filter true
            station.name.lowercase(Locale.ROOT).contains(trimmed) ||
                station.code.lowercase(Locale.ROOT).contains(trimmed) ||
                station.line.code.lowercase(Locale.ROOT).contains(trimmed) ||
                (station.segmentNote?.lowercase(Locale.ROOT)?.contains(trimmed) == true) ||
                (station.transferNote?.lowercase(Locale.ROOT)?.contains(trimmed) == true)
        }
    }
}
