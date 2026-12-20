package com.example.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin recursive-descent expression parser and evaluator.
 * Supports operator precedence, parentheses (with optional auto-close),
 * implicit multiplication, smart percentages (e.g. 100+10% = 110),
 * trigonometric & inverse trig functions, roots, logs, abs, exp, powers, and factorials.
 */
object ExpressionEngine {

    private const val MAX_FACTORIAL = 170
    private const val EPSILON = 1e-12

    fun evaluate(
        rawExpression: String,
        angleUnit: AngleUnit,
        autoCloseParens: Boolean = false,
    ): EvalResult {
        val trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) {
            return EvalResult.Failure(CalcError.INVALID_EXPRESSION)
        }

        val normalized = preprocess(trimmed, autoCloseParens)
            ?: return EvalResult.Failure(CalcError.INVALID_EXPRESSION)

        return try {
            val tokens = tokenize(normalized)
            if (tokens.isEmpty()) {
                return EvalResult.Failure(CalcError.INVALID_EXPRESSION)
            }
            val parser = Parser(tokens, angleUnit)
            val result = parser.parseExpression()
            if (parser.hasMore()) {
                return EvalResult.Failure(CalcError.INVALID_EXPRESSION)
            }
            if (result.isNaN()) {
                return EvalResult.Failure(CalcError.DOMAIN_ERROR)
            }
            if (result.isInfinite()) {
                return EvalResult.Failure(CalcError.OVERFLOW)
            }
            val cleaned = cleanNearZeroOrInt(result)
            EvalResult.Success(
                value = cleaned,
                formatted = formatNumber(cleaned),
            )
        } catch (e: CalcException) {
            EvalResult.Failure(e.error)
        }
    }

    /** Appends missing closing parentheses for clean history recording. */
    fun autoCloseExpression(expression: String): String {
        var openCount = 0
        for (ch in expression) {
            when (ch) {
                '(' -> openCount++
                ')' -> if (openCount > 0) openCount--
            }
        }
        return if (openCount > 0) expression + ")".repeat(openCount) else expression
    }

    /** Formats a numeric value cleanly without floating-point artifacts. */
    fun formatNumber(value: Double): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return "∞"
        val cleaned = if (abs(value) < EPSILON) 0.0 else value
        val magnitude = abs(cleaned)

        val symbols = DecimalFormatSymbols(Locale.US)
        return if (magnitude != 0.0 && (magnitude >= 1e12 || magnitude < 1e-7)) {
            val sci = DecimalFormat("0.########E0", symbols)
            sci.format(cleaned)
        } else {
            val bd = BigDecimal.valueOf(cleaned)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val plain = bd.toPlainString()
            formatWithCommas(plain)
        }
    }

    /** Returns an unformatted numeric string suitable for inserting back into an expression. */
    fun toRawEditableNumber(value: Double): String {
        val cleaned = if (abs(value) < EPSILON) 0.0 else value
        val magnitude = abs(cleaned)
        return if (magnitude != 0.0 && (magnitude >= 1e12 || magnitude < 1e-7)) {
            val symbols = DecimalFormatSymbols(Locale.US)
            DecimalFormat("0.########E0", symbols).format(cleaned)
        } else {
            BigDecimal.valueOf(cleaned)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        }
    }

    /** Formats an expression string by adding thousands separators to plain numeric literals. */
    fun formatExpressionForDisplay(expression: String): String {
        if (expression.isEmpty()) return ""
        val sb = StringBuilder()
        var i = 0
        while (i < expression.length) {
            val ch = expression[i]
            if (ch.isDigit()) {
                val start = i
                var hasDot = false
                while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
                    if (expression[i] == '.') hasDot = true
                    i++
                }
                val numStr = expression.substring(start, i)
                sb.append(formatWithCommas(numStr, preserveTrailingDot = hasDot))
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    private fun formatWithCommas(number: String, preserveTrailingDot: Boolean = false): String {
        val negative = number.startsWith("-")
        val unsigned = if (negative) number.substring(1) else number
        val dotIndex = unsigned.indexOf('.')
        val intPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
        val fracPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""

        val grouped = StringBuilder()
        for (idx in intPart.indices) {
            grouped.append(intPart[idx])
            val remaining = intPart.length - 1 - idx
            if (remaining > 0 && remaining % 3 == 0) {
                grouped.append(',')
            }
        }
        val sign = if (negative) "-" else ""
        return if (preserveTrailingDot && fracPart == ".") {
            "$sign$grouped."
        } else {
            "$sign$grouped$fracPart"
        }
    }

    private fun cleanNearZeroOrInt(value: Double): Double {
        if (abs(value) < EPSILON) return 0.0
        val rounded = round(value)
        if (abs(value) < 1e14 && abs(value - rounded) < 1e-11 * maxOf(1.0, abs(value))) {
            return rounded
        }
        return value
    }

    private fun preprocess(input: String, autoCloseParens: Boolean): String? {
        val cleaned = input
            .replace(",", "")
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")

        var openCount = 0
        for (ch in cleaned) {
            when (ch) {
                '(' -> openCount++
                ')' -> {
                    openCount--
                    if (openCount < 0) return null
                }
            }
        }
        return if (openCount > 0) {
            if (autoCloseParens) cleaned + ")".repeat(openCount) else null
        } else {
            cleaned
        }
    }

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Func(val name: String) : Token
        data class Op(val symbol: Char) : Token
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
        data object Factorial : Token
        data object Pi : Token
        data object Euler : Token
    }

    private fun tokenize(input: String): List<Token> {
        val raw = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotSeen = false
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') {
                            if (dotSeen) throw CalcException(CalcError.INVALID_EXPRESSION)
                            dotSeen = true
                        }
                        i++
                    }
                    if (i < input.length && input[i] == 'E') {
                        val ePos = i
                        i++
                        if (i < input.length && (input[i] == '+' || input[i] == '-')) i++
                        val expDigitsStart = i
                        while (i < input.length && input[i].isDigit()) i++
                        if (expDigitsStart == i) {
                            i = ePos
                        }
                    }
                    val literal = input.substring(start, i)
                    if (literal == ".") throw CalcException(CalcError.INVALID_EXPRESSION)
                    val parsed = literal.toDoubleOrNull()
                        ?: throw CalcException(CalcError.INVALID_EXPRESSION)
                    raw.add(Token.Number(parsed))
                }

                ch == '(' -> {
                    raw.add(Token.LParen)
                    i++
                }

                ch == ')' -> {
                    raw.add(Token.RParen)
                    i++
                }

                ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^' -> {
                    raw.add(Token.Op(ch))
                    i++
                }

                ch == '%' -> {
                    raw.add(Token.Percent)
                    i++
                }

                ch == '!' -> {
                    raw.add(Token.Factorial)
                    i++
                }

                ch == 'π' -> {
                    raw.add(Token.Pi)
                    i++
                }

                ch == 'e' && (i + 1 >= input.length || !input[i + 1].isLetter()) -> {
                    raw.add(Token.Euler)
                    i++
                }

                ch == '√' -> {
                    raw.add(Token.Func("sqrt"))
                    i++
                }

                ch == '∛' -> {
                    raw.add(Token.Func("cbrt"))
                    i++
                }

                ch.isLetter() -> {
                    val start = i
                    while (i < input.length && input[i].isLetter()) i++
                    val name = input.substring(start, i).lowercase(Locale.US)
                    if (name !in SUPPORTED_FUNCTIONS) {
                        throw CalcException(CalcError.INVALID_EXPRESSION)
                    }
                    raw.add(Token.Func(name))
                }

                else -> throw CalcException(CalcError.INVALID_EXPRESSION)
            }
        }

        val result = mutableListOf<Token>()
        for (idx in raw.indices) {
            val current = raw[idx]
            if (result.isNotEmpty()) {
                val prev = result.last()
                if (needsImplicitMultiply(prev, current)) {
                    result.add(Token.Op('*'))
                }
            }
            result.add(current)
        }
        return result
    }

    private fun needsImplicitMultiply(prev: Token, next: Token): Boolean {
        val prevEndsValue = prev is Token.Number ||
            prev is Token.RParen ||
            prev is Token.Percent ||
            prev is Token.Factorial ||
            prev is Token.Pi ||
            prev is Token.Euler

        val nextStartsValue = next is Token.Number ||
            next is Token.LParen ||
            next is Token.Func ||
            next is Token.Pi ||
            next is Token.Euler

        return prevEndsValue && nextStartsValue
    }

    private val SUPPORTED_FUNCTIONS = setOf(
        "sin", "cos", "tan",
        "asin", "acos", "atan",
        "ln", "log", "sqrt", "cbrt",
        "abs", "exp",
    )

    private class CalcException(val error: CalcError) : RuntimeException()

    private class Parser(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit,
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val token = peek()
                if (token is Token.Op && (token.symbol == '+' || token.symbol == '-')) {
                    val op = token.symbol
                    consume()
                    val isStandalonePercent = isStandalonePercentTerm(pos)
                    val right = parseTerm()
                    val effectiveRight = if (isStandalonePercent) left * right else right
                    left = if (op == '+') left + effectiveRight else left - effectiveRight
                } else {
                    break
                }
            }
            return left
        }

        private fun isStandalonePercentTerm(startIdx: Int): Boolean {
            if (startIdx + 1 >= tokens.size) return false
            val first = tokens[startIdx]
            val second = tokens[startIdx + 1]
            val isSimplePercent = first is Token.Number && second is Token.Percent
            if (!isSimplePercent) return false
            val after = tokens.getOrNull(startIdx + 2)
            return after == null ||
                after is Token.RParen ||
                (after is Token.Op && (after.symbol == '+' || after.symbol == '-'))
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val token = peek()
                if (token is Token.Op && (token.symbol == '*' || token.symbol == '/')) {
                    consume()
                    val right = parseUnary()
                    left = if (token.symbol == '*') {
                        left * right
                    } else {
                        if (abs(right) == 0.0) throw CalcException(CalcError.DIVIDE_BY_ZERO)
                        left / right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val token = peek()
            if (token is Token.Op && (token.symbol == '+' || token.symbol == '-')) {
                consume()
                val value = parseUnary()
                return if (token.symbol == '-') -value else value
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val token = peek()
            return if (token is Token.Op && token.symbol == '^') {
                consume()
                val exponent = parseUnary()
                if (base < 0 && exponent != kotlin.math.floor(exponent)) {
                    throw CalcException(CalcError.DOMAIN_ERROR)
                }
                if (base == 0.0 && exponent < 0) {
                    throw CalcException(CalcError.DIVIDE_BY_ZERO)
                }
                base.pow(exponent)
            } else {
                base
            }
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }

                    is Token.Factorial -> {
                        consume()
                        value = computeFactorial(value)
                    }

                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw CalcException(CalcError.INVALID_EXPRESSION)
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }

                is Token.Pi -> {
                    consume()
                    PI
                }

                is Token.Euler -> {
                    consume()
                    Math.E
                }

                is Token.LParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() !is Token.RParen) {
                        throw CalcException(CalcError.INVALID_EXPRESSION)
                    }
                    consume()
                    inner
                }

                is Token.Func -> {
                    consume()
                    val arg = if (peek() is Token.LParen) {
                        consume()
                        val expr = parseExpression()
                        if (peek() !is Token.RParen) {
                            throw CalcException(CalcError.INVALID_EXPRESSION)
                        }
                        consume()
                        expr
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }

                else -> throw CalcException(CalcError.INVALID_EXPRESSION)
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val s = sin(toRadians(arg))
                    if (abs(s) < EPSILON) 0.0 else s
                }

                "cos" -> {
                    val c = cos(toRadians(arg))
                    if (abs(c) < EPSILON) 0.0 else c
                }

                "tan" -> {
                    if (angleUnit == AngleUnit.DEG) {
                        val mod = ((arg % 180.0) + 180.0) % 180.0
                        if (abs(mod - 90.0) < 1e-10) throw CalcException(CalcError.DOMAIN_ERROR)
                    } else {
                        val halfPi = PI / 2.0
                        if (abs(cos(arg)) < 1e-12 && abs(arg) >= halfPi - 1e-9) {
                            throw CalcException(CalcError.DOMAIN_ERROR)
                        }
                    }
                    val t = tan(toRadians(arg))
                    if (abs(t) < EPSILON) 0.0 else t
                }

                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw CalcException(CalcError.DOMAIN_ERROR)
                    fromRadians(asin(arg))
                }

                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw CalcException(CalcError.DOMAIN_ERROR)
                    fromRadians(acos(arg))
                }

                "atan" -> fromRadians(atan(arg))

                "ln" -> {
                    if (arg <= 0.0) throw CalcException(CalcError.DOMAIN_ERROR)
                    ln(arg)
                }

                "log" -> {
                    if (arg <= 0.0) throw CalcException(CalcError.DOMAIN_ERROR)
                    log10(arg)
                }

                "sqrt" -> {
                    if (arg < 0.0) throw CalcException(CalcError.DOMAIN_ERROR)
                    sqrt(arg)
                }

                "cbrt" -> cbrt(arg)

                "abs" -> abs(arg)

                "exp" -> exp(arg)

                else -> throw CalcException(CalcError.INVALID_EXPRESSION)
            }
        }

        private fun toRadians(value: Double): Double {
            return if (angleUnit == AngleUnit.DEG) Math.toRadians(value) else value
        }

        private fun fromRadians(value: Double): Double {
            return if (angleUnit == AngleUnit.DEG) Math.toDegrees(value) else value
        }

        private fun computeFactorial(value: Double): Double {
            if (value < 0 || value != kotlin.math.floor(value)) {
                throw CalcException(CalcError.DOMAIN_ERROR)
            }
            if (value > MAX_FACTORIAL) {
                throw CalcException(CalcError.OVERFLOW)
            }
            var acc = 1.0
            for (k in 2..value.toInt()) {
                acc *= k
            }
            return acc
        }
    }
}
