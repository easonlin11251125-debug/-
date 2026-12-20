package com.example.calculator

enum class AngleUnit {
    DEG,
    RAD,
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class CalcError {
    DIVIDE_BY_ZERO,
    INVALID_EXPRESSION,
    DOMAIN_ERROR,
    OVERFLOW,
}

sealed interface EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult
    data class Failure(val error: CalcError) : EvalResult
}

data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val rawResult: String,
    val timestampMillis: Long,
)

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val previewError: CalcError? = null,
    val committedError: CalcError? = null,
    val justEvaluated: Boolean = false,
    val isScientificExpanded: Boolean = false,
    val isSecondPage: Boolean = false,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val history: List<HistoryEntry> = emptyList(),
    val showHistorySheet: Boolean = false,
    val showClearHistoryConfirm: Boolean = false,
    val showConverterSheet: Boolean = false,
    val canEvaluateExplicitly: Boolean = false,
)
