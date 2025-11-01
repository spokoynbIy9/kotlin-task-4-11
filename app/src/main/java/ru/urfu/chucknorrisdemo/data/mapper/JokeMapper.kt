package ru.urfu.chucknorrisdemo.data.mapper

import ru.urfu.chucknorrisdemo.data.model.JokeResponse
import ru.urfu.chucknorrisdemo.domain.model.Joke

fun JokeResponse.toDomain(): Joke {
    val setupText = setup?.takeIf { it.isNotBlank() } ?: ""
    val punchlineText = punchline?.takeIf { it.isNotBlank() } ?: ""
    
    val fullText = when {
        setupText.isNotEmpty() && punchlineText.isNotEmpty() -> "$setupText\n\n$punchlineText"
        setupText.isNotEmpty() -> setupText
        punchlineText.isNotEmpty() -> punchlineText
        else -> "Шутка не найдена"
    }
    
    return Joke(
        text = fullText,
        category = type
    )
}

