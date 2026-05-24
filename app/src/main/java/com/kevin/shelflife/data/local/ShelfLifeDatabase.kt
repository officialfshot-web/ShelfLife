package com.kevin.shelflife.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kevin.shelflife.data.model.PantryItem
import com.kevin.shelflife.data.model.ShoppingListItem
import com.kevin.shelflife.data.model.WasteLog

@Database(
    entities = [PantryItem::class, ShoppingListItem::class, WasteLog::class],
    version = 1,
    exportSchema = false
)
abstract class ShelfLifeDatabase : RoomDatabase() {

    abstract fun pantryItemDao(): PantryItemDao
    abstract fun shoppingListDao(): ShoppingListDao
    abstract fun wasteLogDao(): WasteLogDao

    companion object {
        @Volatile
        private var INSTANCE: ShelfLifeDatabase? = null

        fun getDatabase(context: Context): ShelfLifeDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    ShelfLifeDatabase::class.java,
                    "shelflife_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
