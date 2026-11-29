package app.klangyu.core.database.di

import android.content.Context
import androidx.room.Room
import app.klangyu.core.database.KlangyuDatabase
import app.klangyu.core.database.dao.AlbumDao
import app.klangyu.core.database.dao.ArtistDao
import app.klangyu.core.database.dao.PlaylistDao
import app.klangyu.core.database.dao.TrackDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KlangyuDatabase =
        Room.databaseBuilder(context, KlangyuDatabase::class.java, "klangyu.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideTrackDao(db: KlangyuDatabase): TrackDao = db.trackDao()
    @Provides fun provideAlbumDao(db: KlangyuDatabase): AlbumDao = db.albumDao()
    @Provides fun provideArtistDao(db: KlangyuDatabase): ArtistDao = db.artistDao()
    @Provides fun providePlaylistDao(db: KlangyuDatabase): PlaylistDao = db.playlistDao()
}
