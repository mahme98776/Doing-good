package com.example.model

data class Zikr(
  val id: Int,
  val text: String,
  val count: Int,
  val currentCount: Int = 0,
  val reward: String = "",
  val category: String = "أذكار الصباح"
) {
  constructor(id: Int, text: String, count: Int, reward: String) : this(
    id = id,
    text = text,
    count = count,
    currentCount = 0,
    reward = reward
  )
}
