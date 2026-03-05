package com.ca3.viperstreamnotifier

import android.os.Bundle
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.google.gson.Gson

@Database(entities = [NotificationItem::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications")
    fun getAll(): List<NotificationItem>

    @Query("SELECT * FROM notifications WHERE uid IN (:notificationIds)")
    fun loadAllByIds(notificationIds: IntArray): List<NotificationItem>

    @Insert
    fun insertAll(vararg notification: NotificationItem)
}

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "sbn_id") val sbnId: Int?,
    @ColumnInfo(name = "package_name") val packageName: String,
    @ColumnInfo(name = "tag") val tag: String,
    @ColumnInfo(name = "extras") val extras: String
)

fun bundleToJson(bundle: Bundle?): String {
    if (bundle == null) return "{}"
    val map = mutableMapOf<String, Any?>()
    for (key in bundle.keySet()) {
        val value = bundle.get(key)
        map[key] = value?.let {
            if (it is Bundle) bundleToJson(it) else it
        }
    }
    return Gson().toJson(map)
}