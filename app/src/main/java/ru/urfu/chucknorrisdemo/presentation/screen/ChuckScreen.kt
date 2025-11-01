package ru.urfu.chucknorrisdemo.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import ru.urfu.chucknorrisdemo.presentation.state.LoadingState
import ru.urfu.chucknorrisdemo.presentation.viewModel.ChuckViewModel

@Composable
fun ChuckScreen() {
    val viewModel = koinViewModel<ChuckViewModel>()
    val viewState by viewModel.viewState.collectAsState()

    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Выбор категории
        if (viewState.categoriesLoading) {
            Text(
                text = "Загрузка категорий...",
                style = MaterialTheme.typography.bodyMedium
            )
        } else if (viewState.categories.isNotEmpty()) {
            Button(
                onClick = { expanded = true },
                enabled = true
            ) {
                Text(
                    if (viewState.selectedCategory.isNotEmpty()) {
                        viewState.selectedCategory
                    } else {
                        "Выбрать категорию"
                    }
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                viewState.categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category) },
                        onClick = {
                            viewModel.onCategoryClicked(category)
                            expanded = false
                        }
                    )
                }
            }
        } else {
            // Если категории не загружены (нет сети), показываем кнопку для загрузки случайной шутки
            Button(onClick = { viewModel.loadJoke() }) {
                Text("Загрузить случайную шутку")
            }
            if (viewState.selectedCategory.isNotEmpty()) {
                Text(
                    text = "Выбрана категория: ${viewState.selectedCategory}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Состояние загрузки и отображение шутки
        when (val jokeState = viewState.jokeState) {
            is LoadingState.Idle -> {
                Text(
                    text = "Нажмите кнопку для загрузки шутки",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
            is LoadingState.Loading -> {
                Text(
                    text = "Загрузка...",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            is LoadingState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = jokeState.joke?.text ?: "Шутка не найдена",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
            is LoadingState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ошибка: ${jokeState.message}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = {
                            if (viewState.selectedCategory.isNotEmpty()) {
                                viewModel.onCategoryClicked(viewState.selectedCategory)
                            } else {
                                viewModel.loadJoke()
                            }
                        }
                    ) {
                        Text("Попробовать снова")
                    }
                }
            }
        }
    }
}


