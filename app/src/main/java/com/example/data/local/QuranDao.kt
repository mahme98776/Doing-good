package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSurahs(surahs: List<SurahEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAyahs(ayahs: List<AyahEntity>)

  @Query("SELECT COUNT(*) FROM surahs")
  suspend fun getSurahsCount(): Int

  @Query("SELECT COUNT(*) FROM ayahs")
  suspend fun getAyahsCount(): Int

  @Query("SELECT * FROM surahs ORDER BY number ASC")
  fun getAllSurahsFlow(): Flow<List<SurahEntity>>

  @Query("SELECT * FROM surahs WHERE number = :number LIMIT 1")
  suspend fun getSurahByNumber(number: Int): SurahEntity?

  @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
  fun getAyahsForSurahFlow(surahNumber: Int): Flow<List<AyahEntity>>

  @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
  suspend fun getAyahsForSurah(surahNumber: Int): List<AyahEntity>

  // Pagination support: load verses by limit and offset
  @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC LIMIT :limit OFFSET :offset")
  suspend fun getAyahsPaged(surahNumber: Int, limit: Int, offset: Int): List<AyahEntity>

  @Query("SELECT * FROM ayahs WHERE textSimple LIKE '%' || :query || '%' OR textArabic LIKE '%' || :query || '%' LIMIT 100")
  suspend fun searchAyahs(query: String): List<AyahEntity>
}
