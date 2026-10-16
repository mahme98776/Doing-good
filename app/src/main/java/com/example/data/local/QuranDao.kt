package com.example.data.local

import kotlinx.coroutines.flow.Flow

interface QuranDao {
  suspend fun insertSurahs(surahs: List<SurahEntity>)
  suspend fun insertAyahs(ayahs: List<AyahEntity>)
  suspend fun getSurahsCount(): Int
  suspend fun getAyahsCount(): Int
  fun getAllSurahsFlow(): Flow<List<SurahEntity>>
  suspend fun getSurahByNumber(number: Int): SurahEntity?
  fun getAyahsForSurahFlow(surahNumber: Int): Flow<List<AyahEntity>>
  suspend fun getAyahsForSurah(surahNumber: Int): List<AyahEntity>
  suspend fun getAyahsPaged(surahNumber: Int, limit: Int, offset: Int): List<AyahEntity>
  suspend fun searchAyahs(query: String): List<AyahEntity>
}
