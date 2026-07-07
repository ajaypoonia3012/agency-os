package com.example.agencyos.core.files

import java.io.File

interface PlatformFileManager {
    fun getDirectory(type: DirectoryType): File
    fun saveFile(type: DirectoryType, fileName: String, bytes: ByteArray): File
    fun getFile(type: DirectoryType, fileName: String): File?
    fun deleteFile(type: DirectoryType, fileName: String): Boolean
    fun listFiles(type: DirectoryType): List<File>
    fun zipDirectory(type: DirectoryType, zipFileName: String): File
}
