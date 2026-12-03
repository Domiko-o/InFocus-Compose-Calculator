package com.example.pz9gritsenko

import kotlin.math.round

/** Результат вычисления: число или сообщение об ошибке. */
sealed class EvalResult {
    data class Success(val value: Double) : EvalResult()
    data class Error(val message: String) : EvalResult()
}

/** Логика калькулятора на чистом Kotlin, без Compose. */
object Calculator {
    /** Убирает лишние нули и показывает целые числа без дробной части. */
    fun format(value: Double): String {
        val rounded = round(value * 1_000_000.0) / 1_000_000.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }

    /** Вычисляет выражение с приоритетом умножения и деления. */
    fun evaluate(expression: String): EvalResult {
        if (expression.isBlank()) return EvalResult.Success(0.0)

        val numbers = ArrayDeque<Double>()
        val operations = ArrayDeque<Char>()
        var index = 0
        var expectNumber = true

        while (index < expression.length) {
            val char = expression[index]
            when {
                char.isDigit() || char == '.' -> {
                    val start = index
                    while (index < expression.length &&
                        (expression[index].isDigit() || expression[index] == '.')
                    ) {
                        index++
                    }
                    val number = expression.substring(start, index).toDoubleOrNull()
                        ?: return EvalResult.Error("Ошибка ввода")
                    numbers.addLast(number)
                    expectNumber = false
                }

                char == '+' || char == '-' || char == '*' || char == '/' -> {
                    if (expectNumber) return EvalResult.Error("Ошибка ввода")
                    while (operations.isNotEmpty() &&
                        (operations.last() == '*' || operations.last() == '/')
                    ) {
                        if (!applyTop(numbers, operations)) {
                            return EvalResult.Error("Деление на ноль")
                        }
                    }
                    operations.addLast(char)
                    expectNumber = true
                    index++
                }

                else -> return EvalResult.Error("Ошибка ввода")
            }
        }

        if (expectNumber) return EvalResult.Error("Ошибка ввода")

        while (operations.isNotEmpty()) {
            if (!applyTop(numbers, operations)) {
                return EvalResult.Error("Деление на ноль")
            }
        }

        val value = numbers.firstOrNull() ?: return EvalResult.Error("Ошибка ввода")
        if (value.isNaN() || value.isInfinite()) {
            return EvalResult.Error("Ошибка вычисления")
        }
        return EvalResult.Success(value)
    }

    private fun applyTop(
        numbers: ArrayDeque<Double>,
        operations: ArrayDeque<Char>
    ): Boolean {
        val operation = operations.removeLast()
        if (numbers.size < 2) return false
        val right = numbers.removeLast()
        val left = numbers.removeLast()
        val value = when (operation) {
            '+' -> left + right
            '-' -> left - right
            '*' -> left * right
            '/' -> if (right == 0.0) return false else left / right
            else -> return false
        }
        numbers.addLast(value)
        return true
    }
}
