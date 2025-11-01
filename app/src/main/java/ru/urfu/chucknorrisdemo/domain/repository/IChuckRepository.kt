package ru.urfu.chucknorrisdemo.domain.repository

import ru.urfu.chucknorrisdemo.domain.model.Joke

interface IChuckRepository {
    suspend fun getCategories(): Result<List<String>>
    suspend fun getJokeByCategory(category: String?): Result<Joke>
    suspend fun getLastJoke(): Joke?
}