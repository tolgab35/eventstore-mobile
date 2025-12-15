package com.example.eventstore.di

import com.example.eventstore.data.repository.ClubRepositoryImpl
import com.example.eventstore.data.repository.EventRepositoryImpl
import com.example.eventstore.data.repository.ProductRepositoryImpl
import com.example.eventstore.domain.repository.ClubRepository
import com.example.eventstore.domain.repository.EventRepository
import com.example.eventstore.domain.repository.ProductRepository
import com.example.eventstore.domain.usecase.GetEventsUseCase
import com.example.eventstore.ui.viewmodel.AuthViewModel
import com.example.eventstore.ui.viewmodel.ClubViewModel
import com.example.eventstore.ui.viewmodel.ClubDetailViewModel
import com.example.eventstore.ui.viewmodel.EventViewModel
import com.example.eventstore.data.repository.OrderRepositoryImpl
import com.example.eventstore.domain.repository.OrderRepository
import com.example.eventstore.ui.viewmodel.OrderViewModel
import com.example.eventstore.data.repository.TicketRepositoryImpl
import com.example.eventstore.domain.repository.TicketRepository
import com.example.eventstore.ui.viewmodel.PurchasesViewModel
import com.example.eventstore.ui.viewmodel.ClubAdminViewModel
import com.example.eventstore.ui.viewmodel.AdminViewModel
import com.example.eventstore.domain.repository.UserRepository
import com.example.eventstore.data.repository.UserRepositoryImpl
import com.example.eventstore.data.repository.AnnouncementRepositoryImpl
import com.example.eventstore.domain.repository.AnnouncementRepository
import com.example.eventstore.ui.viewmodel.AnnouncementsViewModel

import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin Dependency Injection Module
 * Tüm bağımlılıkları tanımlar
 */
val appModule = module {
    
    // Repository
    single<EventRepository> { EventRepositoryImpl() }
    single<ClubRepository> { ClubRepositoryImpl() }
    single<ProductRepository> { ProductRepositoryImpl() }
    single<OrderRepository> { OrderRepositoryImpl() }
    single<TicketRepository> { TicketRepositoryImpl() }
    single<AnnouncementRepository> { AnnouncementRepositoryImpl() }
    
    // Use Cases
    single { GetEventsUseCase(get()) }
    
    // ViewModels
    viewModel { EventViewModel(get()) }
    viewModel { AuthViewModel() }
    viewModel { ClubViewModel() }
    viewModel { ClubDetailViewModel(get(), get(), get()) }
    viewModel { OrderViewModel(get()) }
    viewModel { PurchasesViewModel(get(), get()) }
    viewModel { ClubAdminViewModel(get(), get(), get(), get(), get()) } // Added AnnouncementRepository
    viewModel { AdminViewModel(get(), get()) }
    viewModel { AnnouncementsViewModel(get()) }
    
    single<UserRepository> { UserRepositoryImpl() }
}
