package com.trencheck.app.data.repository

import com.trencheck.app.data.local.FareMatrixEntity
import com.trencheck.app.data.local.GateGuideEntity
import com.trencheck.app.data.local.InterchangeGuide
import com.trencheck.app.data.local.StationEntity
import com.trencheck.app.data.local.TransitOfflineSeedData
import com.trencheck.app.data.local.TrenCheckDatabase
import com.trencheck.app.data.local.TripLogEntity
import com.trencheck.app.data.model.CommuterType
import com.trencheck.app.data.model.TicketMode
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlinx.coroutines.flow.Flow

data class ResolvedTripFare(
    val origin: StationEntity,
    val destination: StationEntity,
    val ticketMode: TicketMode,
    val commuterType: CommuterType,
    val baseFareCentavos: Long,
    val finalFareCentavos: Long,
    val stopCount: Int,
    val lineSummary: String,
    val transferNotes: List<String>,
    val alertTriggerStation: StationEntity?,
)

interface TransitRepository {
    suspend fun ensureSeeded()

    fun observeAllStations(): Flow<List<StationEntity>>

    fun observeStationsByLine(lineCode: String): Flow<List<StationEntity>>

    fun observeFaresFromOrigin(lineCode: String, originStationId: String): Flow<List<FareMatrixEntity>>

    fun observeAllFares(): Flow<List<FareMatrixEntity>>

    fun observeAllGateGuides(): Flow<List<GateGuideEntity>>

    fun observeRecentTrips(limit: Int = 50): Flow<List<TripLogEntity>>

    fun getInterchangeGuides(): List<InterchangeGuide>

    suspend fun getAllStations(): List<StationEntity>

    suspend fun resolveFare(
        originStationId: String,
        destinationStationId: String,
        ticketMode: TicketMode,
        commuterType: CommuterType,
    ): ResolvedTripFare?

    suspend fun logTrip(trip: TripLogEntity): Long

    suspend fun deleteTripById(tripId: Long)

    suspend fun clearAllTrips()
}

object FareCalculator {
    fun applyDiscount(baseCentavos: Long, commuterType: CommuterType): Long {
        return (baseCentavos * commuterType.discountMultiplier).roundToLong()
    }

    fun selectBaseCentavos(entry: FareMatrixEntity, ticketMode: TicketMode): Long {
        return when (ticketMode) {
            TicketMode.BEEP_CARD -> entry.storedValueCentavos
            TicketMode.SJT -> entry.sjtCentavos
        }
    }

    /**
     * Resolves the station 1 stop prior to [destination] on the destination's rail line
     * approaching from [origin] (or from the final transfer station if cross-line).
     */
    fun resolveAlertTriggerStation(
        approachStation: StationEntity,
        destination: StationEntity,
        sameLineStations: List<StationEntity>,
    ): StationEntity? {
        if (approachStation.id == destination.id) return null
        val ordered = sameLineStations.sortedBy { it.sequence }
        val approachIdx = ordered.indexOfFirst { it.id == approachStation.id }
        val destIdx = ordered.indexOfFirst { it.id == destination.id }
        if (approachIdx == -1 || destIdx == -1) return null

        val delta = destIdx - approachIdx
        if (abs(delta) <= 1) {
            // 1 stop away: trigger as train approaches destination directly
            return destination
        }
        val triggerIdx = if (delta > 0) destIdx - 1 else destIdx + 1
        return ordered.getOrNull(triggerIdx)
    }

    /**
     * Synchronous pure in-memory fare resolution (< 1ms) for instant UI updates on station
     * selection, swap, commuter-type toggle, or ticket-mode switch (Doherty Threshold).
     */
    fun resolveFareInMemory(
        stationsById: Map<String, StationEntity>,
        stationsByLine: Map<String, List<StationEntity>>,
        faresByPair: Map<Pair<String, String>, FareMatrixEntity>,
        originStationId: String,
        destinationStationId: String,
        ticketMode: TicketMode,
        commuterType: CommuterType,
    ): ResolvedTripFare? {
        val origin = stationsById[originStationId] ?: return null
        val destination = stationsById[destinationStationId] ?: return null

        if (origin.id == destination.id) {
            val sameFare = faresByPair[origin.id to destination.id] ?: return null
            val base = selectBaseCentavos(sameFare, ticketMode)
            return ResolvedTripFare(
                origin = origin,
                destination = destination,
                ticketMode = ticketMode,
                commuterType = commuterType,
                baseFareCentavos = base,
                finalFareCentavos = applyDiscount(base, commuterType),
                stopCount = 0,
                lineSummary = origin.lineCode,
                transferNotes = emptyList(),
                alertTriggerStation = null,
            )
        }

        if (origin.lineCode == destination.lineCode) {
            val fareEntry = faresByPair[origin.id to destination.id] ?: return null
            val base = selectBaseCentavos(fareEntry, ticketMode)
            val lineStations = stationsByLine[origin.lineCode].orEmpty()
            return ResolvedTripFare(
                origin = origin,
                destination = destination,
                ticketMode = ticketMode,
                commuterType = commuterType,
                baseFareCentavos = base,
                finalFareCentavos = applyDiscount(base, commuterType),
                stopCount = abs(destination.sequence - origin.sequence),
                lineSummary = origin.lineCode,
                transferNotes = emptyList(),
                alertTriggerStation = resolveAlertTriggerStation(
                    approachStation = origin,
                    destination = destination,
                    sameLineStations = lineStations,
                ),
            )
        }

        val transferHubPair: Pair<String, String> = when (origin.lineCode to destination.lineCode) {
            "LRT-1" to "LRT-2" -> "LRT1-DJO" to "LRT2-REC"
            "LRT-2" to "LRT-1" -> "LRT2-REC" to "LRT1-DJO"
            "LRT-1" to "MRT-3" -> "LRT1-EDS" to "MRT3-TAF"
            "MRT-3" to "LRT-1" -> "MRT3-TAF" to "LRT1-EDS"
            "LRT-2" to "MRT-3" -> "LRT2-CUB" to "MRT3-CUB"
            "MRT-3" to "LRT-2" -> "MRT3-CUB" to "LRT2-CUB"
            else -> return null
        }

        val exitTransfer = stationsById[transferHubPair.first] ?: return null
        val entryTransfer = stationsById[transferHubPair.second] ?: return null

        val leg1Base = if (origin.id == exitTransfer.id) {
            0L
        } else {
            val leg1Entry = faresByPair[origin.id to exitTransfer.id] ?: return null
            selectBaseCentavos(leg1Entry, ticketMode)
        }
        val leg2Base = if (entryTransfer.id == destination.id) {
            0L
        } else {
            val leg2Entry = faresByPair[entryTransfer.id to destination.id] ?: return null
            selectBaseCentavos(leg2Entry, ticketMode)
        }

        val leg1Final = applyDiscount(leg1Base, commuterType)
        val leg2Final = applyDiscount(leg2Base, commuterType)
        val totalBase = leg1Base + leg2Base
        val totalFinal = leg1Final + leg2Final

        val leg1Stops = abs(exitTransfer.sequence - origin.sequence)
        val leg2Stops = abs(destination.sequence - entryTransfer.sequence)
        val destLineStations = stationsByLine[destination.lineCode].orEmpty()

        return ResolvedTripFare(
            origin = origin,
            destination = destination,
            ticketMode = ticketMode,
            commuterType = commuterType,
            baseFareCentavos = totalBase,
            finalFareCentavos = totalFinal,
            stopCount = leg1Stops + leg2Stops,
            lineSummary = "${origin.lineCode} → ${destination.lineCode}",
            transferNotes = listOf(
                "Transfer: ${exitTransfer.lineCode} ${exitTransfer.name} ↔ ${entryTransfer.lineCode} ${entryTransfer.name}",
            ),
            alertTriggerStation = resolveAlertTriggerStation(
                approachStation = entryTransfer,
                destination = destination,
                sameLineStations = destLineStations,
            ) ?: destination,
        )
    }
}

class DefaultTransitRepository(
    private val database: TrenCheckDatabase,
) : TransitRepository {

    private val stationDao = database.stationDao()
    private val fareMatrixDao = database.fareMatrixDao()
    private val gateGuideDao = database.gateGuideDao()
    private val tripLogDao = database.tripLogDao()

    override suspend fun ensureSeeded() {
        database.ensureSeeded()
    }

    override fun observeAllStations(): Flow<List<StationEntity>> = stationDao.observeAllStations()

    override fun observeStationsByLine(lineCode: String): Flow<List<StationEntity>> =
        stationDao.observeStationsByLine(lineCode)

    override fun observeFaresFromOrigin(
        lineCode: String,
        originStationId: String,
    ): Flow<List<FareMatrixEntity>> = fareMatrixDao.observeFaresFromOrigin(lineCode, originStationId)

    override fun observeAllFares(): Flow<List<FareMatrixEntity>> = fareMatrixDao.observeAllFares()

    override fun observeAllGateGuides(): Flow<List<GateGuideEntity>> =
        gateGuideDao.observeAllGateGuides()

    override fun observeRecentTrips(limit: Int): Flow<List<TripLogEntity>> =
        tripLogDao.observeRecentTrips(limit)

    override fun getInterchangeGuides(): List<InterchangeGuide> =
        TransitOfflineSeedData.interchangeGuides

    override suspend fun getAllStations(): List<StationEntity> {
        ensureSeeded()
        return stationDao.getAllStations()
    }

    override suspend fun resolveFare(
        originStationId: String,
        destinationStationId: String,
        ticketMode: TicketMode,
        commuterType: CommuterType,
    ): ResolvedTripFare? {
        ensureSeeded()
        val allStations = stationDao.getAllStations()
        val byId = allStations.associateBy { it.id }
        val origin = byId[originStationId] ?: return null
        val destination = byId[destinationStationId] ?: return null

        if (origin.id == destination.id) {
            val sameFare = fareMatrixDao.getFare(origin.id, destination.id) ?: return null
            val base = FareCalculator.selectBaseCentavos(sameFare, ticketMode)
            return ResolvedTripFare(
                origin = origin,
                destination = destination,
                ticketMode = ticketMode,
                commuterType = commuterType,
                baseFareCentavos = base,
                finalFareCentavos = FareCalculator.applyDiscount(base, commuterType),
                stopCount = 0,
                lineSummary = origin.lineCode,
                transferNotes = emptyList(),
                alertTriggerStation = null,
            )
        }

        // Case 1: Same rail line
        if (origin.lineCode == destination.lineCode) {
            val fareEntry = fareMatrixDao.getFare(origin.id, destination.id) ?: return null
            val base = FareCalculator.selectBaseCentavos(fareEntry, ticketMode)
            val lineStations = allStations.filter { it.lineCode == origin.lineCode }
            return ResolvedTripFare(
                origin = origin,
                destination = destination,
                ticketMode = ticketMode,
                commuterType = commuterType,
                baseFareCentavos = base,
                finalFareCentavos = FareCalculator.applyDiscount(base, commuterType),
                stopCount = abs(destination.sequence - origin.sequence),
                lineSummary = origin.lineCode,
                transferNotes = emptyList(),
                alertTriggerStation = FareCalculator.resolveAlertTriggerStation(
                    approachStation = origin,
                    destination = destination,
                    sameLineStations = lineStations,
                ),
            )
        }

        // Case 2: Cross-line transfer via Metro Manila interchanges
        val transferHubPair: Pair<String, String> = when (origin.lineCode to destination.lineCode) {
            "LRT-1" to "LRT-2" -> "LRT1-DJO" to "LRT2-REC"
            "LRT-2" to "LRT-1" -> "LRT2-REC" to "LRT1-DJO"
            "LRT-1" to "MRT-3" -> "LRT1-EDS" to "MRT3-TAF"
            "MRT-3" to "LRT-1" -> "MRT3-TAF" to "LRT1-EDS"
            "LRT-2" to "MRT-3" -> "LRT2-CUB" to "MRT3-CUB"
            "MRT-3" to "LRT-2" -> "MRT3-CUB" to "LRT2-CUB"
            else -> return null
        }

        val exitTransfer = byId[transferHubPair.first] ?: return null
        val entryTransfer = byId[transferHubPair.second] ?: return null

        val leg1Base = if (origin.id == exitTransfer.id) {
            0L
        } else {
            val leg1Entry = fareMatrixDao.getFare(origin.id, exitTransfer.id) ?: return null
            FareCalculator.selectBaseCentavos(leg1Entry, ticketMode)
        }
        val leg2Base = if (entryTransfer.id == destination.id) {
            0L
        } else {
            val leg2Entry = fareMatrixDao.getFare(entryTransfer.id, destination.id) ?: return null
            FareCalculator.selectBaseCentavos(leg2Entry, ticketMode)
        }

        val leg1Final = FareCalculator.applyDiscount(leg1Base, commuterType)
        val leg2Final = FareCalculator.applyDiscount(leg2Base, commuterType)
        val totalBase = leg1Base + leg2Base
        val totalFinal = leg1Final + leg2Final

        val leg1Stops = abs(exitTransfer.sequence - origin.sequence)
        val leg2Stops = abs(destination.sequence - entryTransfer.sequence)
        val destLineStations = allStations.filter { it.lineCode == destination.lineCode }

        return ResolvedTripFare(
            origin = origin,
            destination = destination,
            ticketMode = ticketMode,
            commuterType = commuterType,
            baseFareCentavos = totalBase,
            finalFareCentavos = totalFinal,
            stopCount = leg1Stops + leg2Stops,
            lineSummary = "${origin.lineCode} → ${destination.lineCode}",
            transferNotes = listOf(
                "Transfer: ${exitTransfer.lineCode} ${exitTransfer.name} ↔ ${entryTransfer.lineCode} ${entryTransfer.name}",
            ),
            alertTriggerStation = FareCalculator.resolveAlertTriggerStation(
                approachStation = entryTransfer,
                destination = destination,
                sameLineStations = destLineStations,
            ) ?: destination,
        )
    }

    override suspend fun logTrip(trip: TripLogEntity): Long {
        return tripLogDao.insertTrip(trip)
    }

    override suspend fun deleteTripById(tripId: Long) {
        tripLogDao.deleteTripById(tripId)
    }

    override suspend fun clearAllTrips() {
        tripLogDao.deleteAllTrips()
    }
}
