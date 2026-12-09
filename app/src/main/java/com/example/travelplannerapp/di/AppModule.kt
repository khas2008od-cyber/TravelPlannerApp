package com.example.travelplannerapp.di

import com.example.travelplannerapp.ListViewModel
import com.example.travelplannerapp.RouteViewModel
import com.example.travelplannerapp.ExpenseViewModel
import com.example.travelplannerapp.data.ActualExpenseRepositoryImpl
import com.example.travelplannerapp.data.AppDatabase
import com.example.travelplannerapp.data.CountriesApi
import com.example.travelplannerapp.data.RoutePointRepositoryImpl
import com.example.travelplannerapp.data.TripRepositoryImpl
import com.example.travelplannerapp.domain.ActualExpenseRepository
import com.example.travelplannerapp.domain.RoutePointRepository
import com.example.travelplannerapp.domain.TripRepository
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule = module {

    single<CountriesApi> {
        Retrofit.Builder()
            .baseUrl(
                "https://pw-d20261017a29.plainwork-apps.workers.dev/"
            )
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(CountriesApi::class.java)
    }
}

val dbModule = module {

    single<AppDatabase> {
        AppDatabase.getInstance(androidContext())
    }

    single {
        get<AppDatabase>().tripDao()
    }

    single {
        get<AppDatabase>().routePointDao()
    }

    single {
        get<AppDatabase>().expenseDao()
    }
}

val repositoryModule = module {

    single<TripRepository> {
        TripRepositoryImpl(
            api = get(),
            dao = get()
        )
    }

    single<RoutePointRepository> {
        RoutePointRepositoryImpl(
            dao = get()
        )
    }

    single<ActualExpenseRepository> {
        ActualExpenseRepositoryImpl(
            expenseDao = get(),
            tripDao = get(),
            routePointDao = get()
        )
    }
}

val viewModelModule = module {

    viewModel {
        ListViewModel(
            repository = get()
        )
    }

    viewModel { (tripId: Int) ->
        RouteViewModel(
            repository = get(),
            tripId = tripId
        )
    }

    viewModel { (tripId: Int) ->
        ExpenseViewModel(
            expenseRepository = get(),
            routeRepository = get(),
            tripId = tripId
        )
    }
}

val appModule = module {

    includes(
        networkModule,
        dbModule,
        repositoryModule,
        viewModelModule
    )
}