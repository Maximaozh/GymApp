package com.maximaozh.gymapp.ui.components

sealed interface UiState<out T> {

    data object Loading : UiState<Nothing>

    data class Content<T>(val data: T) : UiState<T>

    data class Error(val message: String) : UiState<Nothing>
}
