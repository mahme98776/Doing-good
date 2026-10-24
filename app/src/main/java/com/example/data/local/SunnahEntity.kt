package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sunan")
data class SunnahEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Int = 0,
  val title: String,
  val description: String,
  val hadithProof: String,
  val category: String,
  val isCompletedToday: Boolean = false,
  val isFavorite: Boolean = false
)
