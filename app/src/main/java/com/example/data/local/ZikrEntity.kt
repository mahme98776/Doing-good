package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * كيان Room لتخزين الأذكار المحلية مع ضمان التجدد التام وعدم التكرار مطلقاً.
 * يتم تخزين هاش النص textHash لمنع تكرار أي ذكر، وتتبع تاريخ ووقت الظهور الأول firstSeenTimestamp.
 */
@Entity(
  tableName = "azkar_records",
  indices = [Index(value = ["textHash"], unique = true)]
)
data class ZikrEntity(
  @PrimaryKey(autoGenerate = true)
  val id: Int = 0,
  val text: String,
  val reward: String,
  val source: String,
  val category: String,
  val targetCount: Int = 1,
  val remainingCount: Int = 1,
  val textHash: String,
  val hasBeenSeen: Boolean = false,
  val firstSeenTimestamp: Long = 0L,
  val isFavorite: Boolean = false
)
