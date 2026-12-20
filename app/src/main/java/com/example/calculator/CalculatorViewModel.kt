package com.example.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

class CalculatorViewModel(
    private val repository: HistoryRepository,
) : ViewModel() {

    private val initialHistory = repository.loadHistory()
    private val idCounter = AtomicLong(
        maxOf(System.currentTimeMillis(), (initialHistory.maxOfOrNull { it.id } ?: 0L) + 1L)
    )

    private val _uiState = MutableStateFlow(
        CalculatorUiState(
            history = initialHistory,
            angleUnit = repository.loadAngleUnit(),
            themePreference = repository.loadThemePreference(),
            isScientificExpanded = repository.loadScientificExpanded(),
        )
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = if (base == "0" && digit != "0") {
                digit
            } else if (base == "0" && digit == "0") {
                "0"
            } else if (endsWithStandaloneZero(base)) {
                base.dropLast(1) + digit
            } else {
                base + digit
            }
            recompute(state.copy(expression = next, justEvaluated = false, committedError = null))
        }
    }

    fun onDecimalPoint() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "0" else state.expression
            val lastSegment = currentNumberSegment(base)
            if (lastSegment.contains('.')) {
                return@update state
            }
            val next = when {
                base.isEmpty() -> "0."
                isBinaryOperator(base.last()) || base.last() == '(' -> "${base}0."
                base.last() in setOf(')', '%', '!', 'π', 'e') -> "$base×0."
                else -> "$base."
            }
            recompute(state.copy(expression = next, justEvaluated = false, committedError = null))
        }
    }

    fun onOperator(op: String) {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) {
                return@update if (op == "−") {
                    recompute(state.copy(expression = "−", justEvaluated = false, committedError = null))
                } else {
                    state
                }
            }

            val lastChar = base.last()
            val next = when {
                op == "−" && (lastChar == '(' || lastChar == '^') -> "$base−"
                base == "−" && op != "−" -> base
                isBinaryOperator(lastChar) -> {
                    if (base.length >= 2 && lastChar == '−' && base[base.length - 2] in setOf('(', '^')) {
                        base
                    } else {
                        base.dropLast(1) + op
                    }
                }
                lastChar == '(' -> if (op == "−") "$base−" else base
                else -> "$base$op"
            }
            recompute(state.copy(expression = next, justEvaluated = false, committedError = null))
        }
    }

    fun onParenthesisToggle() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            val lastChar = base.lastOrNull()

            val shouldClose = openCount > closeCount &&
                lastChar != null &&
                (lastChar.isDigit() || lastChar in setOf(')', '%', '!', 'π', 'e'))

            val next = if (shouldClose) "$base)" else "$base("
            recompute(state.copy(expression = next, justEvaluated = false, committedError = null))
        }
    }

    fun onOpenParenthesis() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recompute(state.copy(expression = "$base(", justEvaluated = false, committedError = null))
        }
    }

    fun onCloseParenthesis() {
        _uiState.update { state ->
            val base = state.expression
            val openCount = base.count { it == '(' }
            val closeCount = base.count { it == ')' }
            if (openCount <= closeCount) return@update state
            val lastChar = base.lastOrNull() ?: return@update state
            if (isBinaryOperator(lastChar) || lastChar == '(') return@update state
            recompute(state.copy(expression = "$base)", justEvaluated = false, committedError = null))
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            val base = state.expression
            val lastChar = base.lastOrNull() ?: return@update state
            if (lastChar.isDigit() || lastChar == ')' || lastChar == 'π' || lastChar == 'e') {
                recompute(state.copy(expression = "$base%", justEvaluated = false, committedError = null))
            } else {
                state
            }
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) {
                return@update recompute(state.copy(expression = "−", justEvaluated = false, committedError = null))
            }
            if (expr == "−") {
                return@update recompute(state.copy(expression = "", justEvaluated = false, committedError = null))
            }
            // Single plain number: toggle leading minus directly
            val stripped = expr.removePrefix("−")
            if (stripped.isNotEmpty() && stripped.all { it.isDigit() || it == '.' }) {
                val toggled = if (expr.startsWith("−")) stripped else "−$expr"
                return@update recompute(state.copy(expression = toggled, justEvaluated = false, committedError = null))
            }
            // Inside expression: wrap/unwrap trailing segment with (−
            val segStart = findTrailingNumberStart(expr)
            val next = if (segStart >= 2 && expr.substring(segStart - 2, segStart) == "(−") {
                val withoutClose = if (expr.endsWith(")")) expr.dropLast(1) else expr
                withoutClose.removeRange(segStart - 2, segStart)
            } else if (segStart < expr.length) {
                expr.substring(0, segStart) + "(−" + expr.substring(segStart)
            } else {
                "$expr(−"
            }
            recompute(state.copy(expression = next, justEvaluated = false, committedError = null))
        }
    }

    fun onFunction(funcToken: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recompute(state.copy(expression = "$base$funcToken", justEvaluated = false, committedError = null))
        }
    }

    fun onConstant(constant: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recompute(state.copy(expression = "$base$constant", justEvaluated = false, committedError = null))
        }
    }

    fun onFactorial() {
        _uiState.update { state ->
            val base = state.expression
            val lastChar = base.lastOrNull() ?: return@update state
            if (lastChar.isDigit() || lastChar == ')' || lastChar == 'π' || lastChar == 'e') {
                recompute(state.copy(expression = "$base!", justEvaluated = false, committedError = null))
            } else {
                state
            }
        }
    }

    fun onPower() {
        _uiState.update { state ->
            val base = state.expression
            val lastChar = base.lastOrNull() ?: return@update state
            if (lastChar.isDigit() || lastChar in setOf(')', 'π', 'e', '!', '%')) {
                recompute(state.copy(expression = "$base^", justEvaluated = false, committedError = null))
            } else {
                state
            }
        }
    }

    fun onSquare() {
        _uiState.update { state ->
            val base = state.expression
            val lastChar = base.lastOrNull() ?: return@update state
            if (lastChar.isDigit() || lastChar in setOf(')', 'π', 'e', '!', '%')) {
                recompute(state.copy(expression = "$base^2", justEvaluated = false, committedError = null))
            } else {
                state
            }
        }
    }

    fun onReciprocal() {
        _uiState.update { state ->
            val base = state.expression
            val next = if (base.isEmpty() || state.justEvaluated) {
                if (base.isNotEmpty() && state.justEvaluated) "1÷($base)" else "1÷("
            } else {
                "$base×1÷("
            }
            recompute(state.copy(expression = next, justEvaluated = false, committedError = null))
        }
    }

    fun onClear() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                previewResult = "",
                previewError = null,
                committedError = null,
                justEvaluated = false,
                canEvaluateExplicitly = false,
            )
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            val expr = state.expression
            if (expr.isEmpty()) return@update state
            val tokenToRemove = FUNCTION_TOKENS.firstOrNull { expr.endsWith(it) }
            val next = if (tokenToRemove != null) {
                expr.dropLast(tokenToRemove.length)
            } else {
                expr.dropLast(1)
            }
            recompute(state.copy(expression = next, justEvaluated = false, committedError = null))
        }
    }

    fun onEquals() {
        var historyToPersist: List<HistoryEntry>? = null
        _uiState.update { state ->
            val expr = state.expression.trim()
            if (expr.isEmpty()) return@update state

            when (val result = ExpressionEngine.evaluate(expr, state.angleUnit, autoCloseParens = true)) {
                is EvalResult.Success -> {
                    val closedExpr = ExpressionEngine.autoCloseExpression(expr)
                    val formattedExpr = ExpressionEngine.formatExpressionForDisplay(closedExpr)
                    val rawEditable = ExpressionEngine.toRawEditableNumber(result.value)

                    val shouldRecord = hasComputation(closedExpr)
                    val updatedHistory = if (shouldRecord) {
                        val now = System.currentTimeMillis()
                        val newEntry = HistoryEntry(
                            id = idCounter.incrementAndGet(),
                            expression = formattedExpr,
                            result = result.formatted,
                            rawResult = rawEditable,
                            timestampMillis = now,
                        )
                        val withoutImmediateDup = if (
                            state.history.firstOrNull()?.expression == newEntry.expression &&
                            state.history.firstOrNull()?.result == newEntry.result
                        ) {
                            state.history.drop(1)
                        } else {
                            state.history
                        }
                        val nextList = listOf(newEntry) + withoutImmediateDup
                        historyToPersist = nextList
                        nextList
                    } else {
                        state.history
                    }

                    state.copy(
                        expression = rawEditable.replace("-", "−"),
                        previewResult = "",
                        previewError = null,
                        committedError = null,
                        justEvaluated = true,
                        history = updatedHistory,
                        canEvaluateExplicitly = false,
                    )
                }

                is EvalResult.Failure -> {
                    state.copy(
                        committedError = result.error,
                        previewResult = "",
                        previewError = null,
                        justEvaluated = false,
                    )
                }
            }
        }
        historyToPersist?.let { persistHistoryAsync(it) }
    }

    fun onToggleScientific() {
        var newValue = false
        _uiState.update { state ->
            newValue = !state.isScientificExpanded
            state.copy(isScientificExpanded = newValue)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveScientificExpanded(newValue)
        }
    }

    fun onToggleSecondPage() {
        _uiState.update { it.copy(isSecondPage = !it.isSecondPage) }
    }

    fun onToggleAngleUnit() {
        var newUnit = AngleUnit.DEG
        _uiState.update { state ->
            newUnit = if (state.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
            recompute(state.copy(angleUnit = newUnit, committedError = null))
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveAngleUnit(newUnit)
        }
    }

    fun onToggleTheme() {
        var newPref = ThemePreference.SYSTEM
        _uiState.update { state ->
            newPref = when (state.themePreference) {
                ThemePreference.SYSTEM -> ThemePreference.DARK
                ThemePreference.DARK -> ThemePreference.LIGHT
                ThemePreference.LIGHT -> ThemePreference.DARK
            }
            state.copy(themePreference = newPref)
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveThemePreference(newPref)
        }
    }

    fun onOpenHistory() {
        _uiState.update { it.copy(showHistorySheet = true) }
    }

    fun onDismissHistory() {
        _uiState.update { it.copy(showHistorySheet = false) }
    }

    fun onOpenConverter() {
        _uiState.update { it.copy(showConverterSheet = true) }
    }

    fun onDismissConverter() {
        _uiState.update { it.copy(showConverterSheet = false) }
    }

    fun onLoadHistoryResult(entry: HistoryEntry) {
        _uiState.update { state ->
            val sanitized = entry.rawResult.replace("-", "−").replace(",", "")
            val nextExpr = if (state.expression.isNotEmpty() &&
                !state.justEvaluated &&
                (isBinaryOperator(state.expression.last()) || state.expression.last() == '(')
            ) {
                state.expression + sanitized
            } else {
                sanitized
            }
            recompute(
                state.copy(
                    expression = nextExpr,
                    showHistorySheet = false,
                    justEvaluated = state.expression.isEmpty() || state.justEvaluated,
                    committedError = null,
                )
            )
        }
    }

    fun onLoadHistoryExpression(entry: HistoryEntry) {
        _uiState.update { state ->
            val restored = entry.expression.replace(",", "")
            recompute(
                state.copy(
                    expression = restored,
                    showHistorySheet = false,
                    justEvaluated = false,
                    committedError = null,
                )
            )
        }
    }

    fun onDeleteHistoryItem(id: Long) {
        var updated: List<HistoryEntry>? = null
        _uiState.update { state ->
            val next = state.history.filterNot { it.id == id }
            updated = next
            state.copy(history = next)
        }
        updated?.let { persistHistoryAsync(it) }
    }

    fun onRequestClearHistory() {
        _uiState.update { it.copy(showClearHistoryConfirm = true) }
    }

    fun onDismissClearHistoryDialog() {
        _uiState.update { it.copy(showClearHistoryConfirm = false) }
    }

    fun onConfirmClearHistory() {
        _uiState.update {
            it.copy(
                history = emptyList(),
                showClearHistoryConfirm = false,
            )
        }
        persistHistoryAsync(emptyList())
    }

    private fun persistHistoryAsync(entries: List<HistoryEntry>) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveHistory(entries)
        }
    }

    private fun recompute(state: CalculatorUiState): CalculatorUiState {
        val expr = state.expression
        if (expr.isEmpty()) {
            return state.copy(
                previewResult = "",
                previewError = null,
                canEvaluateExplicitly = false,
            )
        }

        val showPreview = hasComputation(expr)
        return when (val eval = ExpressionEngine.evaluate(expr, state.angleUnit, autoCloseParens = true)) {
            is EvalResult.Success -> state.copy(
                previewResult = if (showPreview) eval.formatted else "",
                previewError = null,
                canEvaluateExplicitly = true,
            )

            is EvalResult.Failure -> state.copy(
                previewResult = "",
                previewError = if (showPreview && eval.error == CalcError.DIVIDE_BY_ZERO) {
                    CalcError.DIVIDE_BY_ZERO
                } else {
                    null
                },
                canEvaluateExplicitly = showPreview,
            )
        }
    }

    private fun hasComputation(expr: String): Boolean {
        val strippedLeadingMinus = expr.removePrefix("−")
        return strippedLeadingMinus.any {
            it in setOf('+', '−', '×', '÷', '^', '%', '!', '√', '∛', 'π', 'e', '(', ')') || it.isLetter()
        }
    }

    private fun isBinaryOperator(ch: Char): Boolean {
        return ch in setOf('+', '−', '×', '÷', '^')
    }

    private fun currentNumberSegment(expr: String): String {
        val start = findTrailingNumberStart(expr)
        return expr.substring(start)
    }

    private fun findTrailingNumberStart(expr: String): Int {
        var i = expr.length
        while (i > 0 && (expr[i - 1].isDigit() || expr[i - 1] == '.')) {
            i--
        }
        return i
    }

    private fun endsWithStandaloneZero(expr: String): Boolean {
        if (expr.isEmpty() || expr.last() != '0') return false
        val seg = currentNumberSegment(expr)
        return seg == "0"
    }

    class Factory(private val repository: HistoryRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(repository) as T
        }
    }

    private companion object {
        val FUNCTION_TOKENS = listOf(
            "asin(", "acos(", "atan(",
            "sin(", "cos(", "tan(",
            "abs(", "exp(",
            "log(", "ln(", "√(", "∛(",
            "10^(",
        )
    }
}
