package com.example

import com.example.calculator.AngleUnit
import com.example.calculator.CalcError
import com.example.calculator.EvalResult
import com.example.calculator.ExpressionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionEngineTest {

    private fun eval(expr: String, unit: AngleUnit = AngleUnit.DEG, autoClose: Boolean = false): String {
        val result = ExpressionEngine.evaluate(expr, unit, autoClose)
        assertTrue("Expected success for '$expr' but got $result", result is EvalResult.Success)
        return (result as EvalResult.Success).formatted
    }

    private fun evalError(expr: String, unit: AngleUnit = AngleUnit.DEG): CalcError {
        val result = ExpressionEngine.evaluate(expr, unit, false)
        assertTrue("Expected error for '$expr' but got $result", result is EvalResult.Failure)
        return (result as EvalResult.Failure).error
    }

    @Test
    fun basicArithmeticAndPrecedence() {
        assertEquals("0.3", eval("0.1+0.2"))
        assertEquals("14", eval("2+3×4"))
        assertEquals("20", eval("(2+3)×4"))
        assertEquals("14", eval("2(3+4)"))
        assertEquals("1,000,000", eval("1000×1000"))
    }

    @Test
    fun smartPercentages() {
        assertEquals("0.5", eval("50%"))
        assertEquals("110", eval("100+10%"))
        assertEquals("170", eval("200−15%"))
        assertEquals("20", eval("200×10%"))
    }

    @Test
    fun scientificAndInverseFunctions() {
        assertEquals("0.5", eval("sin(30)"))
        assertEquals("0.5", eval("cos(60)"))
        assertEquals("1", eval("tan(45)"))
        assertEquals("30", eval("asin(0.5)"))
        assertEquals("60", eval("acos(0.5)"))
        assertEquals("45", eval("atan(1)"))
        assertEquals("0", eval("sin(π)", AngleUnit.RAD))
        assertEquals("4", eval("√(16)"))
        assertEquals("3", eval("∛(27)"))
        assertEquals("−3", eval("∛(−27)").replace("-", "−"))
        assertEquals("7", eval("abs(−7)"))
        assertEquals("1", eval("exp(0)"))
        assertEquals("1,024", eval("2^10"))
        assertEquals("2", eval("log(100)"))
        assertEquals("1", eval("ln(e)"))
        assertEquals("120", eval("5!"))
        assertEquals("6", eval("2√(9)"))
        assertEquals("0.5", eval("sin(30", autoClose = true))
        assertEquals("sin(30)", ExpressionEngine.autoCloseExpression("sin(30"))
        assertEquals("2×(3+(4))", ExpressionEngine.autoCloseExpression("2×(3+(4"))
    }

    @Test
    fun errorsHandledGracefully() {
        assertEquals(CalcError.DIVIDE_BY_ZERO, evalError("10÷0"))
        assertEquals(CalcError.DOMAIN_ERROR, evalError("√(−4)"))
        assertEquals(CalcError.DOMAIN_ERROR, evalError("asin(2)"))
        assertEquals(CalcError.DOMAIN_ERROR, evalError("acos(−1.5)"))
        assertEquals(CalcError.DOMAIN_ERROR, evalError("log(0)"))
        assertEquals(CalcError.DOMAIN_ERROR, evalError("tan(90)", AngleUnit.DEG))
        assertEquals(CalcError.DOMAIN_ERROR, evalError("(−2)!"))
    }
}
