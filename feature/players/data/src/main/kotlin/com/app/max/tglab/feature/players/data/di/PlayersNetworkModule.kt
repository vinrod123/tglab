package com.app.max.tglab.feature.players.data.di

import com.app.max.tglab.feature.players.data.PlayersApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlayersNetworkModule {
    @Provides
    @Singleton
    fun providePlayersApi(retrofit: Retrofit): PlayersApi = retrofit.create(PlayersApi::class.java)
}
