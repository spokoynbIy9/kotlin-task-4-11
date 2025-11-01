package ru.urfu.chucknorrisdemo.data.repository

import ru.urfu.chucknorrisdemo.data.api.ChuckApi
import ru.urfu.chucknorrisdemo.data.local.JokeLocalDataSource
import ru.urfu.chucknorrisdemo.data.mapper.toDomain
import ru.urfu.chucknorrisdemo.domain.model.Joke
import ru.urfu.chucknorrisdemo.domain.repository.IChuckRepository
import ru.urfu.chucknorrisdemo.util.NetworkChecker

class ChuckRepository(
    private val api: ChuckApi,
    private val localDataSource: JokeLocalDataSource,
    private val networkChecker: NetworkChecker
) : IChuckRepository {

    override suspend fun getCategories(): Result<List<String>> {
        return if (networkChecker.isNetworkAvailable()) {
            try {
                val response = api.getCategories("https://api.chucknorris.io/jokes/categories")
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.isNotEmpty()) {
                        Result.success(body)
                    } else {
                        Result.failure(Exception("Categories list is empty"))
                    }
                } else {
                    Result.failure(Exception("HTTP ${response.code()}: ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Network error: ${e.message ?: e.javaClass.simpleName}"))
            }
        } else {
            Result.failure(Exception("Нет интернет-соединения"))
        }
    }

    override suspend fun getJokeByCategory(category: String?): Result<Joke> {
        return if (networkChecker.isNetworkAvailable()) {
            // Если сеть есть - загружаем из API
            try {
                val response = api.getRandomJoke()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        try {
                            val joke = body.toDomain()
                            if (joke.text.isNotEmpty()) {
                                // Сохраняем в локальное хранилище
                                localDataSource.saveJoke(joke.text, category)
                                Result.success(joke)
                            } else {
                                Result.failure(Exception("Joke text is empty"))
                            }
                        } catch (e: Exception) {
                            Result.failure(Exception("Failed to parse joke: ${e.message ?: e.javaClass.simpleName}"))
                        }
                    } else {
                        Result.failure(Exception("Response body is null"))
                    }
                } else {
                    Result.failure(Exception("HTTP ${response.code()}: ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Network error: ${e.message ?: e.javaClass.simpleName}"))
            }
        } else {
            // Если сети нет - возвращаем последнюю сохраненную шутку
            val lastJoke = localDataSource.getLastJoke()
            if (lastJoke != null) {
                Result.success(Joke(text = lastJoke.first, category = lastJoke.second))
            } else {
                Result.failure(Exception("Нет интернета и нет сохраненных шуток"))
            }
        }
    }

    override suspend fun getLastJoke(): Joke? {
        val lastJoke = localDataSource.getLastJoke()
        return lastJoke?.let { Joke(text = it.first, category = it.second) }
    }
}