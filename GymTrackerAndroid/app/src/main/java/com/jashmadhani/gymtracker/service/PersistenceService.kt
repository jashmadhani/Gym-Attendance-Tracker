package com.jashmadhani.gymtracker.service

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.jashmadhani.gymtracker.model.AppData
import java.io.File

class PersistenceService(private val context: Context) {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val fileName = "gymtracker_data.json"

    val dataFile: File
        get() = File(context.filesDir, fileName)

    fun load(): AppData? {
        return try {
            if (!dataFile.exists()) return null
            val json = dataFile.readText()
            gson.fromJson(json, AppData::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun save(data: AppData) {
        try {
            val json = gson.toJson(data)
            val tempFile = File(context.filesDir, "${fileName}.tmp")
            tempFile.writeText(json)
            tempFile.renameTo(dataFile)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadFromUri(uri: Uri): AppData? {
        return try {
            val json = context.contentResolver.openInputStream(uri)
                ?.bufferedReader()?.readText() ?: return null
            gson.fromJson(json, AppData::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun exportJson(): String {
        return gson.toJson(load() ?: AppData.defaultState())
    }
}
