package com.madrasti.staffregister

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Staff::class], version = 1, exportSchema = false)
abstract class StaffDatabase : RoomDatabase() {
    abstract fun staffDao(): StaffDao
    companion object {
        @Volatile private var INSTANCE: StaffDatabase? = null
        fun get(context: Context): StaffDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext,
                StaffDatabase::class.java, "staff_register.db").build().also { INSTANCE = it }
        }
    }
}
