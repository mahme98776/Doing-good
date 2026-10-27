package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

  @Query("SELECT * FROM quran_surahs ORDER BY surahNumber ASC")
  fun getAllSurahs(): Flow<List<QuranSurahEntity>>

  @Query("SELECT * FROM quran_surahs WHERE juzNumber = :juz ORDER BY surahNumber ASC")
  fun getSurahsByJuz(juz: Int): Flow<List<QuranSurahEntity>>

  @Query("SELECT * FROM quran_surahs WHERE hizbNumber = :hizb ORDER BY surahNumber ASC")
  fun getSurahsByHizb(hizb: Int): Flow<List<QuranSurahEntity>>

  @Query("SELECT * FROM quran_surahs WHERE surahNumber = :number LIMIT 1")
  suspend fun getSurahByNumber(number: Int): QuranSurahEntity?

  @Query("SELECT * FROM quran_surahs WHERE nameArabic LIKE '%' || :query || '%' OR nameEnglish LIKE '%' || :query || '%' ORDER BY surahNumber ASC")
  fun searchSurahs(query: String): Flow<List<QuranSurahEntity>>

  @Query("SELECT COUNT(*) FROM quran_surahs")
  suspend fun getCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(surahs: List<QuranSurahEntity>)

  // Full Ayahs Storage
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAyahs(ayahs: List<QuranAyahEntity>)

  @Query("SELECT * FROM quran_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
  fun getAyahsForSurah(surahNumber: Int): Flow<List<QuranAyahEntity>>

  @Query("SELECT COUNT(*) FROM quran_ayahs")
  suspend fun getAyahsCount(): Int

  @Query("SELECT * FROM quran_ayahs WHERE text LIKE '%' || :query || '%' ORDER BY surahNumber, ayahNumber ASC")
  fun searchAyahsByText(query: String): Flow<List<QuranAyahEntity>>

  // Favorite Ayahs Table (جدول الآيات المفضلة مع أيقونة القلب)
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFavorite(favorite: FavoriteAyahEntity)

  @Query("DELETE FROM favorite_ayahs WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
  suspend fun deleteFavorite(surahNumber: Int, ayahNumber: Int)

  @Query("SELECT EXISTS(SELECT 1 FROM favorite_ayahs WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber)")
  fun isFavoriteFlow(surahNumber: Int, ayahNumber: Int): Flow<Boolean>

  @Query("SELECT * FROM favorite_ayahs ORDER BY timestamp DESC")
  fun getAllFavorites(): Flow<List<FavoriteAyahEntity>>

  // Hadiths Table (مصفوفة الأحاديث النبوية)
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHadiths(hadiths: List<HadithEntity>)

  @Query("SELECT * FROM hadiths ORDER BY id ASC")
  fun getAllHadiths(): Flow<List<HadithEntity>>

  @Query("SELECT COUNT(*) FROM hadiths")
  suspend fun getHadithsCount(): Int

  @Query("UPDATE hadiths SET isFavorite = :isFav WHERE id = :id")
  suspend fun setHadithFavorite(id: Int, isFav: Boolean)

  // Sunan Table (مصفوفة السنن اليومية)
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSunan(sunan: List<SunnahEntity>)

  @Query("SELECT * FROM sunan ORDER BY id ASC")
  fun getAllSunan(): Flow<List<SunnahEntity>>

  @Query("SELECT COUNT(*) FROM sunan")
  suspend fun getSunanCount(): Int

  @Query("UPDATE sunan SET isCompletedToday = :isCompleted WHERE id = :id")
  suspend fun setSunnahCompleted(id: Int, isCompleted: Boolean)

  @Query("UPDATE sunan SET isFavorite = :isFav WHERE id = :id")
  suspend fun setSunnahFavorite(id: Int, isFav: Boolean)

  // YouTube Videos Table (جدول فيديوهات يوتيوب المحدثة تلقائياً)
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertVideos(videos: List<YouTubeVideoEntity>)

  @Query("SELECT * FROM youtube_videos ORDER BY lastUpdatedTimestamp DESC")
  fun getAllVideos(): Flow<List<YouTubeVideoEntity>>

  @Query("SELECT * FROM youtube_videos WHERE category = :category ORDER BY lastUpdatedTimestamp DESC")
  fun getVideosByCategory(category: String): Flow<List<YouTubeVideoEntity>>

  @Query("SELECT * FROM youtube_videos WHERE id = :id LIMIT 1")
  suspend fun getVideoById(id: String): YouTubeVideoEntity?

  @Query("SELECT COUNT(*) FROM youtube_videos")
  suspend fun getVideosCount(): Int

  @Query("UPDATE youtube_videos SET isDownloaded = :isDownloaded, localFilePath = :localFilePath WHERE id = :id")
  suspend fun updateVideoDownloadStatus(id: String, isDownloaded: Boolean, localFilePath: String?)
}
