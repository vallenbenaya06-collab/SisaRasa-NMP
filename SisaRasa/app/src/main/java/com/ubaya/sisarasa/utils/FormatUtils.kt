package com.ubaya.sisarasa.utils

object FormatUtils {
    fun toRupiah(amount: Int): String = "Rp " + formatThousands(amount)

    // 18000 -> "18.000"
    fun formatThousands(amount: Int): String {
        val digits = amount.toString()
        var result = ""
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            result = digits[i].toString() + result
            count++
            if (count % 3 == 0 && i > 0) {
                result = "." + result
            }
        }
        return result
    }

    // "Rp 222.265" -> 222265, kosong -> -1
    fun parseDigitsInt(raw: String): Int {
        var digits = ""
        for (c in raw) {
            if (c in '0'..'9' && digits.length < 9) {
                digits += c
            }
        }
        if (digits.isEmpty()) return -1
        return digits.toInt()
    }

    // 2.1 -> "2.10"
    fun twoDecimals(value: Double): String {
        val cents = (value * 100 + 0.5).toInt()
        return "${cents / 100}." + String.format("%02d", cents % 100)
    }
}
