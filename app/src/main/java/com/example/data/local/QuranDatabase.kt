package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class QuranDatabase private constructor(context: Context) :
  SQLiteOpenHelper(context.applicationContext, "quran_local_database.db", null, 2),
  QuranDao {

  private val surahsUpdateTrigger = MutableSharedFlow<Unit>(replay = 1)

  init {
    surahsUpdateTrigger.tryEmit(Unit)
  }

  override fun onCreate(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS surahs (
        number INTEGER PRIMARY KEY,
        nameArabic TEXT NOT NULL,
        nameEnglish TEXT NOT NULL,
        englishTranslation TEXT NOT NULL,
        revelationType TEXT NOT NULL,
        totalVerses INTEGER NOT NULL,
        startPage INTEGER NOT NULL,
        openingAyah TEXT NOT NULL
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS ayahs (
        surahNumber INTEGER NOT NULL,
        ayahNumber INTEGER NOT NULL,
        textArabic TEXT NOT NULL,
        textSimple TEXT NOT NULL,
        page INTEGER NOT NULL,
        juz INTEGER NOT NULL,
        tafsirMuyassar TEXT NOT NULL,
        tafsirIbnKathir TEXT NOT NULL,
        tafsirMadhahib TEXT NOT NULL,
        tajweedNote TEXT NOT NULL,
        PRIMARY KEY (surahNumber, ayahNumber)
      )
      """.trimIndent()
    )

    db.execSQL("CREATE INDEX IF NOT EXISTS idx_ayahs_surah ON ayahs (surahNumber, ayahNumber)")
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    db.execSQL("DROP TABLE IF EXISTS surahs")
    db.execSQL("DROP TABLE IF EXISTS ayahs")
    onCreate(db)
  }

  fun quranDao(): QuranDao = this

  override suspend fun insertSurahs(surahs: List<SurahEntity>) = withContext(Dispatchers.IO) {
    val db = writableDatabase
    db.beginTransaction()
    try {
      val stmt = db.compileStatement(
        "INSERT OR REPLACE INTO surahs (number, nameArabic, nameEnglish, englishTranslation, revelationType, totalVerses, startPage, openingAyah) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
      )
      for (s in surahs) {
        stmt.bindLong(1, s.number.toLong())
        stmt.bindString(2, s.nameArabic)
        stmt.bindString(3, s.nameEnglish)
        stmt.bindString(4, s.englishTranslation)
        stmt.bindString(5, s.revelationType)
        stmt.bindLong(6, s.totalVerses.toLong())
        stmt.bindLong(7, s.startPage.toLong())
        stmt.bindString(8, s.openingAyah)
        stmt.executeInsert()
      }
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
    surahsUpdateTrigger.emit(Unit)
  }

  override suspend fun insertAyahs(ayahs: List<AyahEntity>) = withContext(Dispatchers.IO) {
    val db = writableDatabase
    db.beginTransaction()
    try {
      val stmt = db.compileStatement(
        "INSERT OR REPLACE INTO ayahs (surahNumber, ayahNumber, textArabic, textSimple, page, juz, tafsirMuyassar, tafsirIbnKathir, tafsirMadhahib, tajweedNote) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
      )
      for (a in ayahs) {
        stmt.bindLong(1, a.surahNumber.toLong())
        stmt.bindLong(2, a.ayahNumber.toLong())
        stmt.bindString(3, a.textArabic)
        stmt.bindString(4, a.textSimple)
        stmt.bindLong(5, a.page.toLong())
        stmt.bindLong(6, a.juz.toLong())
        stmt.bindString(7, a.tafsirMuyassar)
        stmt.bindString(8, a.tafsirIbnKathir)
        stmt.bindString(9, a.tafsirMadhahib)
        stmt.bindString(10, a.tajweedNote)
        stmt.executeInsert()
      }
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
  }

  override suspend fun getSurahsCount(): Int = withContext(Dispatchers.IO) {
    val db = readableDatabase
    val cursor = db.rawQuery("SELECT COUNT(*) FROM surahs", null)
    var count = 0
    if (cursor.moveToFirst()) {
      count = cursor.getInt(0)
    }
    cursor.close()
    count
  }

  override suspend fun getAyahsCount(): Int = withContext(Dispatchers.IO) {
    val db = readableDatabase
    val cursor = db.rawQuery("SELECT COUNT(*) FROM ayahs", null)
    var count = 0
    if (cursor.moveToFirst()) {
      count = cursor.getInt(0)
    }
    cursor.close()
    count
  }

  override fun getAllSurahsFlow(): Flow<List<SurahEntity>> = flow {
    emit(loadAllSurahsInternal())
    surahsUpdateTrigger.collect {
      emit(loadAllSurahsInternal())
    }
  }

  private fun loadAllSurahsInternal(): List<SurahEntity> {
    val db = readableDatabase
    val list = mutableListOf<SurahEntity>()
    val cursor = db.rawQuery("SELECT * FROM surahs ORDER BY number ASC", null)
    while (cursor.moveToNext()) {
      list.add(
        SurahEntity(
          number = cursor.getInt(cursor.getColumnIndexOrThrow("number")),
          nameArabic = cursor.getString(cursor.getColumnIndexOrThrow("nameArabic")),
          nameEnglish = cursor.getString(cursor.getColumnIndexOrThrow("nameEnglish")),
          englishTranslation = cursor.getString(cursor.getColumnIndexOrThrow("englishTranslation")),
          revelationType = cursor.getString(cursor.getColumnIndexOrThrow("revelationType")),
          totalVerses = cursor.getInt(cursor.getColumnIndexOrThrow("totalVerses")),
          startPage = cursor.getInt(cursor.getColumnIndexOrThrow("startPage")),
          openingAyah = cursor.getString(cursor.getColumnIndexOrThrow("openingAyah"))
        )
      )
    }
    cursor.close()
    return list
  }

  override suspend fun getSurahByNumber(number: Int): SurahEntity? = withContext(Dispatchers.IO) {
    val db = readableDatabase
    val cursor = db.rawQuery("SELECT * FROM surahs WHERE number = ? LIMIT 1", arrayOf(number.toString()))
    var result: SurahEntity? = null
    if (cursor.moveToFirst()) {
      result = SurahEntity(
        number = cursor.getInt(cursor.getColumnIndexOrThrow("number")),
        nameArabic = cursor.getString(cursor.getColumnIndexOrThrow("nameArabic")),
        nameEnglish = cursor.getString(cursor.getColumnIndexOrThrow("nameEnglish")),
        englishTranslation = cursor.getString(cursor.getColumnIndexOrThrow("englishTranslation")),
        revelationType = cursor.getString(cursor.getColumnIndexOrThrow("revelationType")),
        totalVerses = cursor.getInt(cursor.getColumnIndexOrThrow("totalVerses")),
        startPage = cursor.getInt(cursor.getColumnIndexOrThrow("startPage")),
        openingAyah = cursor.getString(cursor.getColumnIndexOrThrow("openingAyah"))
      )
    }
    cursor.close()
    result
  }

  override fun getAyahsForSurahFlow(surahNumber: Int): Flow<List<AyahEntity>> = flow {
    emit(getAyahsForSurah(surahNumber))
  }

  override suspend fun getAyahsForSurah(surahNumber: Int): List<AyahEntity> = withContext(Dispatchers.IO) {
    val db = readableDatabase
    val list = mutableListOf<AyahEntity>()
    val cursor = db.rawQuery(
      "SELECT * FROM ayahs WHERE surahNumber = ? ORDER BY ayahNumber ASC",
      arrayOf(surahNumber.toString())
    )
    while (cursor.moveToNext()) {
      list.add(
        AyahEntity(
          surahNumber = cursor.getInt(cursor.getColumnIndexOrThrow("surahNumber")),
          ayahNumber = cursor.getInt(cursor.getColumnIndexOrThrow("ayahNumber")),
          textArabic = cursor.getString(cursor.getColumnIndexOrThrow("textArabic")),
          textSimple = cursor.getString(cursor.getColumnIndexOrThrow("textSimple")),
          page = cursor.getInt(cursor.getColumnIndexOrThrow("page")),
          juz = cursor.getInt(cursor.getColumnIndexOrThrow("juz")),
          tafsirMuyassar = cursor.getString(cursor.getColumnIndexOrThrow("tafsirMuyassar")),
          tafsirIbnKathir = cursor.getString(cursor.getColumnIndexOrThrow("tafsirIbnKathir")),
          tafsirMadhahib = cursor.getString(cursor.getColumnIndexOrThrow("tafsirMadhahib")),
          tajweedNote = cursor.getString(cursor.getColumnIndexOrThrow("tajweedNote"))
        )
      )
    }
    cursor.close()
    list
  }

  override suspend fun getAyahsPaged(surahNumber: Int, limit: Int, offset: Int): List<AyahEntity> = withContext(Dispatchers.IO) {
    val db = readableDatabase
    val list = mutableListOf<AyahEntity>()
    val cursor = db.rawQuery(
      "SELECT * FROM ayahs WHERE surahNumber = ? ORDER BY ayahNumber ASC LIMIT ? OFFSET ?",
      arrayOf(surahNumber.toString(), limit.toString(), offset.toString())
    )
    while (cursor.moveToNext()) {
      list.add(
        AyahEntity(
          surahNumber = cursor.getInt(cursor.getColumnIndexOrThrow("surahNumber")),
          ayahNumber = cursor.getInt(cursor.getColumnIndexOrThrow("ayahNumber")),
          textArabic = cursor.getString(cursor.getColumnIndexOrThrow("textArabic")),
          textSimple = cursor.getString(cursor.getColumnIndexOrThrow("textSimple")),
          page = cursor.getInt(cursor.getColumnIndexOrThrow("page")),
          juz = cursor.getInt(cursor.getColumnIndexOrThrow("juz")),
          tafsirMuyassar = cursor.getString(cursor.getColumnIndexOrThrow("tafsirMuyassar")),
          tafsirIbnKathir = cursor.getString(cursor.getColumnIndexOrThrow("tafsirIbnKathir")),
          tafsirMadhahib = cursor.getString(cursor.getColumnIndexOrThrow("tafsirMadhahib")),
          tajweedNote = cursor.getString(cursor.getColumnIndexOrThrow("tajweedNote"))
        )
      )
    }
    cursor.close()
    list
  }

  override suspend fun searchAyahs(query: String): List<AyahEntity> = withContext(Dispatchers.IO) {
    val db = readableDatabase
    val list = mutableListOf<AyahEntity>()
    val pattern = "%$query%"
    val cursor = db.rawQuery(
      "SELECT * FROM ayahs WHERE textSimple LIKE ? OR textArabic LIKE ? LIMIT 100",
      arrayOf(pattern, pattern)
    )
    while (cursor.moveToNext()) {
      list.add(
        AyahEntity(
          surahNumber = cursor.getInt(cursor.getColumnIndexOrThrow("surahNumber")),
          ayahNumber = cursor.getInt(cursor.getColumnIndexOrThrow("ayahNumber")),
          textArabic = cursor.getString(cursor.getColumnIndexOrThrow("textArabic")),
          textSimple = cursor.getString(cursor.getColumnIndexOrThrow("textSimple")),
          page = cursor.getInt(cursor.getColumnIndexOrThrow("page")),
          juz = cursor.getInt(cursor.getColumnIndexOrThrow("juz")),
          tafsirMuyassar = cursor.getString(cursor.getColumnIndexOrThrow("tafsirMuyassar")),
          tafsirIbnKathir = cursor.getString(cursor.getColumnIndexOrThrow("tafsirIbnKathir")),
          tafsirMadhahib = cursor.getString(cursor.getColumnIndexOrThrow("tafsirMadhahib")),
          tajweedNote = cursor.getString(cursor.getColumnIndexOrThrow("tajweedNote"))
        )
      )
    }
    cursor.close()
    list
  }

  companion object {
    @Volatile
    private var INSTANCE: QuranDatabase? = null

    fun getDatabase(context: Context): QuranDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = QuranDatabase(context.applicationContext)
        INSTANCE = instance
        instance
      }
    }
  }
}
