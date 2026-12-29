package com.example.cachecleaner

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var tvSize: TextView
    private lateinit var btnClear: Button
    private lateinit var btnSettings: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSize = findViewById(R.id.tvSize)
        btnClear = findViewById(R.id.btnClear)
        btnSettings = findViewById(R.id.btnSettings)

        btnClear.setOnClickListener {
            clearAllCaches()
        }

        btnSettings.setOnClickListener {
            openStorageSettings()
        }

        updateCacheSize()
    }

    private fun calculateCacheSize(): Long {
        var total = 0L
        try {
            total += cacheDir.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
            if (externalCacheDir != null) {
                total += externalCacheDir!!.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return total
    }

    private fun updateCacheSize() {
        val size = calculateCacheSize()
        val kb = size / 1024
        tvSize.text = "$kb KB"
    }

    private fun clearAllCaches() {
        btnClear.isEnabled = false
        btnClear.text = "در حال پاک‌سازی..."

        try {
            deleteRecursive(cacheDir)
            externalCacheDir?.let { deleteRecursive(it) }

            val pm = packageManager
            try {
                val packages = pm.getInstalledPackages(0)
                for (pkg in packages) {
                    try {
                        pm.clearPackagePreferredActivities(pkg.packageName)
                    } catch (e: Exception) {
                        // ignore
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            try {
                val tempDir = File(Environment.getExternalStorageDirectory(), "tmp")
                if (tempDir.exists()) deleteRecursive(tempDir)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            updateCacheSize()
            Toast.makeText(this, "✅ کش پاک شد", Toast.LENGTH_SHORT).show()

            btnClear.text = "✅ پاک شد!"
            btnClear.postDelayed({
                btnClear.text = "🧹 پاک کردن کش"
                btnClear.isEnabled = true
            }, 2000)

        } catch (e: Exception) {
            Toast.makeText(this, "خطا: ${e.message}", Toast.LENGTH_LONG).show()
            btnClear.text = "🧹 پاک کردن کش"
            btnClear.isEnabled = true
        }
    }

    private fun deleteRecursive(fileOrDirectory: File) {
        if (fileOrDirectory.isDirectory) {
            fileOrDirectory.listFiles()?.forEach { deleteRecursive(it) }
        }
        fileOrDirectory.delete()
    }

    private fun openStorageSettings() {
        try {
            val intent = Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
            startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Settings.ACTION_SETTINGS)
                startActivity(intent)
            } catch (e2: Exception) {
                Toast.makeText(this, "تنظیمات باز نشد", Toast.LENGTH_SHORT).show()
            }
        }
    }
}