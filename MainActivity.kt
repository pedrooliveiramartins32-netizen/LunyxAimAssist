package com.lunyx.aimassist

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private val requestCapture = 4102
    private lateinit var status: TextView
    private var sensitivity = 50

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 24)
        }
        val title = TextView(this).apply {
            text = "LUNYX AIM ASSIST"
            textSize = 24f
            setTextColor(0xFF111111.toInt())
        }
        status = TextView(this).apply {
            text = "Pronto. Conceda a permissão de sobreposição para começar."
            textSize = 14f
            setPadding(0, 18, 0, 18)
        }
        val permission = Button(this).apply {
            text = "Permitir sobreposição"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val i = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"))
                    startActivity(i)
                } else status.text = "Permissão de sobreposição liberada."
            }
        }
        val strengthLabel = TextView(this).apply { text = "Sensibilidade visual: $sensitivity%" }
        val strength = SeekBar(this).apply {
            max = 100
            progress = sensitivity
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                    sensitivity = value
                    strengthLabel.text = "Sensibilidade visual: $value%"
                    TrackerService.overlaySensitivity = value / 100f
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        val start = Button(this).apply {
            text = "Iniciar detector"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    status.text = "Primeiro libere a sobreposição."
                    return@setOnClickListener
                }
                val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                startActivityForResult(manager.createScreenCaptureIntent(), requestCapture)
            }
        }
        val stop = Button(this).apply {
            text = "Parar detector"
            setOnClickListener {
                startService(Intent(this@MainActivity, TrackerService::class.java).setAction(TrackerService.ACTION_STOP))
                status.text = "Detector parado."
            }
        }
        val note = TextView(this).apply {
            text = "O app identifica caixas de objetos na tela e desenha uma marcação visual. Não injeta código no Free Fire, não move a mira e não garante identificação de jogadores ou headshots."
            textSize = 13f
            setPadding(0, 20, 0, 0)
        }
        root.addView(title)
        root.addView(status)
        root.addView(permission, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(strengthLabel)
        root.addView(strength, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(start, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(stop, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(note)
        setContentView(root)
    }

    @Deprecated("Deprecated in Android API but retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestCapture && resultCode == RESULT_OK && data != null) {
            val service = Intent(this, TrackerService::class.java).apply {
                putExtra(TrackerService.EXTRA_RESULT_CODE, resultCode)
                putExtra(TrackerService.EXTRA_DATA, data)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service) else startService(service)
            status.text = "Detector iniciado. A captura da tela está ativa."
        } else if (requestCode == requestCapture) {
            status.text = "Captura cancelada."
        }
    }
}
