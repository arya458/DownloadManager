package io.github.arya458.downloadmanager.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.arya458.downloadmanager.domain.model.Download
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: Download): Long

    @Update
    suspend fun update(download: Download)

    @Query("SELECT * FROM downloads")
    fun getAllDownloads(): Flow<List<Download>>

    @Query("SELECT * FROM downloads WHERE id = :id")
    suspend fun getDownload(id: Long): Download?

    @Query("SELECT * FROM downloads WHERE id = :id")
    fun getDownloadFlow(id: Long): Flow<Download?>

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun delete(id: Long)
}