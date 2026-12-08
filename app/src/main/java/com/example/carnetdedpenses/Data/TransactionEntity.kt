package com.example.carnetdedpenses.Data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val type: String,
    val montant: Long,
    val libelle: String,
    val dateTimestamp: Long
)