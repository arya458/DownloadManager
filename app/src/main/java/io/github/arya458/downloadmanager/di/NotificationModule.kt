package io.github.arya458.downloadmanager.di

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ServiceComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.arya458.downloadmanager.R

@Module
@InstallIn(ServiceComponent::class)
object NotificationModule {

    @Provides
    fun provideNotificationManager(@ApplicationContext context: Context): NotificationManager {
        return context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }

    @Provides
    fun provideNotificationBuilder(@ApplicationContext context: Context): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, "download_channel")
            .setContentTitle("Downloading")
            .setOnlyAlertOnce(true)
            .setSmallIcon(R.drawable.ic_download)
            .setOngoing(true)
    }
}