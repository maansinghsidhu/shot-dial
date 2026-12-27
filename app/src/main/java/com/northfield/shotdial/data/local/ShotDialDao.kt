package com.northfield.shotdial.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ShotDialDao {

    @Query("SELECT * FROM coffee_beans ORDER BY isActive DESC, isArchived ASC, updatedAtMillis DESC")
    fun observeBeans(): Flow<List<CoffeeBeanEntity>>

    @Query("SELECT * FROM coffee_beans")
    suspend fun getAllBeans(): List<CoffeeBeanEntity>

    @Query("SELECT COUNT(*) FROM coffee_beans")
    suspend fun countBeans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBean(bean: CoffeeBeanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBeans(beans: List<CoffeeBeanEntity>)

    @Query("UPDATE coffee_beans SET isActive = (id = :beanId)")
    suspend fun setActiveBean(beanId: String)

    @Query("DELETE FROM coffee_beans WHERE id = :beanId")
    suspend fun deleteBean(beanId: String)

    @Query("SELECT * FROM grinder_profiles ORDER BY isActive DESC, name ASC")
    fun observeGrinders(): Flow<List<GrinderProfileEntity>>

    @Query("SELECT * FROM grinder_profiles")
    suspend fun getAllGrinders(): List<GrinderProfileEntity>

    @Query("SELECT COUNT(*) FROM grinder_profiles")
    suspend fun countGrinders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrinder(grinder: GrinderProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrinders(grinders: List<GrinderProfileEntity>)

    @Query("UPDATE grinder_profiles SET isActive = (id = :grinderId)")
    suspend fun setActiveGrinder(grinderId: String)

    @Query("UPDATE grinder_profiles SET currentClick = :click, updatedAtMillis = :updatedAtMillis WHERE id = :grinderId")
    suspend fun updateGrinderClick(grinderId: String, click: Float, updatedAtMillis: Long)

    @Query("SELECT * FROM shot_logs ORDER BY timestampMillis DESC")
    fun observeShots(): Flow<List<ShotLogEntity>>

    @Query("SELECT * FROM shot_logs ORDER BY timestampMillis DESC")
    suspend fun getAllShots(): List<ShotLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShot(shot: ShotLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShots(shots: List<ShotLogEntity>)

    @Query("DELETE FROM shot_logs WHERE id = :shotId")
    suspend fun deleteShot(shotId: String)

    @Transaction
    suspend fun replaceBackupData(
        beans: List<CoffeeBeanEntity>,
        grinders: List<GrinderProfileEntity>,
        shots: List<ShotLogEntity>,
    ) {
        if (beans.isNotEmpty()) upsertBeans(beans)
        if (grinders.isNotEmpty()) upsertGrinders(grinders)
        if (shots.isNotEmpty()) upsertShots(shots)
    }
}
