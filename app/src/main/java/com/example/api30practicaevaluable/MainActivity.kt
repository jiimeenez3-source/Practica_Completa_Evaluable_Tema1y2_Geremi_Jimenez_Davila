package com.example.api30practicaevaluable

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.api30practicaevaluable.databinding.ActivityMainBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var nombre = ""
    private var numero = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.ajustarBordes()

        // Datos recibidos desde la configuración
        nombre = intent.getStringExtra("EXTRA_NOMBRE") ?: ""
        numero = intent.getStringExtra("EXTRA_NUMERO") ?: ""
        binding.textSaludo.text = "¡Hala Madrid, $nombre!"

        binding.botonLlamada.setOnClickListener { irALlamada() }
        binding.botonUrl.setOnClickListener { abrirUrl() }
        binding.botonAlarma.setOnClickListener { crearAlarma() }
        binding.botonYoutube.setOnClickListener { buscarEnYoutube() }
        binding.botonConfig.setOnClickListener { volverAConfiguracion() }
    }

    // Intent explícito al segundo Activity
    private fun irALlamada() {
        val intent = Intent(this, LlamadaActivity::class.java).apply {
            putExtra("EXTRA_NUMERO", numero)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    // Intent implícito: navegador
    private fun abrirUrl() {
        var url = binding.editUrl.text.toString().trim()
        if (url.isEmpty()) {
            binding.editUrl.error = "Escribe una URL"
            return
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }
        lanzar(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    // Intent implícito: alarma dentro de 2 minutos
    private fun crearAlarma() {
        val hora = Calendar.getInstance().apply { add(Calendar.MINUTE, 2) }
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_MESSAGE, "Partido del Madrid: avisa a la peña, $nombre")
            putExtra(AlarmClock.EXTRA_HOUR, hora.get(Calendar.HOUR_OF_DAY))
            putExtra(AlarmClock.EXTRA_MINUTES, hora.get(Calendar.MINUTE))
            putExtra(AlarmClock.EXTRA_VIBRATE, true)
        }
        lanzar(intent)
    }

    // Botón libre: búsqueda dentro de la app de YouTube
    private fun buscarEnYoutube() {
        val busqueda = "Real Madrid mejores goles"
        val intent = Intent(Intent.ACTION_SEARCH).apply {
            setPackage("com.google.android.youtube")
            putExtra("query", busqueda)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Sin la app de YouTube, se abre la búsqueda en el navegador
            val url = "https://www.youtube.com/results?search_query=" + Uri.encode(busqueda)
            lanzar(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    private fun volverAConfiguracion() {
        val intent = Intent(this, ConfigActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    private fun lanzar(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No hay ninguna app para esta acción", Toast.LENGTH_SHORT).show()
        }
    }
}
