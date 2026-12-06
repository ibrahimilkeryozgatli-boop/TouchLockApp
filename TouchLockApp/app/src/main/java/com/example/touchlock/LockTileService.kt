package com.example.touchlock

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout

class TouchBlockService : Service() {

    private var windowManager: WindowManager? = null
    private var rootView: FrameLayout? = null

    companion object {
        var isRunning = false
            private set
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // Ekranın arkasındaki dokunmaları tamamen yutacak ana kapsayıcı
        rootView = FrameLayout(this).apply {
            setOnTouchListener { _, _ ->
                // Boş alanlara dokunulduğunda dokunmatik sinyallerini engelle (True = Yut)
                true 
            }
        }

        // Sağ üst köşede çıkacak olan küçük şeffaf daire buton
        val circleButton = View(this).apply {
            val circleDrawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0x80FFFFFF.toInt()) // Yarı şeffaf beyaz renk (%50 opaklık)
            }
            background = circleDrawable

            // Daireye tıklandığında servisi durdur (Kilidi aç)
            setOnClickListener {
                stopSelf()
            }
        }

        // Daire butonun boyutu ve ekrandaki yeri (Örn: Sağ üst köşe, 60dp boyutunda)
        val size = (60 * resources.displayMetrics.density).toInt()
        val buttonParams = FrameLayout.LayoutParams(size, size).apply {
            gravity = Gravity.TOP or Gravity.END
            topMargin = 120
            rightMargin = 40
        }

        rootView?.addView(circleButton, buttonParams)

        // Ekranı tamamen kaplayacak pencere ayarları
        val windowParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        windowParams.gravity = Gravity.TOP or Gravity.START

        try {
            windowManager?.addView(rootView, windowParams)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override onDestroy() {
        super.onDestroy()
        isRunning = false
        if (rootView != null) {
            try {
                windowManager?.removeView(rootView)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
