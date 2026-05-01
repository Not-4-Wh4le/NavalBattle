package com.example.navalbattle.di

import com.example.navalbattle.data.repository.AuthRepositoryImpl
import com.example.navalbattle.data.repository.GameRepositoryImpl
import com.example.navalbattle.data.repository.UserRepositoryImpl
import com.example.navalbattle.domain.repository.AuthRepository
import com.example.navalbattle.domain.repository.GameRepository
import com.example.navalbattle.domain.repository.UserRepository
import com.example.navalbattle.domain.usecases.CheckHitUseCase
import com.example.navalbattle.domain.usecases.ShipPlacementUseCase
import com.example.navalbattle.domain.usecases.UpdateUserStatsUseCase
import com.example.navalbattle.presentation.AuthViewModel
import com.example.navalbattle.presentation.GameViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }

    single<GameRepository> { GameRepositoryImpl(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
    factory { CheckHitUseCase() }
    factory { ShipPlacementUseCase() }
    factory { UpdateUserStatsUseCase(get()) }

    viewModel { GameViewModel(get(), get(), get(),get(), get()) }
    viewModel{AuthViewModel(get())}
}