package com.example

import com.example.converter.ConverterCategory
import com.example.converter.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConverterTest {

    @Test
    fun lengthConversions() {
        val cm = ConverterCategory.LENGTH.units.first { it.id == "cm" }
        val m = ConverterCategory.LENGTH.units.first { it.id == "m" }
        val inch = ConverterCategory.LENGTH.units.first { it.id == "in" }
        assertEquals(1.5, UnitConverterEngine.convert(150.0, ConverterCategory.LENGTH, cm, m), 1e-9)
        assertEquals(2.54, UnitConverterEngine.convert(1.0, ConverterCategory.LENGTH, inch, cm), 1e-9)
    }

    @Test
    fun taiwaneseUnits() {
        val kg = ConverterCategory.WEIGHT.units.first { it.id == "kg" }
        val jin = ConverterCategory.WEIGHT.units.first { it.id == "tw_jin" }
        assertEquals(1.0, UnitConverterEngine.convert(0.6, ConverterCategory.WEIGHT, kg, jin), 1e-9)
        assertEquals(6.0, UnitConverterEngine.convert(10.0, ConverterCategory.WEIGHT, jin, kg), 1e-9)

        val ping = ConverterCategory.AREA.units.first { it.id == "ping" }
        val m2 = ConverterCategory.AREA.units.first { it.id == "m2" }
        assertEquals(3.305785124, UnitConverterEngine.convert(1.0, ConverterCategory.AREA, ping, m2), 1e-6)
    }

    @Test
    fun temperatureConversions() {
        val c = ConverterCategory.TEMPERATURE.units.first { it.id == "c" }
        val f = ConverterCategory.TEMPERATURE.units.first { it.id == "f" }
        val k = ConverterCategory.TEMPERATURE.units.first { it.id == "k" }
        assertEquals(32.0, UnitConverterEngine.convert(0.0, ConverterCategory.TEMPERATURE, c, f), 1e-9)
        assertEquals(100.0, UnitConverterEngine.convert(212.0, ConverterCategory.TEMPERATURE, f, c), 1e-9)
        assertEquals(273.15, UnitConverterEngine.convert(0.0, ConverterCategory.TEMPERATURE, c, k), 1e-9)
    }

    @Test
    fun dataConversions() {
        val mb = ConverterCategory.DATA.units.first { it.id == "mb" }
        val gb = ConverterCategory.DATA.units.first { it.id == "gb" }
        assertEquals(1024.0, UnitConverterEngine.convert(1.0, ConverterCategory.DATA, gb, mb), 1e-9)
    }
}
