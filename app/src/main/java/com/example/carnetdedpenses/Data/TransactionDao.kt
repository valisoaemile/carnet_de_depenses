package com.example.carnetdedpenses.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions ORDER BY dateTimestamp DESC LIMIT 20")
    fun getLast20Transactions(): Flow<List<TransactionEntity>>

    @Query("SELECT COALESCE(SUM(montant), 0) FROM transactions WHERE type = 'ENTREE'")
    fun getTotalEntrees(): Flow<Long>

    @Query("SELECT COALESCE(SUM(montant), 0) FROM transactions WHERE type = 'DEPENSE'")
    fun getTotalDepenses(): Flow<Long>
}