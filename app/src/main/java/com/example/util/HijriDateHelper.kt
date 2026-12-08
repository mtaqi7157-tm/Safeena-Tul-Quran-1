package com.example.util

import android.icu.util.IslamicCalendar
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameEn: String,
    val monthNameAr: String,
    val formattedEn: String,
    val formattedGregorian: String
)

object HijriDateHelper {
    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
        "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
    )

    fun today(): HijriDateInfo {
        val gregorian = SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault()).format(Date())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val cal = IslamicCalendar()
                val day = cal.get(IslamicCalendar.DAY_OF_MONTH)
                val monthIdx = cal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
                val year = cal.get(IslamicCalendar.YEAR)
                val mEn = hijriMonthsEn[monthIdx]
                val mAr = hijriMonthsAr[monthIdx]
                HijriDateInfo(
                    day = day,
                    month = monthIdx + 1,
                    year = year,
                    monthNameEn = mEn,
                    monthNameAr = mAr,
                    formattedEn = "$day $mEn $year AH",
                    formattedGregorian = gregorian
                )
            } catch (_: Exception) {
                fallbackKuwaiti(gregorian)
            }
        } else {
            fallbackKuwaiti(gregorian)
        }
    }

    private fun fallbackKuwaiti(gregorian: String): HijriDateInfo {
        val today = Calendar.getInstance()
        var day = today.get(Calendar.DAY_OF_MONTH).toDouble()
        var month = (today.get(Calendar.MONTH) + 1).toDouble()
        var year = today.get(Calendar.YEAR).toDouble()
        if (month < 3) {
            year -= 1
            month += 12
        }
        val a = kotlin.math.floor(year / 100.0)
        var b = 2 - a + kotlin.math.floor(a / 4.0)
        if (year < 1583) b = 0.0
        val jd = kotlin.math.floor(365.25 * (year + 4716)) + kotlin.math.floor(30.6001 * (month + 1)) + day + b - 1524
        val iyear = 10631.0 / 30.0
        val epochastro = 1948084.0
        val shift1 = 8.01 / 60.0
        var z = jd - epochastro
        val cyc = kotlin.math.floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = kotlin.math.floor((z - shift1) / iyear)
        val iy = (30 * cyc + j).toInt()
        z -= kotlin.math.floor(j * iyear + shift1)
        var im = kotlin.math.floor((z + 28.5001) / 29.5).toInt()
        if (im == 13) im = 12
        val id = (z - kotlin.math.floor(29.5001 * im - 29)).toInt().coerceIn(1, 30)
        val mIdx = (im - 1).coerceIn(0, 11)
        return HijriDateInfo(
            day = id,
            month = mIdx + 1,
            year = iy,
            monthNameEn = hijriMonthsEn[mIdx],
            monthNameAr = hijriMonthsAr[mIdx],
            formattedEn = "$id ${hijriMonthsEn[mIdx]} $iy AH",
            formattedGregorian = gregorian
        )
    }

    fun allMonthNames(): List<String> = hijriMonthsEn
}
