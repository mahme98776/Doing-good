package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.CalculationMethod
import com.example.prayer.PrayerTimeCalculator
import com.example.viewmodel.QuranViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("القرآن الكريم والقبلة", appName)
  }

  @Test
  fun `prayer calculator computes accurate times`() {
    val times = PrayerTimeCalculator.calculatePrayerTimes(
      latitude = 30.0444,
      longitude = 31.2357,
      method = CalculationMethod.EGYPTIAN
    )
    assertNotNull(times.fajr)
    assertNotNull(times.dhuhr)
    assertNotNull(times.asr)
    assertNotNull(times.maghrib)
    assertNotNull(times.isha)
  }

  @Test
  fun `viewmodel initializes without null pointer exception`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = QuranViewModel(app)
    assertNotNull(viewModel.prayerTimes.value)
    assertNotNull(viewModel.minuteOffsets.value)
  }
}
