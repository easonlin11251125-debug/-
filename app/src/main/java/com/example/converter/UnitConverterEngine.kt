package com.example.converter

import androidx.annotation.StringRes
import com.example.R

enum class ConverterCategory(
    @StringRes val labelRes: Int,
    val units: List<UnitDef>,
) {
    LENGTH(
        labelRes = R.string.cat_length,
        units = listOf(
            UnitDef("mm", "公釐 (mm)", 0.001),
            UnitDef("cm", "公分 (cm)", 0.01),
            UnitDef("m", "公尺 (m)", 1.0),
            UnitDef("km", "公里 (km)", 1000.0),
            UnitDef("in", "英吋 (in)", 0.0254),
            UnitDef("ft", "英呎 (ft)", 0.3048),
            UnitDef("mi", "英哩 (mi)", 1609.344),
        ),
    ),
    WEIGHT(
        labelRes = R.string.cat_weight,
        units = listOf(
            UnitDef("mg", "毫克 (mg)", 0.000001),
            UnitDef("g", "公克 (g)", 0.001),
            UnitDef("kg", "公斤 (kg)", 1.0),
            UnitDef("t", "公噸 (t)", 1000.0),
            UnitDef("tw_jin", "台斤", 0.6),
            UnitDef("oz", "盎司 (oz)", 0.028349523125),
            UnitDef("lb", "磅 (lb)", 0.45359237),
        ),
    ),
    TEMPERATURE(
        labelRes = R.string.cat_temperature,
        units = listOf(
            UnitDef("c", "攝氏 (°C)", 1.0),
            UnitDef("f", "華氏 (°F)", 1.0),
            UnitDef("k", "克氏 (K)", 1.0),
        ),
    ),
    AREA(
        labelRes = R.string.cat_area,
        units = listOf(
            UnitDef("cm2", "平方公分 (cm²)", 0.0001),
            UnitDef("m2", "平方公尺 (m²)", 1.0),
            UnitDef("ping", "坪", 400.0 / 121.0),
            UnitDef("ha", "公頃 (ha)", 10000.0),
            UnitDef("km2", "平方公里 (km²)", 1_000_000.0),
            UnitDef("ft2", "平方英呎 (ft²)", 0.09290304),
        ),
    ),
    VOLUME(
        labelRes = R.string.cat_volume,
        units = listOf(
            UnitDef("ml", "毫升 (mL)", 0.001),
            UnitDef("l", "公升 (L)", 1.0),
            UnitDef("m3", "立方公尺 (m³)", 1000.0),
            UnitDef("cup", "美制杯 (cup)", 0.2365882365),
            UnitDef("gal", "美制加侖 (gal)", 3.785411784),
        ),
    ),
    SPEED(
        labelRes = R.string.cat_speed,
        units = listOf(
            UnitDef("ms", "公尺/秒 (m/s)", 1.0),
            UnitDef("kmh", "公里/時 (km/h)", 1.0 / 3.6),
            UnitDef("mph", "英哩/時 (mph)", 0.44704),
            UnitDef("kn", "節 (knot)", 1852.0 / 3600.0),
        ),
    ),
    DATA(
        labelRes = R.string.cat_data,
        units = listOf(
            UnitDef("b", "位元組 (B)", 1.0),
            UnitDef("kb", "KB (1024 B)", 1024.0),
            UnitDef("mb", "MB", 1024.0 * 1024.0),
            UnitDef("gb", "GB", 1024.0 * 1024.0 * 1024.0),
            UnitDef("tb", "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0),
        ),
    ),
}

data class UnitDef(
    val id: String,
    val label: String,
    val factorToBase: Double,
)

object UnitConverterEngine {

    fun convert(
        value: Double,
        category: ConverterCategory,
        from: UnitDef,
        to: UnitDef,
    ): Double {
        if (from.id == to.id) return value
        return if (category == ConverterCategory.TEMPERATURE) {
            convertTemperature(value, from.id, to.id)
        } else {
            val baseValue = value * from.factorToBase
            baseValue / to.factorToBase
        }
    }

    private fun convertTemperature(value: Double, fromId: String, toId: String): Double {
        val celsius = when (fromId) {
            "c" -> value
            "f" -> (value - 32.0) * 5.0 / 9.0
            "k" -> value - 273.15
            else -> value
        }
        return when (toId) {
            "c" -> celsius
            "f" -> celsius * 9.0 / 5.0 + 32.0
            "k" -> celsius + 273.15
            else -> celsius
        }
    }
}
