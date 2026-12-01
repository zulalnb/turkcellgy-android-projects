package com.zulalnb.filemanagerbasics

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var btnWrite: Button
    private lateinit var btnRead: Button
    private lateinit var tvContent: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnWrite = findViewById(R.id.btnWrite)
        btnRead = findViewById(R.id.btnRead)
        tvContent = findViewById(R.id.tvContent)

        btnWrite.setOnClickListener {
            writeFile()
        }

        btnRead.setOnClickListener {
            tvContent.text = readFile()
        }
    }

    private fun writeFile() {
        val directory = File(getExternalFilesDir(null), "files")
        directory.mkdirs()

        val textFile = File(directory, "sample.txt")

        val content = "Dosya içeriği değeri"

        // textFile.appendText(content)

        if (directory.mkdirs() || directory.exists()) {
            FileOutputStream(textFile).use {
                it.write(content.encodeToByteArray())
            }
        }
    }

    private fun readFile(): String {
        var content = ""
        val directory = File(getExternalFilesDir(null), "files")
        directory.mkdirs()

        val textFile = File(directory, "sample.txt")

        content = FileInputStream(textFile).bufferedReader().use {
            it.readText()
        }

         return content

    }
}