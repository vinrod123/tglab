package com.app.max.tglab.feature.players.data.di

import com.app.max.tglab.feature.players.data.PlayersRepositoryImpl
import com.app.max.tglab.feature.players.domain.GetPlayersUseCase
import com.app.max.tglab.feature.players.domain.PlayersRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PlayersRepositoryModule {
    @Binds
    abstract fun bindPlayersRepository(playersRepositoryImpl: PlayersRepositoryImpl): PlayersRepository

    companion object {
        @Provides
        fun provideGetPlayersUseCase(playersRepository: PlayersRepository): GetPlayersUseCase =
            GetPlayersUseCase(playersRepository)
    }
}
