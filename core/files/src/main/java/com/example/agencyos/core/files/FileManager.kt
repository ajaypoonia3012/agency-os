package com.example.agencyos.core.files

import android.content.Context
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class DirectoryType(val folderName: String) {
    PDFS("pdfs"),
    IMAGES("images"),
    LOGOS("logos"),
    CONTRACTS("contracts"),
    DESIGN_FILES("designs"),
    BACKUPS("backups")
}

@Singleton
class FileManager @Inject constructor(
    @ApplicationContext private val context: Context
) : PlatformFileManager {

    override fun getDirectory(type: DirectoryType): File {
        val dir = File(context.filesDir, type.folderName)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    override fun saveFile(type: DirectoryType, fileName: String, bytes: ByteArray): File {
        val dir = getDirectory(type)
        val file = File(dir, fileName)
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }

    override fun getFile(type: DirectoryType, fileName: String): File? {
        val file = File(getDirectory(type), fileName)
        return if (file.exists()) file else null
    }

    override fun deleteFile(type: DirectoryType, fileName: String): Boolean {
        val file = File(getDirectory(type), fileName)
        return if (file.exists()) file.delete() else false
    }

    override fun listFiles(type: DirectoryType): List<File> {
        return getDirectory(type).listFiles()?.toList() ?: emptyList()
    }

    override fun zipDirectory(type: DirectoryType, zipFileName: String): File {
        val sourceDir = getDirectory(type)
        val backupDir = getDirectory(DirectoryType.BACKUPS)
        val zipFile = File(backupDir, zipFileName)

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            sourceDir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    val entryName = file.relativeTo(sourceDir).path
                    val entry = ZipEntry(entryName)
                    zos.putNextEntry(entry)
                    FileInputStream(file).use { fis ->
                        fis.copyTo(zos)
                    }
                    zos.closeEntry()
                }
            }
        }
        return zipFile
    }
}
