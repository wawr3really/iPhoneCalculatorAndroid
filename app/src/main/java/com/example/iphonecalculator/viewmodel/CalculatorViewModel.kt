package com.example.iphonecalculator.viewmodel

import androidx.lifecycle.ViewModel
import com.example.iphonecalculator.logic.CalculatorLogic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class HistoryItem(
    val id: Long,
    val expression: String,
    val result: String
)

data class CalculatorUiState(
    val expression: String = "",
    val result: String = "0",
    val evaluatedExpression: String = "",
    val isEvaluated: Boolean = false,
    val isError: Boolean = false,
    val isScientific: Boolean = false,
    val isRadians: Boolean = false,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val history: List<HistoryItem> = emptyList(),
    val showHistorySheet: Boolean = false
)

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    companion object {
        private const val MAX_HISTORY_ITEMS = 50
        private val BINARY_OPERATORS = setOf('+', '−', '×', '÷', '^')
    }

    fun onDigit(digit: String) {
        _uiState.update { state ->
            if (state.isEvaluated || state.isError) {
                state.copy(
                    expression = digit,
                    result = digit,
                    evaluatedExpression = "",
                    isEvaluated = false,
                    isError = false
                )
            } else {
                val updated = if (state.expression == "0") digit else state.expression + digit
                state.copy(expression = updated, isError = false)
            }
        }
    }

    fun onDecimalPoint() {
        _uiState.update { state ->
            if (state.isEvaluated || state.isError) {
                return@update state.copy(
                    expression = "0.",
                    result = "0.",
                    evaluatedExpression = "",
                    isEvaluated = false,
                    isError = false
                )
            }
            val currentSegment = extractLastNumberSegment(state.expression)
            if (currentSegment.contains('.')) return@update state

            val prefix = if (currentSegment.isEmpty()) "0." else "."
            state.copy(expression = state.expression + prefix, isError = false)
        }
    }

    fun onOperator(operator: String) {
        _uiState.update { state ->
            if (state.isError) return@update state

            val base = when {
                state.isEvaluated -> state.result
                state.expression.isEmpty() -> if (operator == "−") "" else "0"
                else -> state.expression
            }

            val updated = when {
                base.isEmpty() && operator == "−" -> "−"
                base.isNotEmpty() && base.last() in BINARY_OPERATORS -> {
                    base.dropLast(1) + operator
                }
                else -> base + operator
            }

            state.copy(
                expression = updated,
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false
            )
        }
    }

    fun onAllClear() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                result = "0",
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false
            )
        }
    }

    fun onDelete() {
        _uiState.update { state ->
            if (state.isError) {
                return@update state.copy(
                    expression = "",
                    result = "0",
                    evaluatedExpression = "",
                    isEvaluated = false,
                    isError = false
                )
            }
            if (state.isEvaluated) {
                val restored = state.evaluatedExpression
                return@update state.copy(
                    expression = restored,
                    evaluatedExpression = "",
                    isEvaluated = false
                )
            }
            if (state.expression.isEmpty()) return@update state

            val expr = state.expression
            val tokenToDrop = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")
                .firstOrNull { expr.endsWith(it) }

            val updated = if (tokenToDrop != null) {
                expr.dropLast(tokenToDrop.length)
            } else {
                expr.dropLast(1)
            }

            state.copy(
                expression = updated,
                result = if (updated.isEmpty()) "0" else state.result
            )
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            if (state.isError) return@update state

            val target = if (state.isEvaluated) state.result else state.expression
            if (target.isEmpty() || target == "0") return@update state

            val updated = if (target.startsWith("−") || target.startsWith("-")) {
                target.drop(1)
            } else {
                val isSimpleNumber = target.all { it.isDigit() || it == '.' }
                if (isSimpleNumber) "−$target" else "−($target)"
            }

            state.copy(
                expression = updated,
                evaluatedExpression = "",
                isEvaluated = false
            )
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            if (state.isError) return@update state
            val base = if (state.isEvaluated) state.result else state.expression
            if (base.isEmpty()) return@update state

            state.copy(
                expression = "$base%",
                evaluatedExpression = "",
                isEvaluated = false
            )
        }
    }

    fun onParenthesis(paren: String) {
        _uiState.update { state ->
            val base = if (state.isEvaluated || state.isError) "" else state.expression
            state.copy(
                expression = base + paren,
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false
            )
        }
    }

    fun onFunction(funcPrefix: String) {
        _uiState.update { state ->
            val base = if (state.isEvaluated || state.isError) "" else state.expression
            state.copy(
                expression = base + funcPrefix,
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false
            )
        }
    }

    fun onPostfix(symbol: String) {
        _uiState.update { state ->
            if (state.isError) return@update state
            val base = if (state.isEvaluated) state.result else state.expression
            if (base.isEmpty()) return@update state

            state.copy(
                expression = base + symbol,
                evaluatedExpression = "",
                isEvaluated = false
            )
        }
    }

    fun onReciprocal() {
        _uiState.update { state ->
            if (state.isError) return@update state
            val base = if (state.isEvaluated) state.result else state.expression
            val updated = if (base.isEmpty()) "1÷(" else "1÷($base)"
            state.copy(
                expression = updated,
                evaluatedExpression = "",
                isEvaluated = false
            )
        }
    }

    fun onConstant(symbol: String) {
        _uiState.update { state ->
            val base = if (state.isEvaluated || state.isError) "" else state.expression
            state.copy(
                expression = base + symbol,
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false
            )
        }
    }

    fun onRandom() {
        val randomStr = CalculatorLogic.formatNumber(Random.nextDouble())
        _uiState.update { state ->
            val base = if (state.isEvaluated || state.isError) "" else state.expression
            val updated = if (base.isEmpty() || base.last() in BINARY_OPERATORS || base.last() == '(') {
                base + randomStr
            } else {
                randomStr
            }
            state.copy(
                expression = updated,
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false
            )
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            val exprToEval = state.expression.ifEmpty {
                if (state.isEvaluated) return@update state else "0"
            }
            when (val res = CalculatorLogic.evaluate(exprToEval, state.isRadians)) {
                is CalculatorLogic.EvalResult.Success -> {
                    val newItem = HistoryItem(
                        id = System.nanoTime(),
                        expression = exprToEval,
                        result = res.formatted
                    )
                    val updatedHistory = (listOf(newItem) + state.history).take(MAX_HISTORY_ITEMS)
                    state.copy(
                        expression = res.formatted,
                        result = res.formatted,
                        evaluatedExpression = exprToEval,
                        isEvaluated = true,
                        isError = false,
                        history = updatedHistory
                    )
                }
                is CalculatorLogic.EvalResult.Error -> {
                    state.copy(
                        result = res.message,
                        evaluatedExpression = exprToEval,
                        isEvaluated = true,
                        isError = true
                    )
                }
            }
        }
    }

    fun onToggleScientificMode() {
        _uiState.update { it.copy(isScientific = !it.isScientific) }
    }

    fun onToggleAngleMode() {
        _uiState.update { it.copy(isRadians = !it.isRadians) }
    }

    fun onMemoryAdd() {
        val current = resolveCurrentNumericValue() ?: return
        _uiState.update { state ->
            state.copy(
                memoryValue = state.memoryValue + current,
                hasMemory = true
            )
        }
    }

    fun onMemorySubtract() {
        val current = resolveCurrentNumericValue() ?: return
        _uiState.update { state ->
            state.copy(
                memoryValue = state.memoryValue - current,
                hasMemory = true
            )
        }
    }

    fun onMemoryRecall() {
        _uiState.update { state ->
            if (!state.hasMemory) return@update state
            val memStr = CalculatorLogic.formatNumber(state.memoryValue)
            val base = if (state.isEvaluated || state.isError) "" else state.expression
            val updated = if (base.isEmpty() || base.last() in BINARY_OPERATORS || base.last() == '(') {
                base + memStr
            } else {
                memStr
            }
            state.copy(
                expression = updated,
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false
            )
        }
    }

    fun onMemoryClear() {
        _uiState.update { state ->
            state.copy(memoryValue = 0.0, hasMemory = false)
        }
    }

    fun onToggleHistorySheet(show: Boolean) {
        _uiState.update { it.copy(showHistorySheet = show) }
    }

    fun onSelectHistoryItem(item: HistoryItem, useExpression: Boolean) {
        _uiState.update { state ->
            val value = if (useExpression) item.expression else item.result
            state.copy(
                expression = value,
                result = item.result,
                evaluatedExpression = "",
                isEvaluated = false,
                isError = false,
                showHistorySheet = false
            )
        }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun resolveCurrentNumericValue(): Double? {
        val state = _uiState.value
        val source = if (state.expression.isNotEmpty()) state.expression else state.result
        val eval = CalculatorLogic.evaluate(source, state.isRadians)
        return (eval as? CalculatorLogic.EvalResult.Success)?.value
    }

    private fun extractLastNumberSegment(expr: String): String {
        val sb = StringBuilder()
        for (i in expr.length - 1 downTo 0) {
            val ch = expr[i]
            if (ch.isDigit() || ch == '.') {
                sb.append(ch)
            } else {
                break
            }
        }
        return sb.reverse().toString()
    }
}
