package com.example.api30practicaevaluable

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.api30practicaevaluable.databinding.ActivityLlamadaBinding

class LlamadaActivity : AppCompatActivity() {

    private val codigoPermiso = 100
    private var numero = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityLlamadaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.ajustarBordes()

        numero = intent.getStringExtra("EXTRA_NUMERO") ?: ""
        binding.textNumero.text = numero

        binding.botonLlamar.setOnClickListener { comprobarPermiso() }
        binding.botonVolver.setOnClickListener { finish() }
    }

    private fun comprobarPermiso() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            // API < 23: el permiso se concede al instalar
            llamar()
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            llamar()
        } else {
            // API >= 23: hay que pedirlo al usuario
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.CALL_PHONE), codigoPermiso
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == codigoPermiso) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                llamar()
            } else {
                Toast.makeText(
                    this, "Permiso denegado. Puedes activarlo en Ajustes", Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Intent implícito: realiza la llamada
    private fun llamar() {
        try {
            startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(numero))))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Este dispositivo no puede llamar", Toast.LENGTH_SHORT).show()
        }
    }
}
