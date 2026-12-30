package com.procraftkrd.zhmyrar.data.local

import androidx.room.*
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MaterialDao {
    @Query("SELECT * FROM materials ORDER BY sortOrder ASC, id ASC")
    fun getAllMaterialsFlow(): Flow<List<MaterialItem>>

    @Query("SELECT * FROM materials ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllMaterials(): List<MaterialItem>

    @Query("SELECT * FROM materials WHERE id = :id LIMIT 1")
    suspend fun getMaterialById(id: String): MaterialItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterial(material: MaterialItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(materials: List<MaterialItem>)

    @Update
    suspend fun updateMaterial(material: MaterialItem)

    @Delete
    suspend fun deleteMaterial(material: MaterialItem)

    @Query("DELETE FROM materials WHERE id = :id")
    suspend fun deleteMaterialById(id: String)

    @Query("SELECT COUNT(*) FROM materials")
    suspend fun getCount(): Int

    @Transaction
    suspend fun updateOrder(orderedList: List<MaterialItem>) {
        orderedList.forEachIndexed { index, item ->
            insertMaterial(item.copy(sortOrder = index))
        }
    }
}
