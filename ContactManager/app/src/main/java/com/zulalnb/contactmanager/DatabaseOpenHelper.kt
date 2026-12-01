package com.zulalnb.contactmanager

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File
import java.io.FileOutputStream

class DatabaseOpenHelper(
    context: Context?,
    name: String?,
    factory: SQLiteDatabase.CursorFactory?,
    version: Int
) : SQLiteOpenHelper(context, name, factory, version) {
    override fun onCreate(db: SQLiteDatabase?) {
        val sql = """CREATE TABLE IF NOT EXISTS Contact (
            |id INTEGER PRIMARY KEY AUTOINCREMENT,
            |firstName TEXT NOT NULL,
            |lastName TEXT NOT NULL,
            |email TEXT NOT NULL UNIQUE,
            |createdAt TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
            |updatedAt TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
            |)""".trimMargin()

        db!!.execSQL(sql)
    }

    override fun onUpgrade(
        db: SQLiteDatabase?,
        oldVersion: Int,
        newVersion: Int
    ) {

    }

    companion object {
        const val DATABASE_VERSION = 1

        @Synchronized
        fun copyExternalDatabaseIfNeeded(context: Context, dbName: String) {
            val dbFile = context.getDatabasePath(dbName)
            if (dbFile.exists()) return

            dbFile.parentFile?.mkdirs()

            val tempFile = File(dbFile.parentFile, "$dbName.tmp")
            try {
                context.resources.openRawResource(R.raw.db_contact).use { inputStream ->
                    FileOutputStream(tempFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                if (!tempFile.renameTo(dbFile)) {
                    tempFile.copyTo(dbFile, overwrite = true)
                    tempFile.delete()
                }
            } catch (e: Exception) {
                tempFile.delete()
                throw e
            }
        }
    }
}
