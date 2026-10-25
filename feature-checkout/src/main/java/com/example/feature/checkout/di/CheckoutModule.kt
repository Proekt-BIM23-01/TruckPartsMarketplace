package com.example.feature.checkout.di

import com.example.feature.checkout.data.FakeCheckoutRepository
import com.example.feature.checkout.data.SupabaseCheckoutRepository
import com.example.feature.checkout.domain.CheckoutRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt-модуль: говорит, какую реализацию использовать для интерфейса CheckoutRepository.
 *
 * Сейчас мы биндим FakeCheckoutRepository.
 * Когда появится реальный API — просто поменяем эту строку на CheckoutRepositoryImpl,
 * и весь модуль начнёт работать с настоящим сервером. Ничего больше менять не нужно.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class CheckoutModule {

    @Binds
    @Singleton
    abstract fun bindCheckoutRepository(
        impl: SupabaseCheckoutRepository
    ): CheckoutRepository
}