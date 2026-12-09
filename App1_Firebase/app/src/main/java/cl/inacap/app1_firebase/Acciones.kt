package cl.inacap.app1_firebase

import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Acciones : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_acciones)

        val usu = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("usu", Usuario::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra("usu") as? Usuario
        }

        findViewById<TextView>(R.id.tvusuacciones).text = "${usu?.nombre ?: "Usuario"} ${usu?.apellido ?: ""}".trim()
        val lvAcciones = findViewById<ListView>(R.id.lvAcciones)
        val listaTexto = mutableListOf<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listaTexto)
        lvAcciones.adapter = adapter

        FirebaseDatabase.getInstance().getReference("mineria/acciones")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    listaTexto.clear()
                    for (hijo in snapshot.children.reversed()) {
                        val fecha = hijo.child("fecha").getValue(String::class.java) ?: ""
                        val hora = hijo.child("hora").getValue(String::class.java) ?: ""
                        val usuario = hijo.child("usuario").getValue(String::class.java) ?: ""
                        val accion = hijo.child("accion").getValue(String::class.java) ?: ""
                        val temp = hijo.child("temperatura").getValue(Double::class.java) ?: 0.0
                        listaTexto.add("Fecha: $fecha | Hora: $hora\nUsuario: $usuario\nAcción: $accion | Temp: ${temp}°C")
                    }
                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {}
            })

        findViewById<Button>(R.id.btnvolacc).setOnClickListener { finish() }
    }
}