package ru.urfu.chucknorrisdemo.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.urfu.chucknorrisdemo.domain.repository.IChuckRepository
import ru.urfu.chucknorrisdemo.presentation.state.LoadingState

data class ChuckScreenState(
    val categories: List<String> = emptyList(),
    val selectedCategory: String = "",
    val jokeState: LoadingState = LoadingState.Idle,
    val categoriesLoading: Boolean = false
)

class ChuckViewModel(
    private val repository: IChuckRepository
) : ViewModel() {
    private val _viewState = MutableStateFlow(ChuckScreenState())
    val viewState: StateFlow<ChuckScreenState> = _viewState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                _viewState.value = _viewState.value.copy(categoriesLoading = true)
                repository.getCategories()
                    .onSuccess { categories ->
                        _viewState.value = _viewState.value.copy(
                            categories = categories,
                            categoriesLoading = false
                        )
                    }
                    .onFailure {
                        // При ошибке загрузки категорий оставляем пустой список
                        // Категории нужны только для отображения, основная функциональность работает без них
                        _viewState.value = _viewState.value.copy(
                            categories = emptyList(),
                            categoriesLoading = false
                        )
                    }
            } catch (e: Exception) {
                _viewState.value = _viewState.value.copy(
                    categories = emptyList(),
                    categoriesLoading = false
                )
            }
        }
    }

    fun onCategoryClicked(category: String) {
        _viewState.value = _viewState.value.copy(selectedCategory = category)
        loadJoke(category)
    }

    fun loadJoke(category: String? = null) {
        viewModelScope.launch {
            try {
                _viewState.value = _viewState.value.copy(jokeState = LoadingState.Loading)
                repository.getJokeByCategory(category)
                    .onSuccess { joke ->
                        if (joke.text.isNotEmpty()) {
                            _viewState.value = _viewState.value.copy(
                                jokeState = LoadingState.Success(joke)
                            )
                        } else {
                            _viewState.value = _viewState.value.copy(
                                jokeState = LoadingState.Error("Joke text is empty")
                            )
                        }
                    }
                    .onFailure { exception ->
                        _viewState.value = _viewState.value.copy(
                            jokeState = LoadingState.Error(
                                exception.message ?: "Failed to load joke"
                            )
                        )
                    }
            } catch (e: Exception) {
                _viewState.value = _viewState.value.copy(
                    jokeState = LoadingState.Error(
                        "Unexpected error: ${e.message ?: e.javaClass.simpleName}"
                    )
                )
            }
        }
    }
}