package com.example.utils

import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar as ICUCalendar
import android.icu.util.ULocale
import java.util.Date
import java.util.Locale

object HijriCalendarHelper {

  fun getCurrentHijriDateString(): String {
    return try {
      val icuCal = ICUCalendar.getInstance(ULocale("ar-SA@calendar=islamic-umalqura"))
      icuCal.time = Date()
      val sdf = SimpleDateFormat("EEEE، d MMMM yyyy هـ", Locale("ar"))
      sdf.calendar = icuCal
      sdf.format(icuCal.time)
    } catch (_: Exception) {
      "١٤٤٨ هـ"
    }
  }

  fun getTodayHijriDateString(): String = getCurrentHijriDateString()
}
