package cl.inacap.app1_firebase

import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Estadisticas : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_estadisticas)

        val usu = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("usu", Usuario::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("usu") as? Usuario
        }

        findViewById<TextView>(R.id.tvusuestats).text = "${usu?.nombre ?: "Usuario"} ${usu?.apellido ?: ""}".trim()
        val tvActivaciones = findViewById<TextView>(R.id.tvActivaciones)
        val tvDesactivaciones = findViewById<TextView>(R.id.tvDesactivaciones)
        val tvAlertasCalor = findViewById<TextView>(R.id.tvAlertasCalor)
        val tvTempMax = findViewById<TextView>(R.id.tvTempPromedio)

        FirebaseDatabase.getInstance().getReference("mineria/acciones")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var activaciones = 0
                    var desactivaciones = 0
                    var alertas = 0
                    var maxTemp = 0.0

                    for (hijo in snapshot.children) {
                        val accion = hijo.child("accion").getValue(String::class.java) ?: ""
                        val temp = hijo.child("temperatura").getValue(Double::class.java) ?: 0.0
                        if (accion.contains("Activada", ignoreCase = true)) activaciones++
                        if (accion.contains("Desactivada", ignoreCase = true)) desactivaciones++
                        if (temp > 30.0) alertas++
                        if (temp > maxTemp) maxTemp = temp
                    }

                    tvActivaciones.text = "Activaciones : $activaciones"
                    tvDesactivaciones.text = "Desactivaciones : $desactivaciones"
                    tvAlertasCalor.text = "Alertas de Calor (>30°C) : $alertas"
                    tvTempMax.text = "Temperatura Máxima : $maxTemp °C"
                }

                override fun onCancelled(error: DatabaseError) {}
            })

        findViewById<Button>(R.id.btnvolstats).setOnClickListener { finish() }
    }
}