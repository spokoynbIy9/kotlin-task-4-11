package ru.urfu.chucknorrisdemo.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.urfu.chucknorrisdemo.data.api.ChuckApi
import ru.urfu.chucknorrisdemo.data.local.JokeLocalDataSource
import ru.urfu.chucknorrisdemo.data.repository.ChuckRepository
import ru.urfu.chucknorrisdemo.domain.repository.IChuckRepository
import ru.urfu.chucknorrisdemo.util.NetworkChecker
import ru.urfu.chucknorrisdemo.util.NetworkCheckerImpl

private const val BASE_URL = "https://official-joke-api.appspot.com/"

val networkModule = module {
    single<Gson> {
        GsonBuilder()
            .create()
    }

    single<Retrofit> {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(get<Gson>()))
            .build()
    }

    single<ChuckApi> {
        get<Retrofit>().create(ChuckApi::class.java)
    }

    single<NetworkChecker> {
        NetworkCheckerImpl(androidContext())
    }

    single<JokeLocalDataSource> {
        JokeLocalDataSource(androidContext())
    }

    single<IChuckRepository> {
        ChuckRepository(
            api = get(),
            localDataSource = get(),
            networkChecker = get()
        )
    }
}