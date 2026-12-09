package cl.inacap.app1_firebase

import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ManipularESP32 : AppCompatActivity() {

    private var usu: Usuario? = null
    private var ultimaTemp: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manipular_esp32)

        usu = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("usu", Usuario::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("usu") as? Usuario
        }

        val tvUsuario = findViewById<TextView>(R.id.tvusumanipular)
        val tvTempActual = findViewById<TextView>(R.id.tvTempActual)
        val btnOn = findViewById<Button>(R.id.btnon)
        val btnOff = findViewById<Button>(R.id.btnoff)
        val btnVolver = findViewById<Button>(R.id.btnvolman)

        tvUsuario.text = "${usu?.nombre ?: "Usuario"} ${usu?.apellido ?: ""}".trim()

        val db = FirebaseDatabase.getInstance().reference

        db.child("mineria/telemetria").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val temp = snapshot.child("temperatura").getValue(Double::class.java) ?: 0.0
                val ventilacion = snapshot.child("ventilacionActiva").getValue(Boolean::class.java) ?: false
                ultimaTemp = temp
                tvTempActual.text = "Temperatura: ${temp}°C | Ventilación: ${if (ventilacion) "ACTIVA" else "INACTIVA"}"
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        btnOn.setOnClickListener {
            val updates = mapOf(
                "mineria/control/ventilacionActiva" to true,
                "mineria/control/anguloServo" to 90,
                "mineria/control/modoManual" to true
            )
            db.updateChildren(updates).addOnSuccessListener {
                registrarAccion("Ventilación Activada (90°)")
                Toast.makeText(this, "Circuito activado", Toast.LENGTH_SHORT).show()
            }
        }

        btnOff.setOnClickListener {
            val updates = mapOf(
                "mineria/control/ventilacionActiva" to false,
                "mineria/control/anguloServo" to 0,
                "mineria/control/modoManual" to true
            )
            db.updateChildren(updates).addOnSuccessListener {
                registrarAccion("Ventilación Desactivada (0°)")
                Toast.makeText(this, "Circuito desactivado", Toast.LENGTH_SHORT).show()
            }
        }

        btnVolver.setOnClickListener { finish() }
    }

    private fun registrarAccion(accionTexto: String) {
        val fecha = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        val hora = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val registro = RegistroAccion(
            fecha = fecha,
            hora = hora,
            usuario = "${usu?.nombre ?: "Usuario"} ${usu?.apellido ?: ""}".trim(),
            rut = usu?.rut ?: "",
            accion = accionTexto,
            temperatura = ultimaTemp
        )
        FirebaseDatabase.getInstance().getReference("mineria/acciones").push().setValue(registro)
    }
}