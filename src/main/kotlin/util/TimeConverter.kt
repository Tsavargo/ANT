package com.example.util

object TimeConverter {
    fun textToTime(time: String): Int {
        val parts = time.trim().split(":").map { it.toInt() }
        require(parts.size in 2..3) { "Invalid time: $time" }
        val (hour, minute) = parts
        val second = parts.getOrElse(2) { 0 }
        return hour * 3600 + minute * 60 + second
    }

    fun timeToClock(time: Int): String = "%02d:%02d".format(time / 3600, time % 3600 / 60)
}
