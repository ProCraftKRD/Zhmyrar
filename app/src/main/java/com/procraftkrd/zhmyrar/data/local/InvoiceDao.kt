package com.procraftkrd.zhmyrar.data.local

import androidx.room.*
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoice_items ORDER BY timestamp ASC")
    fun getAllInvoiceItemsFlow(): Flow<List<InvoiceItem>>

    @Query("SELECT * FROM invoice_items ORDER BY timestamp ASC")
    suspend fun getAllInvoiceItems(): List<InvoiceItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItem(item: InvoiceItem)

    @Update
    suspend fun updateInvoiceItem(item: InvoiceItem)

    @Delete
    suspend fun deleteInvoiceItem(item: InvoiceItem)

    @Query("DELETE FROM invoice_items WHERE id = :id")
    suspend fun deleteInvoiceItemById(id: String)

    @Query("DELETE FROM invoice_items")
    suspend fun clearAll()
}
