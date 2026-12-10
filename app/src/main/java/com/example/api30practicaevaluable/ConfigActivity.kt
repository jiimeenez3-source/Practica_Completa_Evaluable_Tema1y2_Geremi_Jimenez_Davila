package com.example.api30practicaevaluable

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.api30practicaevaluable.databinding.ActivityConfigBinding

class ConfigActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConfigBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConfigBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.ajustarBordes()

        // Mostramos lo que ya estuviera guardado en las preferencias compartidas
        val prefs = getSharedPreferences("MisPrefs", MODE_PRIVATE)
        binding.editNombre.setText(prefs.getString("nombre", ""))
        binding.editTelefono.setText(prefs.getString("telefono", ""))

        binding.botonGuardar.setOnClickListener { guardarYContinuar() }
    }

    private fun guardarYContinuar() {
        val nombre = binding.editNombre.text.toString().trim()
        val telefono = binding.editTelefono.text.toString().trim()

        if (nombre.isEmpty()) {
            binding.editNombre.error = "Escribe tu nombre"
            return
        }
        if (telefono.isEmpty()) {
            binding.editTelefono.error = "Escribe un teléfono"
            return
        }

        getSharedPreferences("MisPrefs", MODE_PRIVATE).edit()
            .putString("nombre", nombre)
            .putString("telefono", telefono)
            .apply()

        // Intent explícito con paso de datos y flags
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("EXTRA_NOMBRE", nombre)
            putExtra("EXTRA_NUMERO", telefono)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }
}
