package com.example.ainotetaker.models

import com.example.ainotetaker.utils.SourceType


data class FileHistory(
    val name: String,
    val dateCreated: Long,
    val path: String,
    val sourceType: SourceType,
    val content: String,
    val isSummary: Boolean
)