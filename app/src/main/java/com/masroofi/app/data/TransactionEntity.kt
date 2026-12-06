package com.masroofi.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amountHalalas: Long,
    /** Either "income" or "expense". */
    val type: String,
    val category: String,
    val createdAt: Long = System.currentTimeMillis()
)
