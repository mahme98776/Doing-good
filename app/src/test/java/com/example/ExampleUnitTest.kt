package com.example

import com.example.data.QuranRepository
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.*

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testSurahsListCount() {
    assertEquals(114, QuranRepository.surahsList.size)
    assertEquals("الفاتحة", QuranRepository.surahsList.first().nameArabic)
    assertEquals("الناس", QuranRepository.surahsList.last().nameArabic)
  }

  @Test
  fun testAudioUrlGenerator() {
    val url = QuranRepository.getAudioUrl("Alafasy_128kbps", 1, 1)
    assertEquals("https://everyayah.com/data/Alafasy_128kbps/001001.mp3", url)

    val urlBaqarah = QuranRepository.getAudioUrl("Abdul_Basit_Murattal_192kbps", 2, 255)
    assertEquals("https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/002255.mp3", urlBaqarah)
  }

  @Test
  fun testAuthenticContentPresence() {
    assertTrue(QuranRepository.authenticHadiths.isNotEmpty())
    assertTrue(QuranRepository.islamicStories.isNotEmpty())
    assertTrue(QuranRepository.reciters.size >= 5)
  }
}
