package com.smscodereader.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "code_history")
data class CodeHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val code: String,
    val message: String,
    val timestamp: Long
)
