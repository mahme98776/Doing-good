package com.example.utils

import java.util.Calendar

object HijriCalendarHelper {

  private val hijriMonths = listOf(
    "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
    "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
    "رمضان المبارك", "شوال", "ذو القعدة", "ذو الحجة"
  )

  fun getTodayHijriDateString(): String {
    val cal = Calendar.getInstance()
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    val d = cal.get(Calendar.DAY_OF_MONTH)

    val a = (14 - m) / 12
    val yPrime = y + 4800 - a
    val mPrime = m + 12 * a - 3
    val jd = d + (153 * mPrime + 2) / 5 + 365 * yPrime + yPrime / 4 - yPrime / 100 + yPrime / 400 - 32045

    val l = jd - 1948440 + 10632
    val n = ((l - 1) / 10631).toInt()
    val lPrime = l - 10631 * n + 354
    val j = (((10985 - lPrime) / 5316).toInt()) * (((50 * lPrime) / 17719).toInt()) +
        ((lPrime / 5670).toInt()) * (((43 * lPrime) / 15238).toInt())
    val lDoublePrime = lPrime - (((30 - j) / 15).toInt()) * (((17719 * j) / 50).toInt()) -
        ((j / 16).toInt()) * (((15238 * j) / 43).toInt()) + 29
    val month = ((24 * lDoublePrime) / 709).toInt()
    val day = (lDoublePrime - ((709 * month) / 24).toInt()).toInt()
    val year = (30 * n + j - 30).toInt()

    val safeMonthIdx = (month - 1).coerceIn(0, 11)
    val monthName = hijriMonths[safeMonthIdx]
    return "$day $monthName $year هـ"
  }
}
