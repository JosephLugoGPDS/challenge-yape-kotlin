package com.yape.docvault.app.core.result

import com.yape.docvault.app.core.errors.Failure

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val failure: Failure) : Result<Nothing>()
}

fun <T> Result<T>.getOrNull(): T? = (this as? Result.Success)?.data
fun <T> Result<T>.failureOrNull(): Failure? = (this as? Result.Error)?.failure
