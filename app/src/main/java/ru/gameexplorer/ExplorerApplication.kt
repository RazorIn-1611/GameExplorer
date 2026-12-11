package ru.gameexplorer

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.gameexplorer.data.GamesApi
import ru.gameexplorer.data.GamesRepository
import ru.gameexplorer.domain.SearchGamesInteractor
import ru.gameexplorer.presentation.catalog.CatalogViewModel
import ru.gameexplorer.presentation.details.DetailsViewModel

class ExplorerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ExplorerApplication)
            modules(explorerModule)
        }
    }
}

private val explorerModule = module {
    single<GamesApi> {
        Retrofit.Builder()
            .baseUrl("https://jsonfakery.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GamesApi::class.java)
    }
    single { GamesRepository(get()) }
    single { SearchGamesInteractor() }
    viewModelOf(::CatalogViewModel)
    viewModelOf(::DetailsViewModel)
}
