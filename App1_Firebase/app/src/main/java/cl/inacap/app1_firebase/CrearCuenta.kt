package cl.inacap.app1_firebase

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class CrearCuenta : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_cuenta)

        val etRut = findViewById<EditText>(R.id.etRut)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etApellido = findViewById<EditText>(R.id.etApellido)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val spCargo = findViewById<Spinner>(R.id.spCargo)
        val etPass = findViewById<EditText>(R.id.etPass)
        val etPass2 = findViewById<EditText>(R.id.etPass2)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val btnVolverCrear = findViewById<Button>(R.id.btnVolverCrear)

        val cargos = listOf("Operador de Ventilación", "Supervisor de Mina", "Prevencionista", "Administrador")
        spCargo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, cargos)

        btnVolverCrear.setOnClickListener { finish() }

        btnRegistrar.setOnClickListener {
            val rut = etRut.text.toString().trim().uppercase()
            val nombre = etNombre.text.toString().trim()
            val apellido = etApellido.text.toString().trim()
            val email = etCorreo.text.toString().trim()
            val cargo = spCargo.selectedItem.toString()
            val pass = etPass.text.toString().trim()
            val pass2 = etPass2.text.toString().trim()

            if (rut.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || email.isEmpty() || pass.isEmpty() || pass2.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != pass2) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val claveSegura = rut.replace(".", "").replace("-", "_")
            val usuario = Usuario(
                rut = rut,
                nombre = nombre,
                apellido = apellido,
                email = email,
                cargo = cargo,
                passwordHash = Principal.sha256(pass)
            )

            FirebaseDatabase.getInstance().getReference("Usuario")
                .child(claveSegura)
                .setValue(usuario)
                .addOnSuccessListener {
                    Toast.makeText(this, "Cuenta creada con éxito", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al guardar en Firebase", Toast.LENGTH_SHORT).show()
                }
        }
    }
}