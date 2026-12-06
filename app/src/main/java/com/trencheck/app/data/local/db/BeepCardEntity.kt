package com.trencheck.app.data.local.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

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
