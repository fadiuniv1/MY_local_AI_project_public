package com.example.mylocalai.model

data class RemoteFileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
)

data class RemoteFileDownload(
    val content: String = "",
    val mimeType: String,
    val imageBytes: ByteArray? = null,
    val byteCount: Int,
)
