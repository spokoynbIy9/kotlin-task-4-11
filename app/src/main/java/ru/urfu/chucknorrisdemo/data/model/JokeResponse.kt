package ru.urfu.chucknorrisdemo.data.model

import com.google.gson.annotations.SerializedName

data class JokeResponse(
    @SerializedName("type") val type: String? = null,
    @SerializedName("setup") val setup: String? = "",
    @SerializedName("punchline") val punchline: String? = "",
    @SerializedName("id") val id: Int? = null
)

