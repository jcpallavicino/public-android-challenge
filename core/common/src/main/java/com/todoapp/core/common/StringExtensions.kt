package com.todoapp.core.common

/**
 * Extensions for String validation
 */

fun String.isValidTaskTitle(): Boolean {
    return this.isNotBlank() && this.length <= 50
}

fun String.isValidTaskDescription(): Boolean {
    return this.length <= 200
}

fun String.truncate(maxLength: Int): String {
    return if (this.length > maxLength) {
        this.substring(0, maxLength)
    } else {
        this
    }
}
