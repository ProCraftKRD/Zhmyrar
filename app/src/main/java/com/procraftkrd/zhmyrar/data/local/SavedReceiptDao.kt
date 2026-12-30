package com.procraftkrd.zhmyrar.data.local

import androidx.room.*
import com.procraftkrd.zhmyrar.data.model.SavedReceipt
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedReceiptDao {
    @Query("SELECT * FROM saved_receipts ORDER BY timestamp DESC")
    fun getAllReceipts(): Flow<List<SavedReceipt>>

    @Query("SELECT * FROM saved_receipts WHERE id = :id LIMIT 1")
    suspend fun getReceiptById(id: String): SavedReceipt?

    @Query("SELECT MAX(receiptNumber) FROM saved_receipts")
    suspend fun getMaxReceiptNumber(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(receipt: SavedReceipt)

    @Delete
    suspend fun delete(receipt: SavedReceipt)

    @Query("DELETE FROM saved_receipts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM saved_receipts")
    suspend fun clearAll()
}
