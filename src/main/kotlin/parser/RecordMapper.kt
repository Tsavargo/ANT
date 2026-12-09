package com.example.parser

fun interface RecordMapper<T> {
    fun map(record: Map<String, String>): T
}
