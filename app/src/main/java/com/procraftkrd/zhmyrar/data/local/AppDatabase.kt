package com.procraftkrd.zhmyrar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.data.model.SavedReceipt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [MaterialItem::class, InvoiceItem::class, SavedReceipt::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun materialDao(): MaterialDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun savedReceiptDao(): SavedReceiptDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zhmyrar_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialMaterials(database.materialDao())
                    }
                }
            }

            suspend fun populateInitialMaterials(dao: MaterialDao) {
                if (dao.getCount() == 0) {
                    dao.insertAll(DefaultMaterials.list)
                }
            }
        }
    }
}
