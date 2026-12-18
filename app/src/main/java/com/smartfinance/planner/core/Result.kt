package com.smartfinance.planner.core

sealed interface Result<out T> {
    data class Success<out T>(val value: T) : Result<T>
    data class Failure(val error: String) : Result<Nothing>
}

sealed interface Resource<out T> {
    data class Loading(val dummy: Unit = Unit) : Resource<Nothing>
    data class Success<out T>(val data: T) : Resource<T>
    data class Error(val message: String) : Resource<Nothing>
}

data class Pair<out A, out B>(val first: A, val second: B)

fun <T> Result<T>.onSuccess(action: (T) -> Unit): Result<T> {
    if (this is Result.Success) action(value)
    return this
}

fun <T> Result<T>.onFailure(action: (String) -> Unit): Result<T> {
    if (this is Result.Failure) action(error)
    return this
}

inline fun <reified T> requireNotNull(value: T?, errorMessage: String): T =
    value ?: throw IllegalArgumentException(errorMessage)