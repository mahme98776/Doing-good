package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hadiths")
data class HadithEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Int = 0,
  val text: String,
  val narrator: String,
  val source: String,
  val category: String,
  val benefit: String,
  val isFavorite: Boolean = false
)
