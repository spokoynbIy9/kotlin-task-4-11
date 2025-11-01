package ru.urfu.chucknorrisdemo.data.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url
import ru.urfu.chucknorrisdemo.data.model.JokeResponse

interface ChuckApi {
    @GET("random_joke")
    suspend fun getRandomJoke(): Response<JokeResponse>
    
    @GET
    suspend fun getCategories(@Url url: String): Response<List<String>>
}