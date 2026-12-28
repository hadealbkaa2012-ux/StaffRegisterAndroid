package com.madrasti.staffregister

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff ORDER BY fullName COLLATE NOCASE")
    fun observeAll(): Flow<List<Staff>>

    @Query("SELECT * FROM staff WHERE fullName LIKE '%' || :q || '%' OR jobNumber LIKE '%' || :q || '%' OR specialization LIKE '%' || :q || '%' ORDER BY fullName")
    fun search(q: String): Flow<List<Staff>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(staff: Staff): Long

    @Update
    suspend fun update(staff: Staff)

    @Delete
    suspend fun delete(staff: Staff)
}
