package com.trencheck.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Locale

@Entity(
    tableName = "stations",
    indices = [Index(value = ["line_code", "sequence"])],
)
data class StationEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "code")
    val code: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "line_code")
    val lineCode: String, // "LRT-1", "LRT-2", "MRT-3"
    @ColumnInfo(name = "sequence")
    val sequence: Int,
    @ColumnInfo(name = "latitude")
    val latitude: Double,
    @ColumnInfo(name = "longitude")
    val longitude: Double,
    @ColumnInfo(name = "transfer_station_id")
    val transferStationId: String? = null,
    @ColumnInfo(name = "transfer_note")
    val transferNote: String? = null,
    @ColumnInfo(name = "segment_note")
    val segmentNote: String? = null,
)

@Entity(
    tableName = "fare_matrix",
    primaryKeys = ["line_code", "origin_station_id", "destination_station_id"],
    indices = [
        Index(value = ["origin_station_id", "destination_station_id"]),
        Index(value = ["line_code", "origin_station_id"]),
    ],
)
data class FareMatrixEntity(
    @ColumnInfo(name = "line_code")
    val lineCode: String,
    @ColumnInfo(name = "origin_station_id")
    val originStationId: String,
    @ColumnInfo(name = "destination_station_id")
    val destinationStationId: String,
    @ColumnInfo(name = "stored_value_centavos")
    val storedValueCentavos: Long,
    @ColumnInfo(name = "sjt_centavos")
    val sjtCentavos: Long,
)

@Entity(
    tableName = "gate_guides",
    indices = [Index(value = ["line_code"])],
)
data class GateGuideEntity(
    @PrimaryKey
    @ColumnInfo(name = "station_id")
    val stationId: String,
    @ColumnInfo(name = "line_code")
    val lineCode: String,
    @ColumnInfo(name = "station_name")
    val stationName: String,
    @ColumnInfo(name = "station_code")
    val stationCode: String,
    @ColumnInfo(name = "bound_a_label")
    val boundALabel: String,
    @ColumnInfo(name = "bound_a_entrance")
    val boundAEntrance: String,
    @ColumnInfo(name = "bound_b_label")
    val boundBLabel: String,
    @ColumnInfo(name = "bound_b_entrance")
    val boundBEntrance: String,
    @ColumnInfo(name = "concourse_note")
    val concourseNote: String,
    @ColumnInfo(name = "landmarks")
    val landmarks: String,
    @ColumnInfo(name = "is_transfer_hub")
    val isTransferHub: Boolean = false,
)

@Entity(tableName = "beep_cards")
data class BeepCardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "label")
    val label: String,
    @ColumnInfo(name = "balance_centavos")
    val balanceCentavos: Long,
    @ColumnInfo(name = "low_balance_threshold_centavos")
    val lowBalanceThresholdCentavos: Long = DEFAULT_LOW_BALANCE_THRESHOLD_CENTAVOS,
    @ColumnInfo(name = "last_four_digits")
    val lastFourDigits: String? = null,
    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    val balancePesos: Double
        get() = balanceCentavos / 100.0

    val isLowBalance: Boolean
        get() = balanceCentavos <= lowBalanceThresholdCentavos

    fun formattedBalance(): String = formatPesoFromCentavos(balanceCentavos)

    companion object {
        const val DEFAULT_LOW_BALANCE_THRESHOLD_CENTAVOS: Long = 2_000L // ₱20.00
        const val MAX_BALANCE_CENTAVOS: Long = 1_000_000L // ₱10,000.00 Beep card cap

        fun formatPesoFromCentavos(centavos: Long): String {
            val pesos = centavos / 100.0
            return String.format(Locale.US, "₱%.2f", pesos)
        }
    }
}

@Entity(
    tableName = "trip_logs",
    indices = [Index(value = ["logged_at_epoch_millis"])],
)
data class TripLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "origin_station_id")
    val originStationId: String,
    @ColumnInfo(name = "origin_station_name")
    val originStationName: String,
    @ColumnInfo(name = "destination_station_id")
    val destinationStationId: String,
    @ColumnInfo(name = "destination_station_name")
    val destinationStationName: String,
    @ColumnInfo(name = "line_summary")
    val lineSummary: String,
    @ColumnInfo(name = "ticket_mode")
    val ticketMode: String, // "BEEP_CARD" or "SJT"
    @ColumnInfo(name = "commuter_type")
    val commuterType: String, // "REGULAR" or "DISCOUNTED"
    @ColumnInfo(name = "fare_centavos")
    val fareCentavos: Long,
    @ColumnInfo(name = "beep_card_id")
    val beepCardId: Long? = null,
    @ColumnInfo(name = "beep_card_label")
    val beepCardLabel: String? = null,
    @ColumnInfo(name = "logged_at_epoch_millis")
    val loggedAtEpochMillis: Long = System.currentTimeMillis(),
)
