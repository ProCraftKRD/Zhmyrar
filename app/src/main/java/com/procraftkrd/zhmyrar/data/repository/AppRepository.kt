package com.procraftkrd.zhmyrar.data.repository

import com.procraftkrd.zhmyrar.data.local.InvoiceDao
import com.procraftkrd.zhmyrar.data.local.MaterialDao
import com.procraftkrd.zhmyrar.data.local.PreferencesManager
import com.procraftkrd.zhmyrar.data.local.SavedReceiptDao
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.data.model.SavedReceipt
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val materialDao: MaterialDao,
    private val invoiceDao: InvoiceDao,
    private val savedReceiptDao: SavedReceiptDao,
    val preferencesManager: PreferencesManager
) {
    // Materials
    val materialsFlow: Flow<List<MaterialItem>> = materialDao.getAllMaterialsFlow()

    suspend fun insertMaterial(material: MaterialItem) = materialDao.insertMaterial(material)
    suspend fun updateMaterial(material: MaterialItem) = materialDao.updateMaterial(material)
    suspend fun deleteMaterial(material: MaterialItem) = materialDao.deleteMaterial(material)
    suspend fun deleteMaterialById(id: String) = materialDao.deleteMaterialById(id)
    suspend fun updateOrder(orderedList: List<MaterialItem>) = materialDao.updateOrder(orderedList)

    // Invoice / Cart
    val invoiceItemsFlow: Flow<List<InvoiceItem>> = invoiceDao.getAllInvoiceItemsFlow()

    suspend fun insertInvoiceItem(item: InvoiceItem) = invoiceDao.insertInvoiceItem(item)
    suspend fun updateInvoiceItem(item: InvoiceItem) = invoiceDao.updateInvoiceItem(item)
    suspend fun deleteInvoiceItem(item: InvoiceItem) = invoiceDao.deleteInvoiceItem(item)
    suspend fun deleteInvoiceItemById(id: String) = invoiceDao.deleteInvoiceItemById(id)
    suspend fun clearCart() = invoiceDao.clearAll()

    // History / Saved Receipts
    val allReceiptsFlow: Flow<List<SavedReceipt>> = savedReceiptDao.getAllReceipts()

    suspend fun insertReceipt(receipt: SavedReceipt) = savedReceiptDao.insert(receipt)
    suspend fun deleteReceipt(receipt: SavedReceipt) = savedReceiptDao.delete(receipt)
    suspend fun deleteReceiptById(id: String) = savedReceiptDao.deleteById(id)
    suspend fun clearAllReceipts() = savedReceiptDao.clearAll()

    suspend fun getNextReceiptNumber(): Long {
        val maxNum = savedReceiptDao.getMaxReceiptNumber() ?: 1000L
        return maxNum + 1
    }
}
