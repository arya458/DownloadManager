package io.github.arya458.downloadmanager.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.github.arya458.downloadmanager.domain.model.Download

@Database(entities = [Download::class], version = 2, exportSchema = false)
@TypeConverters(ListConverter::class)
abstract class DownloadDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
}