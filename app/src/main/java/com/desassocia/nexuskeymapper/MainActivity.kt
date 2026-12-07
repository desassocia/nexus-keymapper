package com.desassocia.nexuskeymapper

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val neon = Color.rgb(57, 255, 20)
    private lateinit var keyStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 10, 9)
        window.navigationBarColor = Color.BLACK
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(8, 10, 9))
        }
        fun label(text: String, size: Float, color: Int = Color.WHITE) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
        }
        root.addView(label("NEXUS", 13f, neon))
        root.addView(label("KEYMAPPER", 30f).apply { setPadding(0, 2, 0, 18) })
        root.addView(label("Painel de controle", 16f))
        keyStatus = label("Teclado: aguardando tecla…", 14f, Color.LTGRAY)
        keyStatus.setPadding(0, 18, 0, 18)
        root.addView(keyStatus)
        root.addView(actionButton("EDITOR DE HUD") { showMessage("Editor de HUD: próxima etapa de desenvolvimento.") })
        root.addView(actionButton("MENU FLUTUANTE") { requestOverlay() })
        root.addView(actionButton("ATIVAR SERVIÇO DE GESTOS") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(actionButton("RESOLUÇÃO E DPI") {
            showMessage("O Android não permite que um app comum altere a resolução global sozinho. Use ADB ou uma integração compatível; não aplicaremos mudanças sem confirmação.")
        })
        root.addView(actionButton("CONFIGURAÇÕES") { showMessage("Versão inicial 0.1.0 • Tema escuro neon.") })
        root.addView(label("Dica: conecte um teclado USB ou Bluetooth e pressione qualquer tecla.", 12f, Color.GRAY).apply {
            setPadding(0, 24, 0, 0)
        })
        setContentView(root)
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        setTextColor(neon)
        setBackgroundColor(Color.rgb(23, 29, 24))
        isAllCaps = false
        textSize = 14f
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 58).apply {
            setMargins(0, 8, 0, 8)
        }
    }

    private fun requestOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else showMessage("Permissão de sobreposição concedida. O painel flutuante será implementado na próxima etapa.")
    }

    private fun showMessage(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            keyStatus.text = "Tecla detectada: ${KeyEvent.keyCodeToString(event.keyCode)}"
        } else if (event.action == KeyEvent.ACTION_UP) {
            keyStatus.text = "Tecla liberada: ${KeyEvent.keyCodeToString(event.keyCode)}"
        }
        return super.dispatchKeyEvent(event)
    }
}
