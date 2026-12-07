package com.trencheck.app.data.local

import kotlin.math.ceil

data class InterchangeGuide(
    val id: String,
    val title: String,
    val linesLabel: String,
    val walkingTime: String,
    val stationIds: List<String>,
    val steps: List<String>,
    val note: String,
)

/**
 * Complete offline Metro Manila transit dataset:
 * - 51 stations (LRT-1 including Cavite Extension Phase 1, LRT-2, MRT-3) with WGS84 coordinates
 * - Distance-based Stored Value (Beep) & Single Journey Ticket (SJT) fare matrices
 * - Street-side entrance & platform gate guides with key commuter landmarks
 * - Step-by-step walking directions for the 3 major cross-line interchanges
 */
object TransitOfflineSeedData {

    val stations: List<StationEntity> = listOf(
        // LRT-1 (25 stations, North to South, including Cavite Extension Phase 1)
        StationEntity("LRT1-FPJ", "FPJ", "Fernando Poe Jr.", "LRT-1", 1, 14.6575, 121.0211, segmentNote = "Formerly Roosevelt"),
        StationEntity("LRT1-BAL", "BAL", "Balintawak", "LRT-1", 2, 14.6574, 121.0039),
        StationEntity("LRT1-MON", "MON", "Monumento", "LRT-1", 3, 14.6543, 120.9839),
        StationEntity("LRT1-5TH", "5TH", "5th Avenue", "LRT-1", 4, 14.6444, 120.9836),
        StationEntity("LRT1-RPA", "RPA", "R. Papa", "LRT-1", 5, 14.6361, 120.9823),
        StationEntity("LRT1-ABA", "ABA", "Abad Santos", "LRT-1", 6, 14.6305, 120.9814),
        StationEntity("LRT1-BLU", "BLU", "Blumentritt", "LRT-1", 7, 14.6226, 120.9829),
        StationEntity("LRT1-TAY", "TAY", "Tayuman", "LRT-1", 8, 14.6167, 120.9828),
        StationEntity("LRT1-BAM", "BAM", "Bambang", "LRT-1", 9, 14.6111, 120.9824),
        StationEntity("LRT1-DJO", "DJO", "Doroteo Jose", "LRT-1", 10, 14.6054, 120.9821, transferStationId = "LRT2-REC", transferNote = "LRT-2 Recto"),
        StationEntity("LRT1-CAR", "CAR", "Carriedo", "LRT-1", 11, 14.5992, 120.9814),
        StationEntity("LRT1-CTR", "CTR", "Central Terminal", "LRT-1", 12, 14.5928, 120.9816),
        StationEntity("LRT1-UNA", "UNA", "United Nations", "LRT-1", 13, 14.5825, 120.9846),
        StationEntity("LRT1-PGI", "PGI", "Pedro Gil", "LRT-1", 14, 14.5766, 120.9881),
        StationEntity("LRT1-QUI", "QUI", "Quirino", "LRT-1", 15, 14.5702, 120.9916),
        StationEntity("LRT1-VCR", "VCR", "Vito Cruz", "LRT-1", 16, 14.5633, 120.9948),
        StationEntity("LRT1-GPU", "GPU", "Gil Puyat", "LRT-1", 17, 14.5541, 120.9972),
        StationEntity("LRT1-LIB", "LIB", "Libertad", "LRT-1", 18, 14.5477, 120.9986),
        StationEntity("LRT1-EDS", "EDS", "EDSA", "LRT-1", 19, 14.5388, 121.0006, transferStationId = "MRT3-TAF", transferNote = "MRT-3 Taft Ave"),
        StationEntity("LRT1-BAC", "BAC", "Baclaran", "LRT-1", 20, 14.5343, 120.9984),
        StationEntity("LRT1-RED", "RED", "Redemptorist-Aseana", "LRT-1", 21, 14.5303, 120.9929, segmentNote = "Cavite Ext. Phase 1"),
        StationEntity("LRT1-MIA", "MIA", "MIA Road", "LRT-1", 22, 14.5186, 120.9930, segmentNote = "Cavite Ext. Phase 1"),
        StationEntity("LRT1-PIT", "PIT", "PITX", "LRT-1", 23, 14.5103, 120.9901, segmentNote = "Cavite Ext. Phase 1"),
        StationEntity("LRT1-NIN", "NIN", "Ninoy Aquino Avenue", "LRT-1", 24, 14.4992, 120.9944, segmentNote = "Cavite Ext. Phase 1"),
        StationEntity("LRT1-DRS", "DRS", "Dr. Santos", "LRT-1", 25, 14.4853, 120.9896, segmentNote = "Cavite Ext. Phase 1"),

        // LRT-2 (13 stations, West to East)
        StationEntity("LRT2-REC", "REC", "Recto", "LRT-2", 1, 14.6036, 120.9835, transferStationId = "LRT1-DJO", transferNote = "LRT-1 Doroteo Jose"),
        StationEntity("LRT2-LEG", "LEG", "Legarda", "LRT-2", 2, 14.6009, 120.9925),
        StationEntity("LRT2-PUR", "PUR", "Pureza", "LRT-2", 3, 14.6017, 121.0052),
        StationEntity("LRT2-VMA", "VMA", "V. Mapa", "LRT-2", 4, 14.6041, 121.0171),
        StationEntity("LRT2-JRU", "JRU", "J. Ruiz", "LRT-2", 5, 14.6106, 121.0262),
        StationEntity("LRT2-GIL", "GIL", "Gilmore", "LRT-2", 6, 14.6135, 121.0342),
        StationEntity("LRT2-BGO", "BGO", "Betty Go-Belmonte", "LRT-2", 7, 14.6186, 121.0428),
        StationEntity("LRT2-CUB", "CUB", "Araneta Center-Cubao", "LRT-2", 8, 14.6228, 121.0528, transferStationId = "MRT3-CUB", transferNote = "MRT-3 Cubao"),
        StationEntity("LRT2-ANO", "ANO", "Anonas", "LRT-2", 9, 14.6279, 121.0647),
        StationEntity("LRT2-KAT", "KAT", "Katipunan", "LRT-2", 10, 14.6308, 121.0726),
        StationEntity("LRT2-SAN", "SAN", "Santolan", "LRT-2", 11, 14.6223, 121.0859),
        StationEntity("LRT2-MAR", "MAR", "Marikina-Pasig", "LRT-2", 12, 14.6204, 121.1000),
        StationEntity("LRT2-ANT", "ANT", "Antipolo", "LRT-2", 13, 14.6248, 121.1213),

        // MRT-3 (13 stations, North to South)
        StationEntity("MRT3-NAV", "NAV", "North Avenue", "MRT-3", 1, 14.6522, 121.0323),
        StationEntity("MRT3-QAV", "QAV", "Quezon Avenue", "MRT-3", 2, 14.6427, 121.0387),
        StationEntity("MRT3-GMA", "GMA", "GMA-Kamuning", "MRT-3", 3, 14.6352, 121.0433),
        StationEntity("MRT3-CUB", "CUB", "Araneta Center-Cubao", "MRT-3", 4, 14.6195, 121.0511, transferStationId = "LRT2-CUB", transferNote = "LRT-2 Cubao"),
        StationEntity("MRT3-SAN", "SAN", "Santolan-Annapolis", "MRT-3", 5, 14.6078, 121.0564),
        StationEntity("MRT3-ORT", "ORT", "Ortigas", "MRT-3", 6, 14.5878, 121.0567),
        StationEntity("MRT3-SHW", "SHW", "Shaw Boulevard", "MRT-3", 7, 14.5812, 121.0537),
        StationEntity("MRT3-BON", "BON", "Boni", "MRT-3", 8, 14.5738, 121.0482),
        StationEntity("MRT3-GUA", "GUA", "Guadalupe", "MRT-3", 9, 14.5673, 121.0456),
        StationEntity("MRT3-BUE", "BUE", "Buendia", "MRT-3", 10, 14.5542, 121.0342),
        StationEntity("MRT3-AYA", "AYA", "Ayala", "MRT-3", 11, 14.5492, 121.0279),
        StationEntity("MRT3-MAG", "MAG", "Magallanes", "MRT-3", 12, 14.5420, 121.0195),
        StationEntity("MRT3-TAF", "TAF", "Taft Avenue", "MRT-3", 13, 14.5376, 121.0022, transferStationId = "LRT1-EDS", transferNote = "LRT-1 EDSA"),
    )

    /**
     * Exact official symmetric LRT-1 Stored Value (Beep) fare matrix in Philippine Pesos (25x25, FPJ to Dr. Santos).
     * Key official checkpoints from FPJ:
     * BAL=19, MON=20, 5TH=22, RPA=23, ABA=24, DJO=30, EDS=42, DRS=52.
     * Single Journey Ticket (SJT) fares round up to the nearest ₱5 (min ₱20, max ₱55).
     */
    private val lrt1StoredValuePesosMatrix: Array<IntArray> = arrayOf(
        //       FPJ BAL MON 5TH RPA ABA BLU TAY BAM DJO CAR CTR UNA PGI QUI VCR GPU LIB EDS BAC RED MIA PIT NIN DRS
        intArrayOf(16, 19, 20, 22, 23, 24, 26, 27, 28, 30, 31, 32, 34, 35, 36, 38, 39, 40, 42, 43, 44, 46, 48, 50, 52), // 0  FPJ
        intArrayOf(19, 16, 18, 19, 20, 21, 23, 24, 25, 27, 28, 29, 31, 32, 33, 35, 36, 37, 39, 40, 41, 43, 45, 47, 49), // 1  BAL
        intArrayOf(20, 18, 16, 18, 19, 20, 22, 23, 24, 26, 27, 28, 30, 31, 32, 34, 35, 36, 38, 39, 40, 42, 44, 46, 48), // 2  MON
        intArrayOf(22, 19, 18, 16, 17, 18, 20, 21, 22, 24, 25, 26, 28, 29, 30, 32, 33, 34, 36, 37, 38, 40, 42, 44, 46), // 3  5TH
        intArrayOf(23, 20, 19, 17, 16, 17, 19, 20, 21, 23, 24, 25, 27, 28, 29, 31, 32, 33, 35, 36, 37, 39, 41, 43, 45), // 4  RPA
        intArrayOf(24, 21, 20, 18, 17, 16, 18, 19, 20, 22, 23, 24, 26, 27, 28, 30, 31, 32, 34, 35, 36, 38, 40, 42, 44), // 5  ABA
        intArrayOf(26, 23, 22, 20, 19, 18, 16, 17, 18, 20, 21, 22, 24, 25, 26, 28, 29, 30, 32, 33, 34, 36, 38, 40, 42), // 6  BLU
        intArrayOf(27, 24, 23, 21, 20, 19, 17, 16, 17, 19, 20, 21, 23, 24, 25, 27, 28, 29, 31, 32, 33, 35, 37, 39, 41), // 7  TAY
        intArrayOf(28, 25, 24, 22, 21, 20, 18, 17, 16, 18, 19, 20, 22, 23, 24, 26, 27, 28, 30, 31, 32, 34, 36, 38, 40), // 8  BAM
        intArrayOf(30, 27, 26, 24, 23, 22, 20, 19, 18, 16, 17, 18, 20, 21, 22, 24, 25, 26, 28, 29, 30, 32, 34, 36, 38), // 9  DJO
        intArrayOf(31, 28, 27, 25, 24, 23, 21, 20, 19, 17, 16, 17, 19, 20, 21, 23, 24, 25, 27, 28, 29, 31, 33, 35, 37), // 10 CAR
        intArrayOf(32, 29, 28, 26, 25, 24, 22, 21, 20, 18, 17, 16, 18, 19, 20, 22, 23, 24, 26, 27, 28, 30, 32, 34, 36), // 11 CTR
        intArrayOf(34, 31, 30, 28, 27, 26, 24, 23, 22, 20, 19, 18, 16, 17, 18, 20, 21, 22, 24, 25, 26, 28, 30, 32, 34), // 12 UNA
        intArrayOf(35, 32, 31, 29, 28, 27, 25, 24, 23, 21, 20, 19, 17, 16, 17, 19, 20, 21, 23, 24, 25, 27, 29, 31, 33), // 13 PGI
        intArrayOf(36, 33, 32, 30, 29, 28, 26, 25, 24, 22, 21, 20, 18, 17, 16, 18, 19, 20, 22, 23, 24, 26, 28, 30, 32), // 14 QUI
        intArrayOf(38, 35, 34, 32, 31, 30, 28, 27, 26, 24, 23, 22, 20, 19, 18, 16, 17, 18, 20, 21, 22, 24, 26, 28, 30), // 15 VCR
        intArrayOf(39, 36, 35, 33, 32, 31, 29, 28, 27, 25, 24, 23, 21, 20, 19, 17, 16, 17, 19, 20, 21, 23, 25, 27, 29), // 16 GPU
        intArrayOf(40, 37, 36, 34, 33, 32, 30, 29, 28, 26, 25, 24, 22, 21, 20, 18, 17, 16, 18, 19, 20, 22, 24, 26, 28), // 17 LIB
        intArrayOf(42, 39, 38, 36, 35, 34, 32, 31, 30, 28, 27, 26, 24, 23, 22, 20, 19, 18, 16, 17, 18, 20, 22, 24, 26), // 18 EDS
        intArrayOf(43, 40, 39, 37, 36, 35, 33, 32, 31, 29, 28, 27, 25, 24, 23, 21, 20, 19, 17, 16, 17, 19, 21, 23, 25), // 19 BAC
        intArrayOf(44, 41, 40, 38, 37, 36, 34, 33, 32, 30, 29, 28, 26, 25, 24, 22, 21, 20, 18, 17, 16, 18, 20, 22, 24), // 20 RED
        intArrayOf(46, 43, 42, 40, 39, 38, 36, 35, 34, 32, 31, 30, 28, 27, 26, 24, 23, 22, 20, 19, 18, 16, 18, 20, 22), // 21 MIA
        intArrayOf(48, 45, 44, 42, 41, 40, 38, 37, 36, 34, 33, 32, 30, 29, 28, 26, 25, 24, 22, 21, 20, 18, 16, 18, 20), // 22 PIT
        intArrayOf(50, 47, 46, 44, 43, 42, 40, 39, 38, 36, 35, 34, 32, 31, 30, 28, 27, 26, 24, 23, 22, 20, 18, 16, 18), // 23 NIN
        intArrayOf(52, 49, 48, 46, 45, 44, 42, 41, 40, 38, 37, 36, 34, 33, 32, 30, 29, 28, 26, 25, 24, 22, 20, 18, 16), // 24 DRS
    )

    /**
     * Exact official symmetric LRT-2 Stored Value (Beep) fare matrix in Philippine Pesos (13x13, Recto to Antipolo).
     * Stored Value range: ₱14 to ₱33. SJT rounds up to nearest ₱5 (₱15 to ₱35).
     */
    private val lrt2StoredValuePesosMatrix: Array<IntArray> = arrayOf(
        //       REC LEG PUR VMA JRU GIL BGO CUB ANO KAT SAN MAR ANT
        intArrayOf(14, 14, 15, 17, 19, 20, 21, 23, 25, 26, 29, 31, 33), // 0  REC
        intArrayOf(14, 14, 14, 15, 17, 19, 20, 21, 23, 24, 27, 29, 31), // 1  LEG
        intArrayOf(15, 14, 14, 14, 15, 17, 18, 20, 22, 23, 25, 28, 30), // 2  PUR
        intArrayOf(17, 15, 14, 14, 14, 15, 16, 18, 20, 21, 23, 26, 28), // 3  VMA
        intArrayOf(19, 17, 15, 14, 14, 14, 15, 16, 18, 19, 21, 24, 26), // 4  JRU
        intArrayOf(20, 19, 17, 15, 14, 14, 14, 15, 16, 17, 20, 22, 25), // 5  GIL
        intArrayOf(21, 20, 18, 16, 15, 14, 14, 14, 15, 16, 18, 21, 23), // 6  BGO
        intArrayOf(23, 21, 20, 18, 16, 15, 14, 14, 14, 14, 17, 19, 22), // 7  CUB
        intArrayOf(25, 23, 22, 20, 18, 16, 15, 14, 14, 14, 15, 18, 20), // 8  ANO
        intArrayOf(26, 24, 23, 21, 19, 17, 16, 14, 14, 14, 14, 17, 19), // 9  KAT
        intArrayOf(29, 27, 25, 23, 21, 20, 18, 17, 15, 14, 14, 14, 16), // 10 SAN
        intArrayOf(31, 29, 28, 26, 24, 22, 21, 19, 18, 17, 14, 14, 14), // 11 MAR
        intArrayOf(33, 31, 30, 28, 26, 25, 23, 22, 20, 19, 16, 14, 14), // 12 ANT
    )

    // Official MRT-3 symmetric station-to-station fare matrix in Philippine Pesos (both Beep & SJT, ₱13–₱28)
    private val mrt3FarePesosMatrix: Array<IntArray> = arrayOf(
        //       NAV QAV GMA CUB SAN ORT SHW BON GUA BUE AYA MAG TAF
        intArrayOf(13, 13, 13, 16, 16, 20, 20, 20, 24, 24, 24, 28, 28), // NAV
        intArrayOf(13, 13, 13, 13, 16, 16, 20, 20, 20, 24, 24, 24, 28), // QAV
        intArrayOf(13, 13, 13, 13, 13, 16, 16, 20, 20, 20, 24, 24, 28), // GMA
        intArrayOf(16, 13, 13, 13, 13, 16, 16, 16, 20, 20, 20, 24, 24), // CUB
        intArrayOf(16, 16, 13, 13, 13, 13, 16, 16, 16, 20, 20, 20, 24), // SAN
        intArrayOf(20, 16, 16, 16, 13, 13, 13, 13, 16, 16, 20, 20, 24), // ORT
        intArrayOf(20, 20, 16, 16, 16, 13, 13, 13, 13, 16, 16, 20, 20), // SHW
        intArrayOf(20, 20, 20, 16, 16, 13, 13, 13, 13, 13, 16, 16, 20), // BON
        intArrayOf(24, 20, 20, 20, 16, 16, 13, 13, 13, 13, 13, 16, 20), // GUA
        intArrayOf(24, 24, 20, 20, 20, 16, 16, 13, 13, 13, 13, 13, 16), // BUE
        intArrayOf(24, 24, 24, 20, 20, 20, 16, 16, 13, 13, 13, 13, 16), // AYA
        intArrayOf(28, 24, 24, 24, 20, 20, 20, 16, 16, 13, 13, 13, 13), // MAG
        intArrayOf(28, 28, 28, 24, 24, 24, 20, 20, 20, 16, 16, 13, 13), // TAF
    )

    fun buildFareMatrix(): List<FareMatrixEntity> {
        val entries = mutableListOf<FareMatrixEntity>()

        // LRT-1 (25x25 exact lookup table)
        val lrt1Stations = stations.filter { it.lineCode == "LRT-1" }
        for (i in lrt1Stations.indices) {
            for (j in lrt1Stations.indices) {
                val svPesos = lrt1StoredValuePesosMatrix[i][j].toLong()
                val sjtPesos = (ceil(svPesos / 5.0).toLong() * 5L).coerceIn(20L, 55L)
                entries.add(
                    FareMatrixEntity(
                        lineCode = "LRT-1",
                        originStationId = lrt1Stations[i].id,
                        destinationStationId = lrt1Stations[j].id,
                        storedValueCentavos = svPesos * 100L,
                        sjtCentavos = sjtPesos * 100L,
                    ),
                )
            }
        }

        // LRT-2 (13x13 exact lookup table)
        val lrt2Stations = stations.filter { it.lineCode == "LRT-2" }
        for (i in lrt2Stations.indices) {
            for (j in lrt2Stations.indices) {
                val svPesos = lrt2StoredValuePesosMatrix[i][j].toLong()
                val sjtPesos = (ceil(svPesos / 5.0).toLong() * 5L).coerceIn(15L, 35L)
                entries.add(
                    FareMatrixEntity(
                        lineCode = "LRT-2",
                        originStationId = lrt2Stations[i].id,
                        destinationStationId = lrt2Stations[j].id,
                        storedValueCentavos = svPesos * 100L,
                        sjtCentavos = sjtPesos * 100L,
                    ),
                )
            }
        }

        // MRT-3 (13x13 exact lookup table: identical Beep & SJT rates)
        val mrt3Stations = stations.filter { it.lineCode == "MRT-3" }
        for (i in mrt3Stations.indices) {
            for (j in mrt3Stations.indices) {
                val pesos = mrt3FarePesosMatrix[i][j].toLong()
                entries.add(
                    FareMatrixEntity(
                        lineCode = "MRT-3",
                        originStationId = mrt3Stations[i].id,
                        destinationStationId = mrt3Stations[j].id,
                        storedValueCentavos = pesos * 100L,
                        sjtCentavos = pesos * 100L,
                    ),
                )
            }
        }

        return entries
    }

    val gateGuides: List<GateGuideEntity> = listOf(
        // LRT-1 Gate Guides
        GateGuideEntity(
            stationId = "LRT1-FPJ",
            lineCode = "LRT-1",
            stationName = "Fernando Poe Jr.",
            stationCode = "FPJ",
            boundALabel = "To FPJ (Exit / Drop-off)",
            boundAEntrance = "WalterMart North EDSA Side (South Side of EDSA)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "S&R Congressional / Muñoz Market Side (North Side of EDSA)",
            concourseNote = "Shared concourse under platforms. You can cross bounds inside the paid/unpaid concourse.",
            landmarks = "WalterMart, S&R Congressional, Muñoz Market, Roosevelt, EDSA Carousel Muñoz",
        ),
        GateGuideEntity(
            stationId = "LRT1-BAL",
            lineCode = "LRT-1",
            stationName = "Balintawak",
            stationCode = "BAL",
            boundALabel = "To FPJ (Eastbound)",
            boundAEntrance = "Ayala Malls Cloverleaf / Puregold Side",
            boundBLabel = "To Dr. Santos (Westbound)",
            boundBEntrance = "Balintawak Market / NLEX Southbound Side",
            concourseNote = "Shared concourse level below tracks.",
            landmarks = "Ayala Malls Cloverleaf, Balintawak Market, NLEX, Puregold",
        ),
        GateGuideEntity(
            stationId = "LRT1-MON",
            lineCode = "LRT-1",
            stationName = "Monumento",
            stationCode = "MON",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Victory Central Mall / MCU Side (East Side)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "SM City Grand Central Direct Walkway (West Side)",
            concourseNote = "Separate side platforms. Check Rizal Ave side before climbing.",
            landmarks = "SM City Grand Central, Victory Central Mall, Monumento Circle, MCU, EDSA Carousel",
        ),
        GateGuideEntity(
            stationId = "LRT1-5TH",
            lineCode = "LRT-1",
            stationName = "5th Avenue",
            stationCode = "5TH",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Rizal Ave East Side (C-3 Eastbound)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Rizal Ave West Side (C-3 Westbound / Grace Park)",
            concourseNote = "No paid crossover between bounds. Enter on the correct street side.",
            landmarks = "C-3 Road, Grace Park, Taoist Temple",
        ),
        GateGuideEntity(
            stationId = "LRT1-RPA",
            lineCode = "LRT-1",
            stationName = "R. Papa",
            stationCode = "RPA",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Rizal Ave East Side (La Loma)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Rizal Ave West Side (Ricardo Papa St.)",
            concourseNote = "No paid crossover between bounds. Confirm direction at street level.",
            landmarks = "R. Papa Street, La Loma, Manila Chinese Cemetery",
        ),
        GateGuideEntity(
            stationId = "LRT1-ABA",
            lineCode = "LRT-1",
            stationName = "Abad Santos",
            stationCode = "ABA",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Rizal Ave East Side",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Rizal Ave West Side (Jose Abad Santos Ave)",
            concourseNote = "Separate street-side entrances. No internal crossover.",
            landmarks = "Jose Abad Santos Avenue, Tondo",
        ),
        GateGuideEntity(
            stationId = "LRT1-BLU",
            lineCode = "LRT-1",
            stationName = "Blumentritt",
            stationCode = "BLU",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Blumentritt Market East Side (Rizal Ave)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "PNR Blumentritt / Chinese General Hospital Side",
            concourseNote = "Separate street-side stairs. Verify bound before entering.",
            landmarks = "Blumentritt Market, Chinese General Hospital, PNR Blumentritt",
        ),
        GateGuideEntity(
            stationId = "LRT1-TAY",
            lineCode = "LRT-1",
            stationName = "Tayuman",
            stationCode = "TAY",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "San Lazaro / SM City San Lazaro Side (East)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Tayuman St. West Side (Going to Pritil / Tondo)",
            concourseNote = "Separate street-side entrances. No paid crossover.",
            landmarks = "SM City San Lazaro, Department of Health, Jose Reyes Hospital, Tayuman",
        ),
        GateGuideEntity(
            stationId = "LRT1-BAM",
            lineCode = "LRT-1",
            stationName = "Bambang",
            stationCode = "BAM",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Rizal Ave East Side (Medical Supplies / UST side)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Rizal Ave West Side (Metropolitan Medical Center)",
            concourseNote = "Separate entrances per bound. Check street side before climbing.",
            landmarks = "Bambang Medical Supplies, Metropolitan Medical Center, UST",
        ),
        GateGuideEntity(
            stationId = "LRT1-DJO",
            lineCode = "LRT-1",
            stationName = "Doroteo Jose",
            stationCode = "DJO",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Rizal Ave East Side / LRT-2 Recto Footbridge",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Rizal Ave West Side (Odeon Terminal Mall / Divisoria jeepneys)",
            concourseNote = "Elevated crossover bridge connects both bounds and leads directly to LRT-2 Recto walkway.",
            landmarks = "LRT-2 Recto Transfer, Odeon Mall, Isetann Recto, Fabella Hospital, Avenida",
            isTransferHub = true,
        ),
        GateGuideEntity(
            stationId = "LRT1-CAR",
            lineCode = "LRT-1",
            stationName = "Carriedo",
            stationCode = "CAR",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Quiapo Church / Plaza Miranda Side (East)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Santa Cruz Church / Escolta / Binondo Side (West)",
            concourseNote = "Shared concourse under platforms allows switching bounds before tapping.",
            landmarks = "Quiapo Church, Sta. Cruz Church, Binondo, Escolta, Raon",
        ),
        GateGuideEntity(
            stationId = "LRT1-CTR",
            lineCode = "LRT-1",
            stationName = "Central Terminal",
            stationCode = "CTR",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "SM City Manila / Manila City Hall Entrance",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Lawton / Arroceros Forest Park Entrance",
            concourseNote = "Large shared concourse level. Enter from either gate and follow North/South platform signs.",
            landmarks = "SM City Manila, Manila City Hall, Intramuros, PLM, Mapua, Lawton, Arroceros",
        ),
        GateGuideEntity(
            stationId = "LRT1-UNA",
            lineCode = "LRT-1",
            stationName = "United Nations",
            stationCode = "UNA",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Taft Ave East Side (NBI / Emilio Aguinaldo College)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave West Side (Rizal Park / Times Plaza / Manila Doctors)",
            concourseNote = "Separate side platforms. Use pedestrian crosswalk on UN Ave before climbing.",
            landmarks = "Rizal Park, Luneta, NBI, Manila Doctors Hospital, Times Plaza, Kalaw",
        ),
        GateGuideEntity(
            stationId = "LRT1-PGI",
            lineCode = "LRT-1",
            stationName = "Pedro Gil",
            stationCode = "PGI",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Taft Ave East Side (PGH / UP Manila)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave West Side (Robinsons Place Manila / PCU)",
            concourseNote = "Separate entrances per direction. Cross Taft Ave at street level first.",
            landmarks = "Robinsons Place Manila, PGH, UP Manila, PCU, Ermita",
        ),
        GateGuideEntity(
            stationId = "LRT1-QUI",
            lineCode = "LRT-1",
            stationName = "Quirino",
            stationCode = "QUI",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Taft Ave East Side (San Andres / Paco)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave West Side (Manila Zoo / Malate / Adriatico)",
            concourseNote = "Separate street-side stairs. Confirm direction before tapping in.",
            landmarks = "Manila Zoo, Quirino Avenue, Malate, Ospital ng Maynila",
        ),
        GateGuideEntity(
            stationId = "LRT1-VCR",
            lineCode = "LRT-1",
            stationName = "Vito Cruz",
            stationCode = "VCR",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Taft Ave East Side (DLSU / CSB / St. Scholastica)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave West Side (Rizal Memorial Stadium / University Mall)",
            concourseNote = "No paid crossover. Enter on the DLSU side for Northbound, Stadium side for Southbound.",
            landmarks = "DLSU, De La Salle, Benilde, St. Scholastica, Rizal Memorial Stadium, CCP",
        ),
        GateGuideEntity(
            stationId = "LRT1-GPU",
            lineCode = "LRT-1",
            stationName = "Gil Puyat",
            stationCode = "GPU",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Taft Ave East Side (DLTB / JAC Liner Bus Terminals)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave West Side (McDonald's / Buendia going to MOA)",
            concourseNote = "Separate street-side entrances. Cross Buendia/Taft intersection at ground level.",
            landmarks = "Buendia Bus Terminals, JAC Liner, DLTB, Jam Liner, MOA Jeepneys, World Trade Center",
        ),
        GateGuideEntity(
            stationId = "LRT1-LIB",
            lineCode = "LRT-1",
            stationName = "Libertad",
            stationCode = "LIB",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Taft Ave East Side (Victory Pasay Mall / Libertad Market)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave West Side (Arnaiz Ave / Cartimar)",
            concourseNote = "Separate entrances per direction. Confirm bound at street level.",
            landmarks = "Victory Pasay Mall, Cartimar, Libertad Market, Arnaiz Avenue",
        ),
        GateGuideEntity(
            stationId = "LRT1-EDS",
            lineCode = "LRT-1",
            stationName = "EDSA",
            stationCode = "EDS",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Metropoint Mall East Entrance / MRT-3 Taft Footbridge",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave West Side (Going to Baclaran / MOA jeepneys)",
            concourseNote = "Use Metropoint Mall connecting walkway for direct transfer to MRT-3 Taft Avenue.",
            landmarks = "MRT-3 Taft Transfer, Metropoint Mall, Pasay Rotonda, MOA Jeepneys, EDSA Carousel",
            isTransferHub = true,
        ),
        GateGuideEntity(
            stationId = "LRT1-BAC",
            lineCode = "LRT-1",
            stationName = "Baclaran",
            stationCode = "BAC",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Taft Ave Extension East Side (Baclaran Tiangge)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Taft Ave Extension West Side (Baclaran Church side)",
            concourseNote = "Through-running station to Cavite Extension. Check Northbound vs Southbound platform signs.",
            landmarks = "Baclaran Market, Baclaran Church, Redemptorist",
        ),
        GateGuideEntity(
            stationId = "LRT1-RED",
            lineCode = "LRT-1",
            stationName = "Redemptorist-Aseana",
            stationCode = "RED",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Roxas Blvd / Bradco Ave Concourse Access",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Aseana City / Ayala Malls Manila Bay Access",
            concourseNote = "Modern shared concourse below tracks. Follow platform arrows after tapping in.",
            landmarks = "Aseana City, Ayala Malls Manila Bay, Baclaran Church, Solaire, Parqal",
        ),
        GateGuideEntity(
            stationId = "LRT1-MIA",
            lineCode = "LRT-1",
            stationName = "MIA Road",
            stationCode = "MIA",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "MIA Road / Coastal Road Concourse Entrance",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "NAIA / Tambo Street Access",
            concourseNote = "Shared concourse level. Elevators and escalators serve both bounds.",
            landmarks = "MIA Road, NAIA Terminal 1 & 2 Access, Coastal Mall, Tambo",
        ),
        GateGuideEntity(
            stationId = "LRT1-PIT",
            lineCode = "LRT-1",
            stationName = "PITX",
            stationCode = "PIT",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Direct PITX Terminal Level 2 Connecting Bridge",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "PITX Main Concourse / Kennedy Road Side",
            concourseNote = "Directly linked to PITX provincial & city bus terminal bays via covered concourse.",
            landmarks = "PITX, Parañaque Integrated Terminal Exchange, EDSA Carousel South Terminus, Asia World",
        ),
        GateGuideEntity(
            stationId = "LRT1-NIN",
            lineCode = "LRT-1",
            stationName = "Ninoy Aquino Avenue",
            stationCode = "NIN",
            boundALabel = "To FPJ (Northbound)",
            boundAEntrance = "Ninoy Aquino Ave Eastbound Side (Sto. Niño)",
            boundBLabel = "To Dr. Santos (Southbound)",
            boundBEntrance = "Ninoy Aquino Ave Westbound Side (Going to Sucat)",
            concourseNote = "Shared concourse beneath tracks with escalators and lifts to both bounds.",
            landmarks = "Ninoy Aquino Avenue, NAIA Terminal 1 Access, Duty Free Philippines",
        ),
        GateGuideEntity(
            stationId = "LRT1-DRS",
            lineCode = "LRT-1",
            stationName = "Dr. Santos",
            stationCode = "DRS",
            boundALabel = "To FPJ (Northbound Boarding)",
            boundAEntrance = "SM City Sucat Building A / Dr. A. Santos Ave Entrance",
            boundBLabel = "Arrival / Exit Only",
            boundBEntrance = "C-5 Extension / Sucat Terminal Exit",
            concourseNote = "Cavite Extension Phase 1 terminus. Shared concourse connects directly to SM City Sucat side.",
            landmarks = "SM City Sucat, Dr. A. Santos Avenue, C-5 Extension, Parañaque",
        ),

        // LRT-2 Gate Guides
        GateGuideEntity(
            stationId = "LRT2-REC",
            lineCode = "LRT-2",
            stationName = "Recto",
            stationCode = "REC",
            boundALabel = "To Antipolo (Eastbound)",
            boundAEntrance = "Isetann Cinerama / Recto Ave South Entrance or LRT-1 Bridge",
            boundBLabel = "Arrival Terminus (Westbound)",
            boundBEntrance = "Recto Ave North Entrance (Odeon / University Belt)",
            concourseNote = "Shared concourse. Follow overhead walkway signs to LRT-1 Doroteo Jose.",
            landmarks = "LRT-1 Doroteo Jose Transfer, Isetann Recto, FEU, UE, University Belt",
            isTransferHub = true,
        ),
        GateGuideEntity(
            stationId = "LRT2-LEG",
            lineCode = "LRT-2",
            stationName = "Legarda",
            stationCode = "LEG",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Legarda St. North Side (Sampaloc / Bustillos)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Legarda St. South Side (San Beda / CEU / Mendiola)",
            concourseNote = "Shared concourse level. Enter either side and choose platform after turnstiles.",
            landmarks = "Mendiola, San Beda, CEU, San Sebastian, Arellano University, Bustillos",
        ),
        GateGuideEntity(
            stationId = "LRT2-PUR",
            lineCode = "LRT-2",
            stationName = "Pureza",
            stationCode = "PUR",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Magsaysay Blvd North Side",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Magsaysay Blvd South Side (PUP Sta. Mesa / Pureza St.)",
            concourseNote = "Shared concourse level beneath tracks.",
            landmarks = "PUP Sta. Mesa, Pureza Street, EARIST, Jollibee Pureza",
        ),
        GateGuideEntity(
            stationId = "LRT2-VMA",
            lineCode = "LRT-2",
            stationName = "V. Mapa",
            stationCode = "VMA",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Magsaysay Blvd North Side (V. Mapa / Araneta Ave)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "SM City Sta. Mesa Direct Side (South Side)",
            concourseNote = "Shared concourse level. Direct sidewalk access to SM City Sta. Mesa.",
            landmarks = "SM City Sta. Mesa, UERM, CCP, Araneta Avenue",
        ),
        GateGuideEntity(
            stationId = "LRT2-JRU",
            lineCode = "LRT-2",
            stationName = "J. Ruiz",
            stationCode = "JRU",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Aurora Blvd North Side",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Aurora Blvd South Side (San Juan / Pinaglabanan)",
            concourseNote = "Shared concourse below platforms.",
            landmarks = "J. Ruiz Street, San Juan, Pinaglabanan Shrine",
        ),
        GateGuideEntity(
            stationId = "LRT2-GIL",
            lineCode = "LRT-2",
            stationName = "Gilmore",
            stationCode = "GIL",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Aurora Blvd North Side (Gilmore IT Center / Broadway)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Aurora Blvd South Side (Robinsons Magnolia / St. Paul QC)",
            concourseNote = "Shared concourse. Exit south stairs for Robinsons Magnolia and St. Paul.",
            landmarks = "Gilmore IT Center, Robinsons Magnolia, St. Paul University QC, St. Luke's QC",
        ),
        GateGuideEntity(
            stationId = "LRT2-BGO",
            lineCode = "LRT-2",
            stationName = "Betty Go-Belmonte",
            stationCode = "BGO",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Aurora Blvd North Side (New Manila)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Aurora Blvd South Side (Cubao / Betty Go St.)",
            concourseNote = "Shared concourse level under platforms.",
            landmarks = "Betty Go-Belmonte Street, New Manila, Trinity University of Asia",
        ),
        GateGuideEntity(
            stationId = "LRT2-CUB",
            lineCode = "LRT-2",
            stationName = "Araneta Center-Cubao",
            stationCode = "CUB",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Aurora Blvd North Entrance / Diamond Arcade",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Gateway Mall Direct Concourse (Level 3)",
            concourseNote = "Direct indoor link to Gateway Mall -> Smart Araneta Coliseum -> Farmers Plaza -> MRT-3 Cubao.",
            landmarks = "Gateway Mall, Smart Araneta Coliseum, Farmers Plaza, MRT-3 Cubao Transfer, Ali Mall",
            isTransferHub = true,
        ),
        GateGuideEntity(
            stationId = "LRT2-ANO",
            lineCode = "LRT-2",
            stationName = "Anonas",
            stationCode = "ANO",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Aurora Blvd North Side (Anonas St. / World Citi)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Aurora Blvd South Side (TIP QC / Project 4)",
            concourseNote = "Shared concourse level beneath tracks.",
            landmarks = "Anonas Ukay-Ukay, World Citi Medical Center, TIP Quezon City, St. Joseph Church",
        ),
        GateGuideEntity(
            stationId = "LRT2-KAT",
            lineCode = "LRT-2",
            stationName = "Katipunan",
            stationCode = "KAT",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "North Entrance (Katipunan Ave / Ateneo / UP Diliman jeepneys)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "South Entrance (Aurora Blvd / St. Bridget / PSBA)",
            concourseNote = "Underground station with shared mezzanine concourse.",
            landmarks = "Ateneo de Manila, UP Diliman, Miriam College, Katipunan Avenue, UP Town Center",
        ),
        GateGuideEntity(
            stationId = "LRT2-SAN",
            lineCode = "LRT-2",
            stationName = "Santolan",
            stationCode = "SAN",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Marcos Highway North Side (Marikina Riverbanks)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Marcos Highway South Side (SM City Marikina side)",
            concourseNote = "Shared concourse with pedestrian bridge across Marcos Highway.",
            landmarks = "SM City Marikina, Marikina Riverbanks, Santolan Pasig, Marcos Highway",
        ),
        GateGuideEntity(
            stationId = "LRT2-MAR",
            lineCode = "LRT-2",
            stationName = "Marikina-Pasig",
            stationCode = "MAR",
            boundALabel = "To Recto (Westbound)",
            boundAEntrance = "Sta. Lucia East Grand Mall Direct Bridge (North Side)",
            boundBLabel = "To Antipolo (Eastbound)",
            boundBEntrance = "Robinsons Metro East Direct Bridge (South Side)",
            concourseNote = "Shared concourse with direct mall footbridges on both sides of Marcos Highway.",
            landmarks = "Sta. Lucia Mall, Robinsons Metro East, Felix Avenue, Cainta Junction",
        ),
        GateGuideEntity(
            stationId = "LRT2-ANT",
            lineCode = "LRT-2",
            stationName = "Antipolo",
            stationCode = "ANT",
            boundALabel = "To Recto (Westbound Boarding)",
            boundAEntrance = "SM City Masinag Direct Entrance / Marcos Highway",
            boundBLabel = "Arrival / Exit",
            boundBEntrance = "Sumulong Highway / Masinag Market Exit",
            concourseNote = "Eastern terminus with shared concourse facing SM City Masinag.",
            landmarks = "SM City Masinag, Masinag Junction, Sumulong Highway, Antipolo",
        ),

        // MRT-3 Gate Guides
        GateGuideEntity(
            stationId = "MRT3-NAV",
            lineCode = "MRT-3",
            stationName = "North Avenue",
            stationCode = "NAV",
            boundALabel = "To North Ave (Exit / Drop-off)",
            boundAEntrance = "TriNoma Mall Direct Concourse Entrance",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "SM North EDSA / Paramount Side Bridge",
            concourseNote = "Shared concourse above tracks. TriNoma exit is at ground/concourse; SM North via footbridge.",
            landmarks = "TriNoma, SM North EDSA, Vertis North, EDSA Carousel North Ave",
        ),
        GateGuideEntity(
            stationId = "MRT3-QAV",
            lineCode = "MRT-3",
            stationName = "Quezon Avenue",
            stationCode = "QAV",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "Eton Centris Direct Entrance (East Side)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "McDonald's / Panay Ave / ABS-CBN Side (West Side)",
            concourseNote = "Shared concourse above EDSA. Cross via station footbridge even without riding.",
            landmarks = "Eton Centris, Quezon Avenue, ABS-CBN, Diliman, NAPOLCOM",
        ),
        GateGuideEntity(
            stationId = "MRT3-GMA",
            lineCode = "MRT-3",
            stationName = "GMA-Kamuning",
            stationCode = "GMA",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "EDSA East Side (Kamias / East Avenue)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "EDSA West Side (GMA Network / Timog Ave)",
            concourseNote = "Shared concourse over EDSA. Watch out for steep stairs on East Ave exit.",
            landmarks = "GMA Network, Kamuning, Timog Avenue, East Avenue, Quezon City Hall",
        ),
        GateGuideEntity(
            stationId = "MRT3-CUB",
            lineCode = "MRT-3",
            stationName = "Araneta Center-Cubao",
            stationCode = "CUB",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "Farmers Plaza Direct Entrance (Level 2)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "EDSA West Side (P. Tuazon / Provincial Bus Terminals)",
            concourseNote = "Exit through Farmers Plaza Level 2 and follow signs to Gateway Mall for LRT-2 Cubao.",
            landmarks = "Farmers Plaza, Gateway Mall, Smart Araneta Coliseum, LRT-2 Cubao Transfer",
            isTransferHub = true,
        ),
        GateGuideEntity(
            stationId = "MRT3-SAN",
            lineCode = "MRT-3",
            stationName = "Santolan-Annapolis",
            stationCode = "SAN",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "Camp Crame / Bonny Serrano Side (East)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "Annapolis St. / Greenhills Jeepney Side (West)",
            concourseNote = "Shared concourse above EDSA.",
            landmarks = "Camp Crame, Camp Aguinaldo, Annapolis Street, Greenhills Shopping Center",
        ),
        GateGuideEntity(
            stationId = "MRT3-ORT",
            lineCode = "MRT-3",
            stationName = "Ortigas",
            stationCode = "ORT",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "SM Megamall Building A / ADB Side (East)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "EDSA West Side (POEA / Robinsons Galleria walk)",
            concourseNote = "Shared concourse above EDSA. Narrow sidewalk along EDSA northbound toward Galleria.",
            landmarks = "SM Megamall, Robinsons Galleria, ADB, Podium, Ortigas Center, EDSA Shrine",
        ),
        GateGuideEntity(
            stationId = "MRT3-SHW",
            lineCode = "MRT-3",
            stationName = "Shaw Boulevard",
            stationCode = "SHW",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "Shangri-La Plaza Direct Link / Starmall EDSA Side",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "Greenfield District / Crossing Side (West)",
            concourseNote = "Large elevated concourse. South exit connects to Greenfield; North exit links to Shangri-La.",
            landmarks = "Shangri-La Plaza, Greenfield District, SM Megamall Building B, Starmall, Crossing",
        ),
        GateGuideEntity(
            stationId = "MRT3-BON",
            lineCode = "MRT-3",
            stationName = "Boni",
            stationCode = "BON",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "SM Light Mall Direct Entrance (East Side)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "Pioneer / Boni Ave West Side (GA Tower)",
            concourseNote = "Shared concourse above EDSA with direct walkway into SM Light Mall.",
            landmarks = "SM Light Mall, Pioneer Street, Boni Avenue, Robinson Cybergate, Mandaluyong",
        ),
        GateGuideEntity(
            stationId = "MRT3-GUA",
            lineCode = "MRT-3",
            stationName = "Guadalupe",
            stationCode = "GUA",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "Guadalupe Commercial Complex / BGC Jeepney Terminal (East)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "Guadalupe Nuevo / Rockwell Access (West)",
            concourseNote = "Shared concourse level. East stairs lead straight to BGC & Pateros jeepney bays.",
            landmarks = "Guadalupe Commercial Complex, BGC Jeepneys, Rockwell, Pasig Ferry Guadalupe",
        ),
        GateGuideEntity(
            stationId = "MRT3-BUE",
            lineCode = "MRT-3",
            stationName = "Buendia",
            stationCode = "BUE",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "EDSA East Side (Forbes Park / Kalayaan Flyover)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "Gil Puyat Ave West Side (CyberOne / Makati CBD jeepneys)",
            concourseNote = "Underground/depressed station with shared street-level concourse.",
            landmarks = "Gil Puyat Makati, Bel-Air, Rockwell, Makati CBD, Kalayaan",
        ),
        GateGuideEntity(
            stationId = "MRT3-AYA",
            lineCode = "MRT-3",
            stationName = "Ayala",
            stationCode = "AYA",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "One Ayala Terminal Direct Link (East / BGC Bus)",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "SM Makati / Glorietta Direct Walkway (West)",
            concourseNote = "Shared concourse directly connected to One Ayala, SM Makati, and Ayala Center.",
            landmarks = "One Ayala, SM Makati, Glorietta, Greenbelt, BGC Bus Terminal, Ayala Avenue",
        ),
        GateGuideEntity(
            stationId = "MRT3-MAG",
            lineCode = "MRT-3",
            stationName = "Magallanes",
            stationCode = "MAG",
            boundALabel = "To North Ave (Northbound)",
            boundAEntrance = "Southgate Mall Direct Link / Chino Roces Ave",
            boundBLabel = "To Taft Ave (Southbound)",
            boundBEntrance = "San Lorenzo Place / SLEX Mantrade Side",
            concourseNote = "Direct link into Alphaland Southgate Mall and San Lorenzo Place.",
            landmarks = "Southgate Mall, San Lorenzo Place, Chino Roces, Magallanes Village, PNR EDSA",
        ),
        GateGuideEntity(
            stationId = "MRT3-TAF",
            lineCode = "MRT-3",
            stationName = "Taft Avenue",
            stationCode = "TAF",
            boundALabel = "To North Ave (Northbound Boarding)",
            boundAEntrance = "EDSA Rotonda / Sogo Side & Metropoint Mall Bridge",
            boundBLabel = "Arrival / Transfer to LRT-1 EDSA",
            boundBEntrance = "Metropoint Mall Covered Footbridge to LRT-1 EDSA",
            concourseNote = "Southern terminus. Follow Metropoint Mall overhead bridge for LRT-1 EDSA transfer.",
            landmarks = "LRT-1 EDSA Transfer, Metropoint Mall, Pasay Rotonda, MOA Jeepneys, NAIA Bus",
            isTransferHub = true,
        ),
    )

    val interchangeGuides: List<InterchangeGuide> = listOf(
        InterchangeGuide(
            id = "TRANSFER-DJO-REC",
            title = "LRT-1 Doroteo Jose ↔ LRT-2 Recto",
            linesLabel = "LRT-1 ↔ LRT-2",
            walkingTime = "4-6 min walk",
            stationIds = listOf("LRT1-DJO", "LRT2-REC"),
            steps = listOf(
                "Tap out at LRT-1 Doroteo Jose (or LRT-2 Recto) turnstiles. Separate fares apply.",
                "Follow overhead 'To LRT-2 Recto' / 'To LRT-1 Doroteo Jose' signs onto the covered elevated footbridge.",
                "Walk straight along the covered walkway above Rizal Ave and Recto Ave (stay inside; no need to cross street traffic).",
                "Enter the destination concourse, pass bag check, and tap in at the turnstiles.",
                "Fallback (when footbridge closes late): exit to Rizal Ave / Recto Ave corner via Odeon Mall side and walk 150m to Isetann Recto entrance.",
            ),
            note = "Covered footbridge is open during regular operating hours. Beep card works on both lines.",
        ),
        InterchangeGuide(
            id = "TRANSFER-CUBAO",
            title = "MRT-3 Araneta Center-Cubao ↔ LRT-2 Cubao",
            linesLabel = "MRT-3 ↔ LRT-2",
            walkingTime = "6-8 min walk",
            stationIds = listOf("MRT3-CUB", "LRT2-CUB"),
            steps = listOf(
                "From MRT-3 Cubao: tap out and exit directly into Farmers Plaza Level 2.",
                "Walk straight through Farmers Plaza toward the covered bridge linking to Smart Araneta Coliseum / Gateway Mall.",
                "Continue inside Gateway Mall Level 2/3 following overhead 'LRT-2' directional signs.",
                "Enter the LRT-2 Araneta Center-Cubao concourse directly from Gateway Mall Level 3.",
                "Early morning (before 10:00 AM mall opening): use the Aurora Blvd street-level sidewalk outside Farmers Plaza and Gateway.",
            ),
            note = "Air-conditioned indoor route during mall hours (10:00 AM - 9:00 PM). Separate fares apply.",
        ),
        InterchangeGuide(
            id = "TRANSFER-EDS-TAF",
            title = "LRT-1 EDSA ↔ MRT-3 Taft Avenue",
            linesLabel = "LRT-1 ↔ MRT-3",
            walkingTime = "3-5 min walk",
            stationIds = listOf("LRT1-EDS", "MRT3-TAF"),
            steps = listOf(
                "Tap out at LRT-1 EDSA (or MRT-3 Taft Avenue) turnstiles.",
                "Take the Metropoint Mall connecting overhead footbridge directly linked to both concourses.",
                "Keep right along the covered corridor above Pasay Rotonda (Taft Ave / EDSA intersection).",
                "Pass security inspection at the opposite concourse and tap in for the next line.",
            ),
            note = "Heavy rush-hour foot traffic (7:00-9:00 AM, 5:00-8:00 PM). Keep Beep card ready before reaching turnstiles.",
        ),
    )
}
