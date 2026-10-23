package com.example.ai

data class AiMessage(
  val sender: String, // "user" or "ai"
  val text: String,
  val timestamp: Long = System.currentTimeMillis()
)
