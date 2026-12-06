package com.example.touchlock

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Basit bir arayüz oluşturalım
        val button = Button(this).apply {
            text = "İzin Ver ve Hızlı Ayarlara Ekle"
            setOnClickListener {
                checkOverlayPermission()
            }
        }
        setContentView(button)
    }

    private fun checkOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            Toast.makeText(this, "Lütfen listeden uygulamaya izin verin.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "İzin zaten verilmiş! Bildirim panelinden fener gibi açabilirsin.", Toast.LENGTH_LONG).show()
        }
    }
}
