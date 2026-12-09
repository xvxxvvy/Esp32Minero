package cl.inacap.app1_firebase

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.security.MessageDigest

class Principal : AppCompatActivity() {

    private lateinit var txtusu: EditText
    private lateinit var txtcon: EditText
    private lateinit var btnini: Button
    private lateinit var btnircrear: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_principal)

        txtusu = findViewById(R.id.txtusu)
        txtcon = findViewById(R.id.txtcon)
        btnini = findViewById(R.id.btnini)
        btnircrear = findViewById(R.id.btnircrear)

        btnircrear.setOnClickListener {
            startActivity(Intent(this@Principal, CrearCuenta::class.java))
        }

        btnini.setOnClickListener {
            val rutIngresado = txtusu.text.toString().trim().uppercase()
            val claveIngresada = txtcon.text.toString().trim()

            if (rutIngresado.isEmpty() || claveIngresada.isEmpty()) {
                Toast.makeText(this, "Complete los campos faltantes", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val hashIngresado = sha256(claveIngresada)
            val dbRef = FirebaseDatabase.getInstance().getReference("Usuario")

            dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var encontrado = false
                    for (hijo in snapshot.children) {
                        val rutDb = hijo.child("rut").getValue(String::class.java)?.trim()?.uppercase() ?: ""
                        val hashDb = hijo.child("passwordHash").getValue(String::class.java) ?: ""

                        if (rutDb == rutIngresado && hashDb == hashIngresado) {
                            encontrado = true
                            val usuario = Usuario(
                                rut = rutDb,
                                nombre = hijo.child("nombre").getValue(String::class.java) ?: "",
                                apellido = hijo.child("apellido").getValue(String::class.java) ?: "",
                                email = hijo.child("email").getValue(String::class.java) ?: "",
                                cargo = hijo.child("cargo").getValue(String::class.java) ?: "",
                                passwordHash = hashDb
                            )
                            val intent = Intent(this@Principal, Menu::class.java)
                            intent.putExtra("usu", usuario)
                            startActivity(intent)
                            break
                        }
                    }

                    if (!encontrado) {
                        Toast.makeText(this@Principal, "RUT o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@Principal, "Error de conexión: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    companion object {
        fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}