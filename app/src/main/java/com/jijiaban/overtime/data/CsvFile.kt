package com.jijiaban.overtime.data

import android.content.ContentResolver
import android.net.Uri

/** 通过 SAF 拿到的 uri 读写文本，不需要任何存储权限 */
object CsvFile {

    fun write(resolver: ContentResolver, uri: Uri, content: String) {
        resolver.openOutputStream(uri, "wt")?.use { stream ->
            stream.write(content.toByteArray(Charsets.UTF_8))
            stream.flush()
        } ?: error("无法写入所选位置")
    }

    fun read(resolver: ContentResolver, uri: Uri): String =
        resolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
}
