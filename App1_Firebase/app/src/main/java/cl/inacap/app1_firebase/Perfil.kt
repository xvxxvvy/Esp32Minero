package cl.inacap.app1_firebase

import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Perfil : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        val usu = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("usu", Usuario::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("usu") as? Usuario
        }

        findViewById<TextView>(R.id.tvusuperfil).text = "${usu?.nombre ?: "Usuario"} ${usu?.apellido ?: ""}".trim()
        findViewById<TextView>(R.id.tvrutper).text = "Rut : ${usu?.rut ?: "-"}"
        findViewById<TextView>(R.id.tvnomper).text = "Nombre : ${usu?.nombre ?: "-"}"
        findViewById<TextView>(R.id.tvapeper).text = "Apellido : ${usu?.apellido ?: "-"}"
        findViewById<TextView>(R.id.tvemaper).text = "Correo : ${usu?.email ?: "-"}"
        findViewById<TextView>(R.id.tvtipper).text = "Cargo : ${usu?.cargo ?: "-"}"
        findViewById<TextView>(R.id.tvconper).text = "Contraseña : ••••••••"

        findViewById<Button>(R.id.btnvolper).setOnClickListener { finish() }
    }
}