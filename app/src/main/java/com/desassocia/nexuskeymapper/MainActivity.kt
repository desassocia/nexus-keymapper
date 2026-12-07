package com.desassocia.nexuskeymapper

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val neon = Color.rgb(57, 255, 20)
    private lateinit var keyStatus: TextView
    private lateinit var mappingList: TextView
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private var pendingKeyCode: Int? = null
    private var capturingKey = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 10, 9)
        window.navigationBarColor = Color.BLACK
        window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        buildScreen()
        refreshMappings()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(8, 10, 9))
        }
        fun label(text: String, size: Float, color: Int = Color.WHITE) = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
        }

        root.addView(label("NEXUS", 13f, neon))
        root.addView(label("KEYMAPPER", 28f).apply { setPadding(0, 2, 0, 8) })
        root.addView(label("Mapeie uma tecla ou botão do mouse para um toque na tela.", 14f, Color.LTGRAY))

        keyStatus = label("Nenhuma tecla selecionada", 14f, neon).apply {
            setPadding(0, 16, 0, 8)
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(keyStatus)
        root.addView(actionButton("CAPTURAR PRÓXIMA TECLA") {
            capturingKey = true
            pendingKeyCode = null
            keyStatus.text = "Pressione a tecla ou botão do mouse que deseja mapear…"
        })

        root.addView(label("Posição do toque na tela (%)", 13f, Color.LTGRAY).apply {
            setPadding(0, 18, 0, 6)
        })
        val coordinates = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        xInput = numberInput("X 0–100", "50")
        yInput = numberInput("Y 0–100", "50")
        coordinates.addView(xInput, LinearLayout.LayoutParams(0, 54, 1f).apply { marginEnd = 8 })
        coordinates.addView(yInput, LinearLayout.LayoutParams(0, 54, 1f).apply { marginStart = 8 })
        root.addView(coordinates)
        root.addView(actionButton("SALVAR MAPEAMENTO") { saveMapping() })

        root.addView(label("Mapeamentos ativos", 16f).apply { setPadding(0, 20, 0, 8) })
        mappingList = label("Nenhum mapeamento salvo", 13f, Color.LTGRAY).apply {
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(18, 22, 19))
        }
        root.addView(mappingList, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(actionButton("APAGAR TODOS OS MAPEAMENTOS") {
            KeyMappingStore.save(this, emptyList())
            refreshMappings()
            showMessage("Mapeamentos apagados.")
        })
        root.addView(actionButton("ATIVAR SERVIÇO DE TECLAS") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        root.addView(actionButton("PERMISSÃO DE SOBREPOSIÇÃO") { requestOverlay() })
        root.addView(label("Ative o serviço de acessibilidade para usar os mapeamentos em outros apps. Os toques são globais enquanto o serviço estiver ligado.", 12f, Color.GRAY).apply {
            setPadding(0, 12, 0, 0)
        })

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }
        setContentView(scroll)
    }

    private fun numberInput(hintText: String, initial: String) = EditText(this).apply {
        hint = hintText
        setText(initial)
        setTextColor(Color.WHITE)
        setHintTextColor(Color.GRAY)
        textSize = 14f
        inputType = InputType.TYPE_CLASS_NUMBER
        setPadding(14, 8, 14, 8)
        setBackgroundColor(Color.rgb(23, 29, 24))
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        setTextColor(neon)
        setBackgroundColor(Color.rgb(23, 29, 24))
        isAllCaps = false
        textSize = 13f
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 54).apply {
            setMargins(0, 6, 0, 6)
        }
    }

    private fun saveMapping() {
        val keyCode = pendingKeyCode
        if (keyCode == null) {
            showMessage("Capture uma tecla ou botão do mouse primeiro.")
            return
        }
        val x = xInput.text.toString().toIntOrNull()?.takeIf { it in 0..100 }
        val y = yInput.text.toString().toIntOrNull()?.takeIf { it in 0..100 }
        if (x == null || y == null) {
            showMessage("Informe X e Y como números entre 0 e 100.")
            return
        }
        val mappings = KeyMappingStore.load(this).filterNot { it.keyCode == keyCode }.toMutableList()
        mappings.add(TapMapping(keyCode, x, y))
        KeyMappingStore.save(this, mappings)
        pendingKeyCode = null
        keyStatus.text = "Mapeamento salvo. Capture outra tecla para adicionar mais."
        refreshMappings()
    }

    private fun refreshMappings() {
        val mappings = KeyMappingStore.load(this)
        mappingList.text = if (mappings.isEmpty()) {
            "Nenhum mapeamento salvo"
        } else {
            mappings.joinToString("\n\n") { KeyMappingStore.describe(it) }
        }
    }

    private fun requestOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else showMessage("Permissão concedida. O editor flutuante ainda não está implementado.")
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (capturingKey && event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            pendingKeyCode = event.keyCode
            capturingKey = false
            keyStatus.text = "Tecla selecionada: ${KeyEvent.keyCodeToString(event.keyCode)}"
            return true
        }
        return super.dispatchKeyEvent(event)
    }
}
