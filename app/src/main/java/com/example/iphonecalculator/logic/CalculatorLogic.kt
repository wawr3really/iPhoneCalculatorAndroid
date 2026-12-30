package com.example.iphonecalculator.logic

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object CalculatorLogic {

    sealed class EvalResult {
        data class Success(val value: Double, val formatted: String) : EvalResult()
        data class Error(val message: String = "Ошибка") : EvalResult()
    }

    fun evaluate(rawExpression: String, isRadians: Boolean): EvalResult {
        val cleaned = rawExpression.trim()
        if (cleaned.isEmpty()) return EvalResult.Success(0.0, "0")

        return try {
            val balanced = autoCloseParentheses(cleaned)
            val parser = ExpressionParser(balanced, isRadians)
            val value = parser.parse()
            if (value.isNaN() || value.isInfinite()) {
                EvalResult.Error("Ошибка")
            } else {
                val normalized = if (abs(value) < 1e-14) 0.0 else value
                EvalResult.Success(normalized, formatNumber(normalized))
            }
        } catch (_: Exception) {
            EvalResult.Error("Ошибка")
        }
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Ошибка"
        val normalized = if (abs(value) < 1e-14) 0.0 else value
        if (normalized == 0.0) return "0"

        val absVal = abs(normalized)
        return if (absVal >= 1e12 || absVal < 1e-9) {
            val bd = BigDecimal(normalized, MathContext(9, RoundingMode.HALF_UP))
                .stripTrailingZeros()
            bd.toString()
        } else {
            val bd = BigDecimal.valueOf(normalized)
                .round(MathContext(12, RoundingMode.HALF_UP))
                .stripTrailingZeros()
            bd.toPlainString()
        }
    }

    private fun autoCloseParentheses(expr: String): String {
        var openCount = 0
        for (ch in expr) {
            when (ch) {
                '(' -> openCount++
                ')' -> if (openCount > 0) openCount--
            }
        }
        return if (openCount > 0) expr + ")".repeat(openCount) else expr
    }

    private class ExpressionParser(
        private val input: String,
        private val isRadians: Boolean
    ) {
        private var pos = 0

        fun parse(): Double {
            val result = parseAddSub()
            skipWhitespace()
            if (pos < input.length) {
                throw IllegalArgumentException("Unexpected character: ${input[pos]}")
            }
            return result
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) {
                pos++
            }
        }

        private fun peek(): Char? {
            skipWhitespace()
            return if (pos < input.length) input[pos] else null
        }

        private fun parseAddSub(): Double {
            var left = parseMulDiv()
            while (true) {
                when (peek()) {
                    '+' -> {
                        pos++
                        left += parseMulDiv()
                    }
                    '-', '−' -> {
                        pos++
                        left -= parseMulDiv()
                    }
                    else -> return left
                }
            }
        }

        private fun parseMulDiv(): Double {
            var left = parseUnary()
            while (true) {
                val ch = peek()
                when {
                    ch == '*' || ch == '×' -> {
                        pos++
                        left *= parseUnary()
                    }
                    ch == '/' || ch == '÷' -> {
                        pos++
                        val right = parseUnary()
                        if (right == 0.0) throw ArithmeticException("Division by zero")
                        left /= right
                    }
                    ch != null && startsImplicitMultiplication(ch) -> {
                        left *= parseUnary()
                    }
                    else -> return left
                }
            }
        }

        private fun startsImplicitMultiplication(ch: Char): Boolean {
            return ch == '(' || ch == 'π' || ch == 'e' || ch == '√' || ch.isLetter()
        }

        private fun parseUnary(): Double {
            return when (peek()) {
                '+' -> {
                    pos++
                    parseUnary()
                }
                '-', '−' -> {
                    pos++
                    -parseUnary()
                }
                else -> parsePower()
            }
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            return if (peek() == '^') {
                pos++
                val exponent = parseUnary()
                base.pow(exponent)
            } else {
                base
            }
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    '!' -> {
                        pos++
                        value = factorial(value)
                    }
                    '%' -> {
                        pos++
                        value /= 100.0
                    }
                    '²' -> {
                        pos++
                        value = value.pow(2.0)
                    }
                    '³' -> {
                        pos++
                        value = value.pow(3.0)
                    }
                    else -> return value
                }
            }
        }

        private fun parsePrimary(): Double {
            val ch = peek() ?: throw IllegalArgumentException("Unexpected end of expression")

            if (ch == '(') {
                pos++
                val value = parseAddSub()
                if (peek() != ')') throw IllegalArgumentException("Missing closing parenthesis")
                pos++
                return value
            }

            if (ch == 'π') {
                pos++
                return PI
            }

            if (ch == '√') {
                pos++
                val arg = if (peek() == '(') {
                    pos++
                    val v = parseAddSub()
                    if (peek() != ')') throw IllegalArgumentException("Missing ')' after √")
                    pos++
                    v
                } else {
                    parseUnary()
                }
                if (arg < 0.0) throw ArithmeticException("Square root of negative number")
                return sqrt(arg)
            }

            if (ch.isDigit() || ch == '.') {
                return parseNumber()
            }

            if (ch.isLetter()) {
                val ident = parseIdentifier()
                if (ident == "e") return E

                val arg = if (peek() == '(') {
                    pos++
                    val v = parseAddSub()
                    if (peek() != ')') throw IllegalArgumentException("Missing ')' after $ident")
                    pos++
                    v
                } else {
                    parseUnary()
                }
                return applyFunction(ident, arg)
            }

            throw IllegalArgumentException("Unexpected token: $ch")
        }

        private fun parseNumber(): Double {
            skipWhitespace()
            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            if (pos < input.length && (input[pos] == 'E' || input[pos] == 'e')) {
                val savedPos = pos
                pos++
                if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) {
                    pos++
                }
                val expDigitsStart = pos
                while (pos < input.length && input[pos].isDigit()) {
                    pos++
                }
                if (pos == expDigitsStart) {
                    pos = savedPos
                }
            }
            val token = input.substring(start, pos)
            return token.toDoubleOrNull()
                ?: throw IllegalArgumentException("Invalid number: $token")
        }

        private fun parseIdentifier(): String {
            skipWhitespace()
            val start = pos
            while (pos < input.length && input[pos].isLetter()) {
                pos++
            }
            return input.substring(start, pos)
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name.lowercase()) {
                "sin" -> {
                    val rad = if (isRadians) arg else Math.toRadians(arg)
                    cleanTrigZero(sin(rad))
                }
                "cos" -> {
                    val rad = if (isRadians) arg else Math.toRadians(arg)
                    cleanTrigZero(cos(rad))
                }
                "tan" -> {
                    if (!isRadians) {
                        val mod = ((arg % 180.0) + 180.0) % 180.0
                        if (abs(mod - 90.0) < 1e-10) {
                            throw ArithmeticException("tan undefined at 90°")
                        }
                    }
                    val rad = if (isRadians) arg else Math.toRadians(arg)
                    cleanTrigZero(tan(rad))
                }
                "ln" -> {
                    if (arg <= 0.0) throw ArithmeticException("ln domain error")
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw ArithmeticException("log domain error")
                    log10(arg)
                }
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }

        private fun cleanTrigZero(value: Double): Double {
            return if (abs(value) < 1e-12) 0.0 else value
        }

        private fun factorial(x: Double): Double {
            if (x < 0.0 || x > 170.0 || x != x.toLong().toDouble()) {
                throw ArithmeticException("Invalid factorial argument: $x")
            }
            var result = 1.0
            for (i in 2..x.toInt()) {
                result *= i
            }
            return result
        }
    }
}
