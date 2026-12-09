package cl.inacap.app1_firebase

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class Menu : AppCompatActivity() {

    private var usu: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        usu = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("usu", Usuario::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("usu") as? Usuario
        }

        val tvusumenu = findViewById<TextView>(R.id.tvusumenu)
        val nombreCompleto = "${usu?.nombre ?: "Usuario"} ${usu?.apellido ?: ""}".trim()
        tvusumenu.text = nombreCompleto

        findViewById<Button>(R.id.btn1).setOnClickListener {
            startActivity(Intent(this, ManipularESP32::class.java).putExtra("usu", usu))
        }
        findViewById<Button>(R.id.btn2).setOnClickListener {
            startActivity(Intent(this, Acciones::class.java).putExtra("usu", usu))
        }
        findViewById<Button>(R.id.btnStats).setOnClickListener {
            startActivity(Intent(this, Estadisticas::class.java).putExtra("usu", usu))
        }
        findViewById<Button>(R.id.btn3).setOnClickListener {
            startActivity(Intent(this, Perfil::class.java).putExtra("usu", usu))
        }
        findViewById<Button>(R.id.btn4).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Desea cerrar la sesión actual?")
                .setNegativeButton("Cancelar") { d, _ -> d.dismiss() }
                .setPositiveButton("Aceptar") { _, _ ->
                    val intent = Intent(this, Principal::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setCancelable(false)
                .show()
        }

        onBackPressedDispatcher.addCallback(this) { }
    }
}